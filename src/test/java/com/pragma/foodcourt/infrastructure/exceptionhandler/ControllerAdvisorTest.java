package com.pragma.foodcourt.infrastructure.exceptionhandler;

import com.pragma.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.exception.InvalidDishDataException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
import com.pragma.foodcourt.domain.exception.RestaurantAlreadyExistsException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.exception.UserNotOwnerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ControllerAdvisorTest {

    private static final String DOMAIN_MESSAGE = "Domain error message";
    private static final String PAGE_PARAMETER = "page";
    private static final String DELETE_METHOD = "DELETE";

    private ControllerAdvisor controllerAdvisor;

    @BeforeEach
    void setUp() {

        controllerAdvisor = new ControllerAdvisor();
    }

    @Test
    void shouldReturnBadRequestForAnyInvalidDataException() {

        assertResponse(controllerAdvisor.handleInvalidDataException(new InvalidDishDataException(DOMAIN_MESSAGE)),
                HttpStatus.BAD_REQUEST, DOMAIN_MESSAGE);
        assertResponse(controllerAdvisor.handleInvalidDataException(new UserNotOwnerException(DOMAIN_MESSAGE)),
                HttpStatus.BAD_REQUEST, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnNotFoundForAnyResourceNotFoundException() {

        assertResponse(controllerAdvisor.handleResourceNotFoundException(new DishNotFoundException(DOMAIN_MESSAGE)),
                HttpStatus.NOT_FOUND, DOMAIN_MESSAGE);
        assertResponse(controllerAdvisor.handleResourceNotFoundException(new RestaurantNotFoundException(DOMAIN_MESSAGE)),
                HttpStatus.NOT_FOUND, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnConflictWhenResourceAlreadyExists() {

        assertResponse(controllerAdvisor.handleResourceAlreadyExistsException(new RestaurantAlreadyExistsException(DOMAIN_MESSAGE)),
                HttpStatus.CONFLICT, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnForbiddenWhenOperationIsForbidden() {

        assertResponse(controllerAdvisor.handleForbiddenOperationException(new NotRestaurantOwnerException(DOMAIN_MESSAGE)),
                HttpStatus.FORBIDDEN, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnServiceUnavailableWhenExternalServiceFails() {

        assertResponse(controllerAdvisor.handleExternalServiceException(new ExternalServiceException(DOMAIN_MESSAGE)),
                HttpStatus.SERVICE_UNAVAILABLE, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnBadRequestWhenRequiredParameterIsMissing() {

        MissingServletRequestParameterException exception =
                new MissingServletRequestParameterException(PAGE_PARAMETER, Integer.class.getSimpleName());

        assertResponse(controllerAdvisor.handleMissingParameterException(exception), HttpStatus.BAD_REQUEST,
                String.format(ExceptionResponseMessages.MISSING_REQUEST_PARAMETER, PAGE_PARAMETER));
    }

    @Test
    void shouldReturnMethodNotAllowedWhenHttpMethodIsNotSupported() {

        HttpRequestMethodNotSupportedException exception = new HttpRequestMethodNotSupportedException(DELETE_METHOD);

        assertResponse(controllerAdvisor.handleMethodNotSupportedException(exception), HttpStatus.METHOD_NOT_ALLOWED,
                String.format(ExceptionResponseMessages.METHOD_NOT_ALLOWED, DELETE_METHOD));
    }

    @Test
    void shouldReturnUnsupportedMediaTypeWhenContentTypeIsNotJson() {

        assertResponse(controllerAdvisor.handleMediaTypeNotSupportedException(), HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                ExceptionResponseMessages.UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    void shouldReturnNotFoundWhenPathDoesNotExist() {

        assertResponse(controllerAdvisor.handleNoResourceFoundException(), HttpStatus.NOT_FOUND,
                ExceptionResponseMessages.RESOURCE_PATH_NOT_FOUND);
    }

    @Test
    void shouldReturnConflictWhenDatabaseConstraintIsViolated() {

        DataIntegrityViolationException exception = new DataIntegrityViolationException(DOMAIN_MESSAGE);

        assertResponse(controllerAdvisor.handleDataIntegrityViolationException(exception), HttpStatus.CONFLICT,
                ExceptionResponseMessages.DATA_INTEGRITY_VIOLATION);
    }

    @Test
    void shouldReturnInternalServerErrorWithGenericMessageForUnexpectedException() {

        IllegalStateException exception = new IllegalStateException(DOMAIN_MESSAGE);

        assertResponse(controllerAdvisor.handleUnexpectedException(exception), HttpStatus.INTERNAL_SERVER_ERROR,
                ExceptionResponseMessages.UNEXPECTED_ERROR);
    }

    private void assertResponse(ResponseEntity<ExceptionResponse> response, HttpStatus expectedStatus,
                                String expectedMessage) {

        assertEquals(expectedStatus, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedMessage, response.getBody().message());
        assertEquals(expectedStatus.value(), response.getBody().statusCode());
        assertNotNull(response.getBody().timestamp());
    }
}