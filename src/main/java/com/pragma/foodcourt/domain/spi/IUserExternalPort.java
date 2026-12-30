package com.pragma.foodcourt.domain.spi;

import java.util.Optional;

public interface IUserExternalPort {

    Optional<String> findRoleByUserId(Long userId);

    Optional<String> findPhoneByUserId(Long userId);
}