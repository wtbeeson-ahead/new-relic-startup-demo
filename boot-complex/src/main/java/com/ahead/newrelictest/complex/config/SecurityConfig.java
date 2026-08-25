package com.ahead.newrelictest.complex.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
		return new InMemoryUserDetailsManager(
				User.withUsername("admin")
						.password(passwordEncoder.encode("admin"))
						.roles("ADMIN")
						.build()
		);
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/", "/ws/**").permitAll()
						.requestMatchers("/actuator/health").permitAll()
					.requestMatchers("/api/webhooks/payments").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/reviews/moderation").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/reviews/*/flag", "/api/reviews/*/remove").hasRole("ADMIN")
						.requestMatchers(HttpMethod.GET, "/api/returns", "/api/returns/*").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/returns/*/approve", "/api/returns/*/reject",
								"/api/returns/*/receive", "/api/returns/*/refund").hasRole("ADMIN")
						.requestMatchers(HttpMethod.POST, "/api/discounts", "/api/promotions").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/discounts/*/deactivate",
								"/api/promotions/*/deactivate").hasRole("ADMIN")
						.requestMatchers(HttpMethod.POST, "/api/marketing/campaigns").hasRole("ADMIN")
						.requestMatchers(HttpMethod.GET, "/api/email-logs").hasRole("ADMIN")
						.requestMatchers(HttpMethod.GET, "/api/reports/**").hasRole("ADMIN")
						.anyRequest().authenticated()
				)
				.httpBasic(basic -> {
				})
				.formLogin(form -> {
				})
				.csrf(csrf -> csrf.disable());

		return http.build();
	}

}
