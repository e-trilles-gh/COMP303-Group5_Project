package com.marketplace.microservice1;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.config.web.server.ServerHttpSecurity;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Configuration
@EnableWebFluxSecurity
public class WebSecurityConfig {

	@Bean
	public MapReactiveUserDetailsService userDetailsService() {
	
	    UserDetails user = User.builder()
	            .username("admin")
	            .password(passwordEncoder().encode("admin123"))
	            .roles("USER")
	            .build();
	
	    return new MapReactiveUserDetailsService(user);
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
	    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}
	
	@Bean
	public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
	
		return http
	            .authorizeExchange(exchange -> exchange
	                    .pathMatchers("/", "/home", "/login").permitAll()
	                    .anyExchange().authenticated()
	            )
	            .formLogin(form -> form.loginPage("/login"))
	            .build();
	}

}
