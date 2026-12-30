package com.pragma.foodcourt.infrastructure.output.feign.adapter;

import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.spi.IUserExternalPort;
import com.pragma.foodcourt.infrastructure.output.feign.client.IUserFeignClient;
import com.pragma.foodcourt.infrastructure.output.feign.dto.UserFeignResponseDto;
import feign.FeignException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserFeignAdapter implements IUserExternalPort {

    private static final String USER_NOT_FOUND_LOG_MESSAGE = "User with id {} was not found in users microservice";
    private static final String COMMUNICATION_ERROR_LOG_MESSAGE =
            "Error communicating with users microservice for user id {}";
    private static final String USERS_SERVICE_UNAVAILABLE_MESSAGE = "Error communicating with users service";

    private final IUserFeignClient userFeignClient;

    @Override
    public Optional<String> findRoleByUserId(Long userId) {

        return findUserById(userId).map(UserFeignResponseDto::getRole);
    }

    @Override
    public Optional<String> findPhoneByUserId(Long userId) {

        return findUserById(userId).map(UserFeignResponseDto::getPhone);
    }

    private Optional<UserFeignResponseDto> findUserById(Long userId) {

        try {

            return Optional.ofNullable(userFeignClient.findUserById(userId));

        } catch (FeignException.NotFound exception) {

            log.warn(USER_NOT_FOUND_LOG_MESSAGE, userId, exception);

            return Optional.empty();

        } catch (FeignException exception) {

            log.error(COMMUNICATION_ERROR_LOG_MESSAGE, userId, exception);
            throw new ExternalServiceException(USERS_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }
}