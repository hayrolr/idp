package com.eamrfid.tagcontrol.tcidp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.filter.ForwardedHeaderFilter;

@Configuration
public class OidcProviderConfig {

    @Value("${auth.issuer}")
    private String authIssuer;

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    SecurityFilterChain oidcChain(HttpSecurity http) throws Exception {
        var as = OAuth2AuthorizationServerConfigurer.authorizationServer();
        http.securityMatcher(as.getEndpointsMatcher())
            .with(as, c -> c.oidc(Customizer.withDefaults()))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/.well-known/**", "/oauth2/jwks").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                new LoginUrlAuthenticationEntryPoint("/idp/login"),
                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)))
            .csrf(csrf -> csrf.ignoringRequestMatchers(as.getEndpointsMatcher()));
        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain idpChain(HttpSecurity http) throws Exception {

        // Write the CSRF token to a cookie so the browser has it
        CookieCsrfTokenRepository csrfRepo = CookieCsrfTokenRepository.withHttpOnlyFalse();
        // keep the cookie and param names at defaults (cookie=XSRF-TOKEN, param=_csrf)
        // SameSite=Lax is safe for login POST; Path=/ so the Gateway sees it
        csrfRepo.setCookiePath("/");

        // For Spring Security 6, we ensure the request attribute name is "org.springframework.security.web.csrf.CsrfToken"
        // so Thymeleaf's ${_csrf.*} works. (This is the default; leaving here for clarity.)
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        // requestHandler.setCsrfRequestAttributeName("_csrf"); // not necessary unless we changed it elsewhere

        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfRepo)
                        .csrfTokenRequestHandler(requestHandler)
                        // OPTIONAL: if you want actuator open, for example:
                        .ignoringRequestMatchers("/actuator/**")
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/idp/login**", "/idp/logout**", "/css/**", "/images/**", "/actuator/**", "/error").permitAll()
                        .anyRequest().authenticated()
                )
                .logout(l -> l.disable()) // handled manually
                .formLogin(form -> form
                        .loginPage("/idp/login")  // the login page
                        .loginProcessingUrl("/idp/login")
                        .permitAll()
                        .successHandler(new SavedRequestAwareAuthenticationSuccessHandler())
                );

        // IMPORTANT when running behind Gateway / proxy:
        http.addFilterBefore(new ForwardedHeaderFilter(), CorsFilter.class);

        return http.build();

    }

    @Bean
    AuthorizationServerSettings authorizationServerSettings() {
    return AuthorizationServerSettings.builder()
        .issuer(authIssuer)
        .build();
    }

    @Bean
    public ForwardedHeaderFilter forwardedHeaderFilter() {
        return new ForwardedHeaderFilter();
    }

}