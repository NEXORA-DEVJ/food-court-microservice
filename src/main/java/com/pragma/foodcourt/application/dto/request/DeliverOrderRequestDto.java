package com.pragma.foodcourt.application.dto.request;

import com.pragma.foodcourt.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverOrderRequestDto {

    @Schema(description = "PIN that the client received by SMS", example = "012345")
    @NotBlank(message = RequestValidationMessages.PIN_REQUIRED)
    private String pin;
}