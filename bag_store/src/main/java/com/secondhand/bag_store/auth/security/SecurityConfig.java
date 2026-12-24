package com.secondhand.bag_store.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CustomUserDetailsService userDetailsService
    ) {

        this.jwtAuthenticationFilter =
                jwtAuthenticationFilter;

        this.userDetailsService =
                userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                .csrf(csrf ->
                        csrf.disable()
                )

                .cors(cors ->
                        cors.configurationSource(
                                corsConfigurationSource()
                        )
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        /*
                         * PUBLIC AUTH
                         */
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register",
                                "/api/auth/forgot-password",
                                "/api/auth/reset-password",
                                "/api/auth/verify-email"
                        ).permitAll()

                        /*
                         * PUBLIC STORE (read-only)
                         */
                        .requestMatchers(
                                "/api/products/**",
                                "/api/categories/**",
                                "/api/customization/**"
                        ).permitAll()

                        /*
                         * PUBLIC BLOG (read-only). Writes are under
                         * /api/admin/blog/** and fall through to
                         * .anyRequest().authenticated() +
                         * @PreAuthorize("hasRole('ADMIN')") on
                         * AdminBlogController, same pattern as everything
                         * else under /api/admin/**.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/blog/**"
                        ).permitAll()

                        /*
                         * PUBLIC CONTACT FORM - anyone (logged in or not)
                         * can submit it.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/contact"
                        ).permitAll()

                        /*
                         * PUBLIC SITE CONTENT (read-only) - About Us,
                         * Contact Us and Return Policy text, editable by
                         * admins under /api/admin/content/** which falls
                         * through to .anyRequest().authenticated() +
                         * @PreAuthorize("hasRole('ADMIN')") on
                         * AdminSiteContentController.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/content/**"
                        ).permitAll()

                        /*
                         * Uploaded product images. These are served as
                         * plain static files (see WebConfig), so they
                         * need to load in a normal <img src="..."> tag
                         * without a JWT attached - same reasoning as
                         * products/categories above. Only GET is public;
                         * the actual upload endpoint is
                         * POST /api/admin/uploads/image, which is NOT
                         * matched here and falls through to
                         * .anyRequest().authenticated() + the
                         * @PreAuthorize("hasRole('ADMIN')") on
                         * UploadController.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/uploads/**"
                        ).permitAll()

                        /*
                         * FIX: reviews used to be under the same blanket
                         * permitAll() as products/categories above, which
                         * meant POST /api/reviews (creating a review, which
                         * requires a logged-in Authentication) was also
                         * technically open to anonymous requests - Spring
                         * Security would let the request through, and it
                         * would only fail later inside the controller with
                         * a confusing error instead of a clean 401. Only
                         * the read endpoint (GET) should be public; writes
                         * (POST) fall through to .anyRequest().authenticated()
                         * below like every other write endpoint.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/reviews/**"
                        ).permitAll()

                        /*
                         * FIX: the payment gateway calls this endpoint
                         * directly after the user finishes paying on ITS
                         * site, not through our own logged-in session -
                         * there's no user JWT available at that point.
                         * Leaving this behind .anyRequest().authenticated()
                         * would make real gateway callbacks fail with 401.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/payments/callback"
                        ).permitAll()

                        /*
                         * DOCUMENTATION
                         */
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml"
                        ).permitAll()

                        /*
                         * HEALTH
                         */
                        .requestMatchers(
                                "/actuator/health"
                        ).permitAll()

                        /*
                         * EVERYTHING ELSE
                         */
                        .anyRequest()
                        .authenticated()
                )

                .authenticationProvider(
                        authenticationProvider()
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, authException) -> {

                                    response.setStatus(
                                            HttpStatus.UNAUTHORIZED.value()
                                    );

                                    response.setContentType(
                                            MediaType.APPLICATION_JSON_VALUE
                                    );

                                    response.getWriter().write(
                                            """
                                            {
                                              "status": 401,
                                              "message": "احراز هویت الزامی است",
                                              "timestamp": "%s"
                                            }
                                            """.formatted(
                                                    LocalDateTime.now()
                                            )
                                    );
                                }
                        )

                        .accessDeniedHandler(
                                (request, response, accessDeniedException) -> {

                                    response.setStatus(
                                            HttpStatus.FORBIDDEN.value()
                                    );

                                    response.setContentType(
                                            MediaType.APPLICATION_JSON_VALUE
                                    );

                                    response.getWriter().write(
                                            """
                                            {
                                              "status": 403,
                                              "message": "دسترسی غیرمجاز",
                                              "timestamp": "%s"
                                            }
                                            """.formatted(
                                                    LocalDateTime.now()
                                            )
                                    );
                                }
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        /*
         * Development frontend.
         */
        configuration.setAllowedOrigins(
                List.of(
                        "http://localhost:3000",
                        "http://127.0.0.1:3000"
                )
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of("*")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        userDetailsService
                );

        provider.setPasswordEncoder(
                passwordEncoder()
        );

        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {

        return configuration.getAuthenticationManager();
    }
}