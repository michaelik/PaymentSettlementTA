package com.example.payment_settlement_service.exception

import com.example.payment_settlement_service.dto.BaseResponse
import com.example.payment_settlement_service.dto.response.ErrorResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.dao.DuplicateKeyException
import org.springframework.http.HttpStatus
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleInvalidArgument(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> {
        val errors = ex.bindingResult.fieldErrors.mapNotNull { it.defaultMessage }
        return build(HttpStatus.BAD_REQUEST, "Validation failed", errors, request)
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(
        ex: ConstraintViolationException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> {
        val errors = ex.constraintViolations.map { it.message }
        return build(HttpStatus.BAD_REQUEST, "Validation failed", errors, request)
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(
        ex: HttpMessageNotReadableException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> =
        build(HttpStatus.BAD_REQUEST, "Malformed or unreadable request body", null, request)

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun handleMissingParam(
        ex: MissingServletRequestParameterException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> =
        build(HttpStatus.BAD_REQUEST, ex.message, null, request)

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(
        ex: MethodArgumentTypeMismatchException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> =
        build(HttpStatus.BAD_REQUEST, "Invalid value for '${ex.name}': ${ex.value}", null, request)

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun handleMethodNotAllowed(
        ex: HttpRequestMethodNotSupportedException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> =
        build(HttpStatus.METHOD_NOT_ALLOWED, ex.message, null, request)

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(
        ex: ResourceNotFoundException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> =
        build(HttpStatus.NOT_FOUND, ex.message, null, request)

    @ExceptionHandler(DuplicateResourceException::class)
    fun handleDuplicate(
        ex: DuplicateResourceException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> =
        build(HttpStatus.CONFLICT, ex.message, null, request)

    // A unique-constraint violation that slipped past an explicit check
    // (e.g. two identical emails racing) should still read as a conflict, not a 500.
    @ExceptionHandler(DuplicateKeyException::class)
    fun handleDataConflict(
        ex: DuplicateKeyException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> =
        build(HttpStatus.CONFLICT, "Resource already exists", null, request)

    @ExceptionHandler(MerchantSuspendedException::class, UnprocessableEntityException::class)
    fun handleUnprocessable(
        ex: RuntimeException,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> =
        build(HttpStatus.UNPROCESSABLE_ENTITY, ex.message, null, request)

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(
        ex: Exception,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> {
        log.error("Unhandled exception at {} {}: ", request.method, request.requestURI, ex)
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", null, request)
    }

    private fun build(
        status: HttpStatus,
        message: String?,
        details: List<String>?,
        request: HttpServletRequest,
    ): BaseResponse<ErrorResponse> {
        val error = ErrorResponse(
            error = status.reasonPhrase,
            details = details,
            path = request.requestURI,
        )
        return BaseResponse(false, status, message ?: status.reasonPhrase, error)
    }
}
