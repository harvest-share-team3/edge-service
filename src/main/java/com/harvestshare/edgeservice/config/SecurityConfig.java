package com.harvestshare.edgeservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.server.ServerOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.server.WebSessionServerOAuth2AuthorizedClientRepository;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

	@Bean
	SecurityWebFilterChain springSecurityFilterChain(
			ServerHttpSecurity http, ReactiveClientRegistrationRepository clientRegistrations) {
		return http
				.authorizeExchange(exchange -> exchange
						.pathMatchers("/actuator/health/**").permitAll() // probes
						.anyExchange().authenticated())                  // every route needs login
				.exceptionHandling(exceptions -> exceptions              // 401, not a redirect
						.authenticationEntryPoint(new HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED)))
				.oauth2Login(Customizer.withDefaults())                  // OIDC login
				.logout(logout -> logout
						.logoutSuccessHandler(oidcLogoutSuccessHandler(clientRegistrations)))
				// CSRF protection stays ON (the default): never disable it on a browser-facing service.
				.build();
	}

	// After logging out here, also end the session in Keycloak (RP-initiated logout).
	private ServerLogoutSuccessHandler oidcLogoutSuccessHandler(
			ReactiveClientRegistrationRepository clientRegistrations) {
		var handler = new OidcClientInitiatedServerLogoutSuccessHandler(clientRegistrations);
		handler.setPostLogoutRedirectUri("{baseUrl}");
		return handler;
	}

	// Keep each user's tokens in the web session (stored in Redis), not in this replica's memory.
	@Bean
	ServerOAuth2AuthorizedClientRepository authorizedClientRepository() {
		return new WebSessionServerOAuth2AuthorizedClientRepository();
	}
}
