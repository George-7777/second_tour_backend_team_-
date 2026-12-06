package ru.nto.team

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

sealed class ApiException(val status: Int, message: String) : RuntimeException(message)

class TaskNotImplemented : ApiException(
    status = 500,
    message = "Task not implemented, pechal"
)

class IncorrectCode : ApiException(
    status = 400,
    message = "Invalid code format"
)

class Unauthorized : ApiException(
    status = 401,
    message = "Unauthorized"
)

class IncorrectStatus : ApiException(
    status = 400,
    message = "Invalid status"
)

class NotFountRequest : ApiException(
    status = 404,
    message = "Request not found"
)

class NotAdmin : ApiException(
    status = 403,
    message = "Forbidden"
)

class ValidationRequestError(var errors: Map<String, String>) : RuntimeException("IncorrectRequestValidation")

class IncorrectChangeStatus : ApiException(
    status = 409,
    message = "Invalid status transition"
)

class DublicateRequest : ApiException(
    status = 409,
    message = "Duplicate request"
)

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(ApiException::class)
    fun unfinished(error: ApiException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(error.status).body(mapOf("error" to error.message!!))

    @ExceptionHandler(ValidationRequestError::class)
    fun validationRequestError(error: ValidationRequestError): ResponseEntity<Map<String, Map<String, String>>> =
        ResponseEntity.status(400).body(mapOf("errors" to error.errors))
}
