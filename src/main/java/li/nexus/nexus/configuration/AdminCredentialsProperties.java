package li.nexus.nexus.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.admin")
public record AdminCredentialsProperties(
        String email,
        String senhaHash) {
}
