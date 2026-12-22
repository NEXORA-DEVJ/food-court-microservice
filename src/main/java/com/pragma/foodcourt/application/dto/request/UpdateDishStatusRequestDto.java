package com.pragma.foodcourt.application.dto.request;

import com.pragma.foodcourt.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDishStatusRequestDto {

    @Schema(description = "true to enable the dish on the menu, false to disable it", example = "false")
    @NotNull(message = RequestValidationMessages.ACTIVE_STATUS_REQUIRED)
    private Boolean active;
}