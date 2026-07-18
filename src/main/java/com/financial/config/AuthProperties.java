package com.financial.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.auth")
public class AuthProperties {

    public enum Mode {
        DATABASE,
        LDAP
    }

    private Mode mode = Mode.DATABASE;

    // LDAP specific configs
    private String ldapUrl = "ldap://localhost:8389";
    private String ldapBase = "dc=financial,dc=com";
    private String ldapUserDnPattern = "uid={0},ou=users";
    private String ldapGroupSearchBase = "ou=groups";

    public Mode getMode() { return mode; }
    public void setMode(Mode mode) { this.mode = mode; }

    public String getLdapUrl() { return ldapUrl; }
    public void setLdapUrl(String ldapUrl) { this.ldapUrl = ldapUrl; }

    public String getLdapBase() { return ldapBase; }
    public void setLdapBase(String ldapBase) { this.ldapBase = ldapBase; }

    public String getLdapUserDnPattern() { return ldapUserDnPattern; }
    public void setLdapUserDnPattern(String ldapUserDnPattern) { this.ldapUserDnPattern = ldapUserDnPattern; }

    public String getLdapGroupSearchBase() { return ldapGroupSearchBase; }
    public void setLdapGroupSearchBase(String ldapGroupSearchBase) { this.ldapGroupSearchBase = ldapGroupSearchBase; }
}
