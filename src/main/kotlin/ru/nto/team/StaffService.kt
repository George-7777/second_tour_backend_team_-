package ru.nto.team

import org.springframework.stereotype.Service

@Service
class StaffService(private val staffRepository: StaffRepository) {
    fun profile(code: String): ProfileDto {
        if (!RequestValidation.isValidCode(code)) throw IncorrectCode()
        val profile = staffRepository.findByCode(code) ?: throw Unauthorized()
        return ProfileDto(profile.fullName)
    }
}
