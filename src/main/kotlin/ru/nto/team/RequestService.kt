package ru.nto.team

import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.time.temporal.ChronoUnit

// не проведете
@Service
class RequestService(private val staffRepository: StaffRepository, private val passRequestRepository: PassRequestRepository, private val clock: Clock) {
    private fun getUser(code: String): Staff {
        if (!RequestValidation.isValidCode(code)) throw IncorrectCode()
        return staffRepository.findByCode(code) ?: throw Unauthorized()
    }

    private fun parseDateTimeOrNull(dateString: String?): LocalDateTime? {
        if (dateString == null)
            return null
        return runCatching {
            LocalDateTime.parse(dateString, DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss").withResolverStyle(ResolverStyle.STRICT))
        }.getOrNull()
    }

    private fun requestToDto(request: PassRequest) : RequestDetailsDto {
        return RequestDetailsDto(request.id, request.fullName, request.phone, request.organization, request.purpose, request.validFrom, request.validTo, request.status, request.comment, request.createdAt, request.updatedAt)
    }

    private fun getRequest(id: Long, code: String): PassRequest {
        val profile = getUser(code)
        val request = passRequestRepository.findByIdOrNull(id) ?: throw NotFountRequest()
        if (request.host.id != profile.id) throw NotFountRequest()
        return request
    }
    private fun getRequestAdmin(id: Long): PassRequest {
        val request = passRequestRepository.findByIdOrNull(id) ?: throw NotFountRequest()
        return request
    }

    fun list(code: String, status: String?): List<RequestListDto> {
        val staff = getUser(code)
        val listRequests = if (status == null) {
            passRequestRepository.findByHostIdOrderByValidFrom(staff.id)
        } else {
            if (runCatching { RequestStatus.valueOf(status) }.getOrNull() == null) throw IncorrectStatus()
            passRequestRepository.findByHostIdAndStatusOrderByValidFrom(staff.id, RequestStatus.valueOf(status))
        }
        return listRequests.map { RequestListDto(it.id, it.fullName, it.validFrom, it.validTo, it.status) }
    }
    fun details(code: String, id: Long): RequestDetailsDto {
        return requestToDto(getRequest(id, code))
    }

    @Transactional
    fun create(code: String, body: CreateRequestBody): RequestDetailsDto {
        val staff = getUser(code)
        val errors = mutableMapOf<String, String>()

        val fullName = body.fullName?.trim().orEmpty()
        val phone = body.phone?.trim().orEmpty()
        val organization = body.organization?.trim()?.takeIf { it.isNotEmpty() }
        val purpose = body.purpose?.trim().orEmpty()

        if (fullName.length !in 5..150)
            errors["fullName"] = "обязательно, от 5 до 150 символов"
        val regexPhone = Regex("""^\+7\d{10}$""")
        if (!regexPhone.matches(phone))
            errors["phone"] = "обязательно, формат +7 и ровно десять ASCII-цифр; пробелы и разделители внутри запрещены."
        if (organization != null && organization.length > 150)
            errors["organization"] = "не более 150 символов"
        if (purpose.length !in 5..200)
            errors["purpose"] = "обязательно, от 5 до 200 символов"

        val validFrom = parseDateTimeOrNull(body.validFrom?.trim().orEmpty())
        val validTo = parseDateTimeOrNull(body.validTo?.trim().orEmpty())
        val currentTime = LocalDateTime.now(clock)
        if (validFrom == null || validFrom < currentTime)
            errors["validFrom"] = "дата должна быть корректной и не раньше текущего момента"
        if (validTo == null || validFrom != null && (validTo <= validFrom || validTo.toLocalDate() != validFrom.toLocalDate()))
            errors["validTo"] = "дата должна быть корректной и не раньше даты начала. И в тот же день, что и validFrom, к тому же"

        if (errors.isNotEmpty()) throw ValidationRequestError(errors)
        if (passRequestRepository.findConflictRequests(staff.id,  listOf(RequestStatus.PENDING, RequestStatus.APPROVED), phone, validFrom!!, validTo!!)) throw DublicateRequest()

        val passRequest = PassRequest(
            fullName = fullName,
            phone = phone,
            organization = organization,
            purpose = purpose,
            validFrom = validFrom,
            validTo = validTo,
            host = staff,
            status = RequestStatus.PENDING,
            createdAt = currentTime.truncatedTo(ChronoUnit.SECONDS),
            updatedAt = currentTime.truncatedTo(ChronoUnit.SECONDS),
            comment = null
        )
        val resultSaveRequest = passRequestRepository.save(passRequest)

        return requestToDto(resultSaveRequest)
    }

    @Transactional
    fun cancel(code: String, id: Long): RequestDetailsDto {
        val requestPass = getRequest(id, code)
        if (requestPass.status != RequestStatus.PENDING) throw IncorrectChangeStatus()
        requestPass.status = RequestStatus.CANCELLED
        requestPass.updatedAt = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS)

        return requestToDto(passRequestRepository.save(requestPass))
    }

    @Transactional
    fun decide(id: Long, body: DecisionBody): RequestDetailsDto {
        val request = getRequestAdmin(id)

        val errors = mutableMapOf<String, String>()
        val status = runCatching { RequestStatus.valueOf(body.status?.trim().orEmpty()) }.getOrNull()
        val comment = body.comment?.trim().orEmpty()

        if (status == null || status != RequestStatus.REJECTED && status != RequestStatus.APPROVED) {
            errors["status"] = "недопустимый статус"
        }
        if (status == RequestStatus.REJECTED && (comment.length !in 1..500))
            errors["comment"] = "комментарий должен быть длиной от 1 до 500 символов"

        if (errors.isNotEmpty()) throw ValidationRequestError(errors)

        if (request.status != RequestStatus.PENDING) throw IncorrectChangeStatus()

        when (status) {
            RequestStatus.APPROVED -> { request.comment = null; request.status = RequestStatus.APPROVED }
            RequestStatus.REJECTED -> { request.comment = comment; request.status = RequestStatus.REJECTED }
            else -> throw IncorrectChangeStatus()
        }
        request.updatedAt = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS)

        return requestToDto(passRequestRepository.save(request))
    }
}
