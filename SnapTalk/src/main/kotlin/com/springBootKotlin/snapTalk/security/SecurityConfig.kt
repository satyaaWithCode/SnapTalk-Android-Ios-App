package com.springBootKotlin.snapTalk.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            // Disable CSRF for REST APIs
            .csrf { it.disable() }

            // Stateless session; no session will be created or used
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }

            // Configure request authorization
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/api/otp/**").permitAll() // OTP endpoints public
                    .requestMatchers("/api/user/**").permitAll()
                    .requestMatchers("/api/messages/**").permitAll()
                    .requestMatchers("/api/stories/**").permitAll()
                    .requestMatchers("/api/calls/**").permitAll()
                    .anyRequest().authenticated() // other endpoints protected
            }

        return http.build()
    }
}
