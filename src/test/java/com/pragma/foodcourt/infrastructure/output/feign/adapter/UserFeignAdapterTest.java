package com.pragma.foodcourt.infrastructure.output.feign.adapter;

import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.model.RoleName;
import com.pragma.foodcourt.infrastructure.output.feign.client.IUserFeignClient;
import com.pragma.foodcourt.infrastructure.output.feign.dto.UserFeignResponseDto;
import feign.FeignException;
import feign.Request;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserFeignAdapterTest {

    private static final Long USER_ID = 1L;

    @Mock
    private IUserFeignClient userFeignClient;

    @InjectMocks
    private UserFeignAdapter userFeignAdapter;

    private Request dummyRequest;

    @BeforeEach
    void setUp() {

        dummyRequest = Request.create(
                Request.HttpMethod.GET,
                "/api/v1/users/1",
                Collections.emptyMap(),
                new byte[0],
                StandardCharsets.UTF_8,
                null
        );
    }

    @Test
    void shouldReturnRoleWhenUserExistsInUsersService() {

        UserFeignResponseDto responseDto = new UserFeignResponseDto();
        responseDto.setId(USER_ID);
        responseDto.setRole(RoleName.OWNER.name());
        when(userFeignClient.findUserById(USER_ID)).thenReturn(responseDto);

        Optional<String> result = userFeignAdapter.findRoleByUserId(USER_ID);

        assertTrue(result.isPresent());
        assertEquals(RoleName.OWNER.name(), result.get());
        verify(userFeignClient, times(1)).findUserById(USER_ID);
    }

    @Test
    void shouldReturnPhoneWhenUserExistsInUsersService() {

        UserFeignResponseDto responseDto = new UserFeignResponseDto();
        responseDto.setId(USER_ID);
        responseDto.setPhone("+573001112233");
        when(userFeignClient.findUserById(USER_ID)).thenReturn(responseDto);

        Optional<String> result = userFeignAdapter.findPhoneByUserId(USER_ID);

        assertEquals(Optional.of("+573001112233"), result);
        verify(userFeignClient, times(1)).findUserById(USER_ID);
    }

    @Test
    void shouldReturnEmptyOptionalWhenResponseBodyIsNull() {

        when(userFeignClient.findUserById(USER_ID)).thenReturn(null);

        Optional<String> result = userFeignAdapter.findRoleByUserId(USER_ID);

        assertTrue(result.isEmpty());
        verify(userFeignClient, times(1)).findUserById(USER_ID);
    }

    @Test
    void shouldReturnEmptyOptionalWhenRoleIsNull() {

        UserFeignResponseDto responseDto = new UserFeignResponseDto();
        responseDto.setId(USER_ID);
        responseDto.setRole(null);
        when(userFeignClient.findUserById(USER_ID)).thenReturn(responseDto);

        Optional<String> result = userFeignAdapter.findRoleByUserId(USER_ID);

        assertTrue(result.isEmpty());
        verify(userFeignClient, times(1)).findUserById(USER_ID);
    }

    @Test
    void shouldReturnEmptyOptionalWhenUsersServiceReturnsNotFound() {

        FeignException.NotFound notFoundException = new FeignException.NotFound(
                "User not found",
                dummyRequest,
                new byte[0],
                Collections.emptyMap()
        );
        when(userFeignClient.findUserById(USER_ID)).thenThrow(notFoundException);

        Optional<String> result = userFeignAdapter.findRoleByUserId(USER_ID);

        assertTrue(result.isEmpty());
        verify(userFeignClient, times(1)).findUserById(USER_ID);
    }

    @Test
    void shouldThrowExternalServiceExceptionWhenUsersServiceIsUnavailable() {

        FeignException.ServiceUnavailable unavailableException = new FeignException.ServiceUnavailable(
                "Service unavailable",
                dummyRequest,
                new byte[0],
                Collections.emptyMap()
        );
        when(userFeignClient.findUserById(USER_ID)).thenThrow(unavailableException);

        assertThrows(ExternalServiceException.class, () -> userFeignAdapter.findRoleByUserId(USER_ID));
        verify(userFeignClient, times(1)).findUserById(USER_ID);
    }
}