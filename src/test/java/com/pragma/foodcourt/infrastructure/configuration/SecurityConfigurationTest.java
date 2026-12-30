package com.pragma.foodcourt.infrastructure.configuration;

import com.pragma.foodcourt.domain.model.RoleName;
import com.pragma.foodcourt.infrastructure.security.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigurationTest {

    private static final String RESTAURANTS_URL = "/api/v1/restaurants";
    private static final String DISHES_URL = "/api/v1/dishes";
    private static final String DISH_BY_ID_URL = "/api/v1/dishes/{id}";
    private static final String DISH_STATUS_URL = "/api/v1/dishes/{id}/status";
    private static final String RESTAURANT_EMPLOYEES_URL = "/api/v1/restaurants/{restaurantId}/employees";
    private static final String RESTAURANT_DISHES_URL = "/api/v1/restaurants/{restaurantId}/dishes";
    private static final String ORDERS_URL = "/api/v1/orders";
    private static final String ORDER_ASSIGNMENT_URL = "/api/v1/orders/{id}/assign";
    private static final String ORDER_READY_URL = "/api/v1/orders/{id}/ready";
    private static final String ORDER_DELIVERY_URL = "/api/v1/orders/{id}/deliver";
    private static final String PIN_BODY = "{\"pin\": \"012345\"}";
    private static final String ORDER_CANCELLATION_URL = "/api/v1/orders/{id}/cancel";
    private static final Long ORDER_ID = 1L;
    private static final String ORDER_BODY = "{\"restaurantId\":1,\"dishes\":[{\"dishId\":1,\"quantity\":2}]}";
    private static final Long RESTAURANT_ID = 1L;
    private static final String EMPTY_BODY = "{}";
    private static final Long USER_ID = 1L;
    private static final Long DISH_ID = 1L;
    private static final long ONE_HOUR_SECONDS = 3600L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SecretKey jwtSigningKey;

    @Test
    void shouldReturnUnauthorizedWhenCreatingRestaurantWithoutToken() throws Exception {

        mockMvc.perform(post(RESTAURANTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(SecurityConstants.AUTHENTICATION_REQUIRED_MESSAGE));
    }

    @Test
    void shouldReturnForbiddenWhenOwnerTriesToCreateRestaurant() throws Exception {

        mockMvc.perform(post(RESTAURANTS_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetAdminReachCreateRestaurantEndpoint() throws Exception {

        mockMvc.perform(post(RESTAURANTS_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnForbiddenWhenAdminTriesToCreateDish() throws Exception {

        mockMvc.perform(post(DISHES_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetOwnerReachCreateDishEndpoint() throws Exception {

        mockMvc.perform(post(DISHES_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorizedWhenUpdatingDishWithoutToken() throws Exception {

        mockMvc.perform(patch(DISH_BY_ID_URL, DISH_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenClientTriesToUpdateDish() throws Exception {

        mockMvc.perform(patch(DISH_BY_ID_URL, DISH_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnForbiddenWhenAdminTriesToAssignEmployee() throws Exception {

        mockMvc.perform(post(RESTAURANT_EMPLOYEES_URL, RESTAURANT_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetOwnerReachAssignEmployeeEndpoint() throws Exception {

        mockMvc.perform(post(RESTAURANT_EMPLOYEES_URL, RESTAURANT_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorizedWhenChangingDishStatusWithoutToken() throws Exception {

        mockMvc.perform(patch(DISH_STATUS_URL, DISH_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenEmployeeTriesToChangeDishStatus() throws Exception {

        mockMvc.perform(patch(DISH_STATUS_URL, DISH_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.EMPLOYEE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetOwnerReachChangeDishStatusEndpoint() throws Exception {

        mockMvc.perform(patch(DISH_STATUS_URL, DISH_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorizedWhenListingRestaurantsWithoutToken() throws Exception {

        mockMvc.perform(get(RESTAURANTS_URL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenOwnerTriesToListRestaurants() throws Exception {

        mockMvc.perform(get(RESTAURANTS_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetClientListRestaurants() throws Exception {

        mockMvc.perform(get(RESTAURANTS_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnUnauthorizedWhenListingRestaurantDishesWithoutToken() throws Exception {

        mockMvc.perform(get(RESTAURANT_DISHES_URL, RESTAURANT_ID))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenOwnerTriesToListRestaurantDishes() throws Exception {

        mockMvc.perform(get(RESTAURANT_DISHES_URL, RESTAURANT_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetClientReachRestaurantDishesEndpoint() throws Exception {

        mockMvc.perform(get(RESTAURANT_DISHES_URL, RESTAURANT_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnUnauthorizedWhenCreatingOrderWithoutToken() throws Exception {

        mockMvc.perform(post(ORDERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenEmployeeTriesToCreateOrder() throws Exception {

        mockMvc.perform(post(ORDERS_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.EMPLOYEE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetClientReachCreateOrderEndpoint() throws Exception {

        mockMvc.perform(post(ORDERS_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnUnauthorizedWhenListingOrdersWithoutToken() throws Exception {

        mockMvc.perform(get(ORDERS_URL).param("status", "PENDING"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenClientTriesToListOrders() throws Exception {

        mockMvc.perform(get(ORDERS_URL)
                        .param("status", "PENDING")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetEmployeeReachListOrdersEndpoint() throws Exception {

        mockMvc.perform(get(ORDERS_URL)
                        .param("status", "PENDING")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.EMPLOYEE)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Employee is not assigned to any restaurant"));
    }

    @Test
    void shouldReturnUnauthorizedWhenAssigningOrderWithoutToken() throws Exception {

        mockMvc.perform(patch(ORDER_ASSIGNMENT_URL, ORDER_ID))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenOwnerTriesToAssignOrder() throws Exception {

        mockMvc.perform(patch(ORDER_ASSIGNMENT_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetEmployeeReachAssignOrderEndpoint() throws Exception {

        mockMvc.perform(patch(ORDER_ASSIGNMENT_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.EMPLOYEE)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Employee is not assigned to any restaurant"));
    }

    @Test
    void shouldReturnUnauthorizedWhenMarkingOrderAsReadyWithoutToken() throws Exception {

        mockMvc.perform(patch(ORDER_READY_URL, ORDER_ID))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenClientTriesToMarkOrderAsReady() throws Exception {

        mockMvc.perform(patch(ORDER_READY_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetEmployeeReachMarkOrderAsReadyEndpoint() throws Exception {

        mockMvc.perform(patch(ORDER_READY_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.EMPLOYEE)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order with id 1 was not found"));
    }

    @Test
    void shouldReturnUnauthorizedWhenDeliveringOrderWithoutToken() throws Exception {

        mockMvc.perform(patch(ORDER_DELIVERY_URL, ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PIN_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenClientTriesToDeliverOrder() throws Exception {

        mockMvc.perform(patch(ORDER_DELIVERY_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PIN_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetEmployeeReachDeliverOrderEndpoint() throws Exception {

        mockMvc.perform(patch(ORDER_DELIVERY_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.EMPLOYEE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PIN_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Employee is not assigned to any restaurant"));
    }

    @Test
    void shouldReturnUnauthorizedWhenCancellingOrderWithoutToken() throws Exception {

        mockMvc.perform(patch(ORDER_CANCELLATION_URL, ORDER_ID))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenEmployeeTriesToCancelOrder() throws Exception {

        mockMvc.perform(patch(ORDER_CANCELLATION_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.EMPLOYEE)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetClientReachCancelOrderEndpoint() throws Exception {

        mockMvc.perform(patch(ORDER_CANCELLATION_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order with id 1 was not found"));
    }

    private String bearerTokenFor(RoleName roleName) {

        String token = Jwts.builder()
                .subject(String.valueOf(USER_ID))
                .claim(SecurityConstants.ROLE_CLAIM, roleName.name())
                .claim(Claims.EXPIRATION, Instant.now().plusSeconds(ONE_HOUR_SECONDS).getEpochSecond())
                .signWith(jwtSigningKey)
                .compact();
        return SecurityConstants.BEARER_PREFIX + token;
    }
}