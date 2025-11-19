package com.eamrfid.tagcontrol.tcidp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;

@Configuration
public class OidcClients {

    @Value("${tcidp.issuer-base}")
    private String externalBase;

    @Value("${tcidp.client.secret}")
    private String clientSecret;

    @Bean
    RegisteredClientRepository registeredClientRepository() {
        String redirect = externalBase + "/login/oauth2/code/tcidp";

        RegisteredClient tcauthBroker = RegisteredClient.withId("tcauth-broker")
                .clientId("tcauth-broker")
                .clientSecret("{noop}"+clientSecret)
                .clientName("tcauth broker")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                // IMPORTANT: must EXACTLY match what tcauth uses at runtime
                .redirectUri(redirect)
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .scope(OidcScopes.EMAIL)
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                .build();

        return new InMemoryRegisteredClientRepository(tcauthBroker);
  }

}