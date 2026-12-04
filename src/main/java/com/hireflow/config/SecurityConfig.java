
package com.hireflow.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Value("${hireflow.hr.username}")
    private String hrUsername;

    @Value("${hireflow.hr.password}")
    private String hrPassword;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        UserDetails hrUser = User.builder()
                .username(hrUsername)
                .password(passwordEncoder.encode(hrPassword))
                .roles("HR")
                .build();

        return new InMemoryUserDetailsManager(hrUser);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                // Public pages
                .requestMatchers(
                    "/", "/index.html",
                    "/apply.html", "/track.html",
                    "/hr-login.html",
                    "/css/**", "/js/**", "/images/**"
                ).permitAll()

                // Public job listing
                .requestMatchers(
                    HttpMethod.GET, "/api/jobs"
                ).permitAll()

                // Public candidate application
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/candidates",
                    "/api/candidates/apply"
                ).permitAll()

                // Public application tracking
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/candidates/track"
                ).permitAll()

                // HR-only pages
                .requestMatchers(
                    "/hr-dashboard.html",
                    "/candidate-management.html",
                    "/job-management.html",
                    "/evaluation-management.html",
                    "/reports-analytics.html",
                    "/admin/**"
                ).hasRole("HR")

                // HR-only APIs
                .requestMatchers("/api/dashboard/**").hasRole("HR")
                .requestMatchers("/api/evaluations/**").hasRole("HR")
                .requestMatchers("/api/candidates/**").hasRole("HR")
                .requestMatchers("/api/jobs/**").hasRole("HR")

                .anyRequest().permitAll()
            )

            .formLogin(form -> form
                .loginPage("/hr-login.html")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/hr-dashboard.html", true)
                .failureUrl("/hr-login.html?error=true")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/hr-login.html")
            );

        return http.build();
    }
}
