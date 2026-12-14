package com.pragma.foodcourt.infrastructure.exceptionhandler;

import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.exception.InvalidDishDataException;
import com.pragma.foodcourt.domain.exception.InvalidRestaurantDataException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
import com.pragma.foodcourt.domain.exception.OwnerNotFoundException;
import com.pragma.foodcourt.domain.exception.RestaurantAlreadyExistsException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.exception.UserNotOwnerException;
import com.pragma.foodcourt.domain.util.DomainConstants;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler({
            InvalidRestaurantDataException.class,
            UserNotOwnerException.class,
            InvalidDishDataException.class
    })
    public ResponseEntity<ExceptionResponse> handleBadRequestDomainExceptions(RuntimeException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({
            OwnerNotFoundException.class,
            RestaurantNotFoundException.class,
            CategoryNotFoundException.class,
            DishNotFoundException.class
    })
    public ResponseEntity<ExceptionResponse> handleNotFoundDomainExceptions(RuntimeException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(RestaurantAlreadyExistsException.class)
    public ResponseEntity<ExceptionResponse> handleRestaurantAlreadyExistsException(
            RestaurantAlreadyExistsException exception
    ) {
        return buildResponse(exception.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(NotRestaurantOwnerException.class)
    public ResponseEntity<ExceptionResponse> handleNotRestaurantOwnerException(NotRestaurantOwnerException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ExceptionResponse> handleExternalServiceException(ExternalServiceException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleValidationException(MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return buildResponse(message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionResponse> handleUnreadableMessageException() {

        return buildResponse("Malformed JSON request or invalid field format", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ExceptionResponse> handleTypeMismatchException() {

        return buildResponse("Invalid path or query parameter format", HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<ExceptionResponse> buildResponse(String message, HttpStatus status) {

        ExceptionResponse response = new ExceptionResponse(
                message,
                status.value(),
                LocalDateTime.now(ZoneId.of(DomainConstants.TIME_ZONE_ID))
        );

        return ResponseEntity.status(status).body(response);
    }
}