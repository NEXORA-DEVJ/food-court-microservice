package com.pragma.foodcourt.domain.spi;

public interface ISmsNotificationPort {

    void sendSms(String phone, String message);
}