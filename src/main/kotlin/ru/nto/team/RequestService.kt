package ru.nto.team

import org.springframework.stereotype.Service

// не проведете
@Service
class RequestService(private val staffRepository: StaffRepository, private val passRequestRepository: PassRequestRepository) {
    fun getUser(code: String): Staff {
        if (!RequestValidation.isValidCode(code)) throw IncorrectCode()
        return staffRepository.findByCode(code) ?: throw Unauthorized()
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
    fun details(code: String, id: Long): RequestDetailsDto = throw TaskNotImplemented()
    fun create(code: String, body: CreateRequestBody): RequestDetailsDto = throw TaskNotImplemented()
    fun cancel(code: String, id: Long): RequestDetailsDto = throw TaskNotImplemented()
    fun decide(id: Long, body: DecisionBody): RequestDetailsDto = throw TaskNotImplemented()
}
