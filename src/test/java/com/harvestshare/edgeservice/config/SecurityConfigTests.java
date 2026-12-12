package com.harvestshare.edgeservice.config;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockOidcLogin;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest
@Import(SecurityConfig.class)
class SecurityConfigTests {

	@Autowired
	WebTestClient webClient;

	@MockitoBean
	ReactiveClientRegistrationRepository clientRegistrationRepository;

	@Test
	void whenLogoutAuthenticatedAndWithCsrfTokenThen302() {
		when(clientRegistrationRepository.findByRegistrationId("test"))
				.thenReturn(Mono.just(testClientRegistration()));

		webClient
				.mutateWith(mockOidcLogin())
				.mutateWith(csrf())
				.post().uri("/logout")
				.exchange()
				.expectStatus().isFound(); // redirect to Keycloak's end-session endpoint
	}

	@Test
	void whenLogoutAuthenticatedWithoutCsrfTokenThen403() {
		when(clientRegistrationRepository.findByRegistrationId("test"))
				.thenReturn(Mono.just(testClientRegistration()));

		webClient
				.mutateWith(mockOidcLogin())
				.post().uri("/logout")
				.exchange()
				.expectStatus().isForbidden(); // CSRF stays enabled
	}
		@Test
	void whenPostWithCsrfTokenThenNotForbidden() {
		webClient
				.mutateWith(mockOidcLogin())
				.mutateWith(csrf())
				.post().uri("/donation/offers")
				.exchange()
				.expectStatus().value(status -> org.assertj.core.api.Assertions.assertThat(status).isNotEqualTo(403));
	}

	@Test
	void whenPostWithoutCsrfTokenThen403() {
		webClient
				.mutateWith(mockOidcLogin())
				.post().uri("/donation/offers")
				.exchange()
				.expectStatus().isForbidden();
	}

	@Test
	void whenGetThenCsrfCookieIsSet() {
		webClient
				.mutateWith(mockOidcLogin())
				.get().uri("/user")
				.exchange()
				.expectCookie().exists("XSRF-TOKEN");
	}

	private ClientRegistration testClientRegistration() {
		return ClientRegistration.withRegistrationId("test")
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.clientId("test")
				.authorizationUri("https://sso.example.com/auth")
				.tokenUri("https://sso.example.com/token")
				.redirectUri("https://app.example.com/login/oauth2/code/test")
				.providerConfigurationMetadata(Map.of("end_session_endpoint", "https://sso.example.com/logout"))
				.build();
	}
}
