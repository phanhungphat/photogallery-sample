package com.saigon.photogallery.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.jwt")
@Getter
@Setter
public class JwtProperties {
    private String secret;
    private long expirationMillis = 3600000L; // default 1h
    private long refreshExpirationMillis = 1209600000L; // default 14d
    private String issuer = "photogallery";
    private String audience = "photogallery-web";
    private String header = "Authorization";
    private String prefix = "Bearer";
}
