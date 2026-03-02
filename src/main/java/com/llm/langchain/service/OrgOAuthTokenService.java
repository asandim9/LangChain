package com.llm.langchain.service;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.stereotype.Service;

@Service
public class OrgOAuthTokenService {

    private final OAuth2AuthorizedClientManager manager;

    public OrgOAuthTokenService(OAuth2AuthorizedClientManager manager) {
        this.manager = manager;
    }

    public String getBearerToken() {
        OAuth2AuthorizeRequest req = OAuth2AuthorizeRequest
                .withClientRegistrationId("org-iam")
                .principal("langchain4j-app") // stable id for client_credentials
                .build();

        OAuth2AuthorizedClient client = manager.authorize(req);
        if (client == null || client.getAccessToken() == null) {
            throw new IllegalStateException("Failed to obtain OAuth2 access token (org-iam)");
        }
        return client.getAccessToken().getTokenValue();
    }
}
