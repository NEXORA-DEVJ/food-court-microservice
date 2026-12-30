package com.pragma.foodcourt.infrastructure.configuration;

import com.pragma.foodcourt.domain.model.RoleName;
import com.pragma.foodcourt.infrastructure.input.rest.ApiPaths;
import com.pragma.foodcourt.infrastructure.security.JwtAuthenticationFilter;
import com.pragma.foodcourt.infrastructure.security.JwtTokenParser;
import com.pragma.foodcourt.infrastructure.security.RestAccessDeniedHandler;
import com.pragma.foodcourt.infrastructure.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private static final String ERROR_PATH = "/error";
    private static final String[] DOCUMENTATION_PATHS = {"/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**"};

    private final JwtTokenParser jwtTokenParser;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    // CSRF is disabled on purpose: the token travels in the Authorization header, not in cookies.
    @SuppressWarnings("java:S4502")
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(DOCUMENTATION_PATHS).permitAll()
                        .requestMatchers(ERROR_PATH).permitAll()
                        .requestMatchers(HttpMethod.POST, ApiPaths.RESTAURANTS).hasRole(RoleName.ADMIN.name())
                        .requestMatchers(HttpMethod.GET, ApiPaths.RESTAURANTS).hasRole(RoleName.CLIENT.name())
                        .requestMatchers(HttpMethod.POST, ApiPaths.RESTAURANT_EMPLOYEES).hasRole(RoleName.OWNER.name())
                        .requestMatchers(HttpMethod.GET, ApiPaths.RESTAURANT_DISHES).hasRole(RoleName.CLIENT.name())
                        .requestMatchers(HttpMethod.POST, ApiPaths.DISHES).hasRole(RoleName.OWNER.name())
                        .requestMatchers(HttpMethod.PATCH, ApiPaths.ANY_DISH).hasRole(RoleName.OWNER.name())
                        .requestMatchers(HttpMethod.PATCH, ApiPaths.DISH_STATUS).hasRole(RoleName.OWNER.name())
                        .requestMatchers(HttpMethod.POST, ApiPaths.ORDERS).hasRole(RoleName.CLIENT.name())
                        .requestMatchers(HttpMethod.GET, ApiPaths.ORDERS).hasRole(RoleName.EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, ApiPaths.ORDER_ASSIGNMENT).hasRole(RoleName.EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, ApiPaths.ORDER_READY).hasRole(RoleName.EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, ApiPaths.ORDER_DELIVERY).hasRole(RoleName.EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, ApiPaths.ORDER_CANCELLATION).hasRole(RoleName.CLIENT.name())
                        .anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler))
                .addFilterBefore(new JwtAuthenticationFilter(jwtTokenParser), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}