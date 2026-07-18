package com.financial.config;

import com.financial.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.ldap.authentication.BindAuthenticator;
import org.springframework.security.ldap.authentication.LdapAuthenticationProvider;
import org.springframework.security.ldap.search.FilterBasedLdapUserSearch;
import org.springframework.security.ldap.DefaultSpringSecurityContextSource;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collections;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final AuthProperties authProperties;
    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(AuthProperties authProperties, CustomUserDetailsService customUserDetailsService) {
        this.authProperties = authProperties;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DefaultSpringSecurityContextSource contextSource() {
        if (authProperties.getMode() == AuthProperties.Mode.LDAP) {
            return new DefaultSpringSecurityContextSource(
                    Collections.singletonList(authProperties.getLdapUrl()),
                    authProperties.getLdapBase()
            );
        }
        // Return a dummy context source for non-LDAP modes to satisfy bean requirements
        return new DefaultSpringSecurityContextSource("ldap://localhost:389/dc=example,dc=com");
    }

    @Bean
    public AuthenticationManager authenticationManager(PasswordEncoder passwordEncoder) throws Exception {
        if (authProperties.getMode() == AuthProperties.Mode.LDAP) {
            DefaultSpringSecurityContextSource contextSource = contextSource();
            contextSource.afterPropertiesSet();

            BindAuthenticator authenticator = new BindAuthenticator(contextSource);
            authenticator.setUserDnPatterns(new String[] { authProperties.getLdapUserDnPattern() });

            // Supporting user search as a fallback / alternative
            FilterBasedLdapUserSearch userSearch = new FilterBasedLdapUserSearch(
                    "", "(uid={0})", contextSource
            );
            authenticator.setUserSearch(userSearch);

            LdapAuthenticationProvider ldapProvider = new LdapAuthenticationProvider(authenticator);
            return new ProviderManager(Collections.singletonList(ldapProvider));
        } else {
            DaoAuthenticationProvider daoProvider = new DaoAuthenticationProvider();
            daoProvider.setUserDetailsService(customUserDetailsService);
            daoProvider.setPasswordEncoder(passwordEncoder);
            return new ProviderManager(Collections.singletonList(daoProvider));
        }
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.disable())) // to allow H2 Console if needed
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/h2-console/**"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
