package com.llm.langchain.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;

@Configuration
public class OAuthClientConfig {

        @Bean
        public OAuth2AuthorizedClientManager authorizedClientManager(
                        ClientRegistrationRepository registrations,
                        OAuth2AuthorizedClientService clientService) {
                OAuth2AuthorizedClientProvider provider = OAuth2AuthorizedClientProviderBuilder.builder()
                                .clientCredentials()
                                .build();

                var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrations, clientService);
                manager.setAuthorizedClientProvider(provider);
                return manager;
        }
}