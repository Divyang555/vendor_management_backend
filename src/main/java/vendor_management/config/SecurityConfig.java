package vendor_management.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

import vendor_management.security.JwtFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized")
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden")
                        )
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/auth/**", "/error").permitAll()

                        // Secured Purchase Orders endpoints (Admin only)
                        .requestMatchers(
                                "/purchase-orders",
                                "/purchase-orders/",
                                "/purchase-orders/**",
                                "/admin/purchase-orders",
                                "/admin/purchase-orders/",
                                "/admin/purchase-orders/**"
                        ).hasRole("ADMIN")

                        // Secured Vendor-specific endpoints
                        .requestMatchers("/vendor/**").hasRole("VENDOR")

                        // Secured Admin endpoints (includes employees, invoices, deliveries, vendors, dashboard, reports, vendor-performance, payments)
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Secured User endpoints
                        .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")

                        // Secured Profile endpoints
                        .requestMatchers("/profile/**").authenticated()

                        // Fallback for all other endpoints
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
