package com.pragma.foodcourt.domain.util;

import com.pragma.foodcourt.domain.model.RoleName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DomainMessagesTest {

    private static final Long RESOURCE_ID = 7L;

    @Test
    void shouldBuildRequiredFieldMessageWithFieldLabel() {

        assertEquals("Restaurant name is required", DomainMessages.requiredField(FieldName.RESTAURANT_NAME));
    }

    @Test
    void shouldBuildMaxLengthMessageWithFieldLabelAndLimit() {

        assertEquals("Description must have at most 500 characters",
                DomainMessages.maxLengthExceeded(FieldName.DESCRIPTION, DomainConstants.MAX_DISH_DESCRIPTION_LENGTH));
    }

    @Test
    void shouldBuildNotFoundMessageWithResourceLabelAndId() {

        assertEquals("Dish with id 7 was not found", DomainMessages.notFoundById(ResourceName.DISH, RESOURCE_ID));
        assertEquals("Category with id 7 was not found", DomainMessages.notFoundById(ResourceName.CATEGORY, RESOURCE_ID));
    }

    @Test
    void shouldBuildInvalidIdMessageWithResourceLabel() {

        assertEquals("Owner id must be a positive number", DomainMessages.invalidId(ResourceName.OWNER));
    }

    @Test
    void shouldBuildUserWithoutRoleMessage() {

        assertEquals("User with id 7 does not have OWNER role",
                DomainMessages.userWithoutRole(RESOURCE_ID, RoleName.OWNER.name()));
    }

    @Test
    void shouldBuildMinimumValueMessageWithFieldLabelAndMinimum() {

        assertEquals("Page size must be greater than or equal to 1",
                DomainMessages.minimumValue(FieldName.PAGE_SIZE, DomainConstants.MIN_PAGE_SIZE));
    }

    @Test
    void shouldBuildDishNotAvailableMessageWithDishId() {

        assertEquals("Dish with id 7 is not available", DomainMessages.dishNotAvailable(RESOURCE_ID));
    }
}