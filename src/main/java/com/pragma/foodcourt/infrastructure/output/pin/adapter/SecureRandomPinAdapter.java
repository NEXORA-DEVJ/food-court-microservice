package com.pragma.foodcourt.infrastructure.output.pin.adapter;

import com.pragma.foodcourt.domain.spi.IPinGeneratorPort;
import com.pragma.foodcourt.domain.util.DomainConstants;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class SecureRandomPinAdapter implements IPinGeneratorPort {

    private static final int DECIMAL_DIGITS = 10;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generatePin() {

        StringBuilder pin = new StringBuilder();

        while (pin.length() < DomainConstants.ORDER_PIN_LENGTH) {

            pin.append(secureRandom.nextInt(DECIMAL_DIGITS));
        }

        return pin.toString();
    }
}