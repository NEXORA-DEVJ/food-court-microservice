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

    private final IUserFeignClient userFeignClient;

    @Override
    public Optional<String> findRoleByUserId(Long userId) {

        try {

            UserFeignResponseDto userResponse = userFeignClient.findUserById(userId);

            return Optional.ofNullable(userResponse).map(UserFeignResponseDto::getRole);

        } catch (FeignException.NotFound exception) {

            log.warn("User with id {} was not found in users microservice", userId, exception);

            return Optional.empty();

        } catch (FeignException exception) {

            log.error("Error communicating with users microservice for user id {}", userId, exception);
            throw new ExternalServiceException("Error communicating with users service");
        }
    }
}