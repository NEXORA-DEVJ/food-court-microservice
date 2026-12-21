package com.pragma.foodcourt.application.dto.request;

import com.pragma.foodcourt.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignEmployeeRequestDto {

    @Schema(description = "Id of the user with EMPLOYEE role, created in the users microservice", example = "7")
    @NotNull(message = RequestValidationMessages.EMPLOYEE_ID_REQUIRED)
    private Long employeeId;
}