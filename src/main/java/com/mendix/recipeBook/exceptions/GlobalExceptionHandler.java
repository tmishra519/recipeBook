package com.mendix.recipeBook.exceptions;

import com.mendix.recipeBook.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;


/**
 * Exception handler for the ReST APIs exposed by the application
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Build a response entity from the exception details
     *
     * @param status  - HTTP status for the request
     * @param message - User friendly message for the HTTP status
     * @param details - Details of the error, like a list of invalid fields
     * @param request - The received request
     * @return - Response Entity with Api Error object populated
     */
    private ResponseEntity<ApiError> buildErrorResponse(HttpStatus status,
                                                        String message, List<String> details,
                                                        HttpServletRequest request) {

        ApiError error = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                details,
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(error);
    }

    /**
     * Exception handler for the {@link DuplicateRecipeNameException} class
     *
     * @param ex      - exception
     * @param request - received request
     * @return - Response entity with relevant message and status "Conflict"
     */
    @ExceptionHandler(DuplicateRecipeNameException.class)
    public ResponseEntity<ApiError> handleDuplicateRecipe(DuplicateRecipeNameException ex,
                                                          HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                List.of(),
                request
        );
    }

    /**
     * Exception handler for validations on the recipe class
     *
     * @param ex      - exception
     * @param request - received request
     * @return - Response entity with details of validation errors and status "Bad Request"
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex,
                                                              HttpServletRequest request) {

        List<String> details = ex.getConstraintViolations()
                .stream()
                .map(violation -> violation.getPropertyPath() + ": " +
                        violation.getMessage())
                .toList();

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Recipe validation failed",
                details,
                request
        );
    }

    /**
     * Exception handler for {@link HttpMediaTypeNotSupportedException}
     *
     * @param ex      - exception
     * @param request - received request
     * @return - Response entity with details of the error populated
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request) {

        ApiError error = new ApiError(
                LocalDateTime.now(),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE.getReasonPhrase(),
                ex.getMessage(),
                List.of(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(error);
    }

    /**
     * Exception handler for illegal arguments passed to a method
     *
     * @param ex      - exception thrown
     * @param request - Received request
     * @return - Response entity with details of the error populated
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                List.of(),
                request
        );
    }

    /**
     * Generic runtime exception handler
     *
     * @param ex      - exception
     * @param request - received request
     * @return - Response Entity with an error message and status "Internal Server Error"
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleRuntimeException(Exception ex,
                                                           HttpServletRequest request) {
        logger.error("Internal Server Error " + ex.getMessage());
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred ",
                List.of(),
                request
        );
    }


}
