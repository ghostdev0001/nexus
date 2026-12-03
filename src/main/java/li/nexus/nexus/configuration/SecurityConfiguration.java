package li.nexus.nexus.configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
@EnableConfigurationProperties({
        VendedorCredentialsProperties.class,
        AdminCredentialsProperties.class
})
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository) throws Exception {
        http
                .cors(cors -> {
                })
                .csrf(csrf -> {
                })
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/auth/login",
                                "/auth/csrf",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/api-docs/**")
                        .permitAll()
                        .requestMatchers("/auth/me", "/auth/logout")
                        .authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/solicitacoes/*/aprovar")
                        .hasAnyRole("GERENTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/gerentes", "/gerentes/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/gerentes", "/gerentes/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/materiais", "/materiais/**")
                        .hasAnyRole("GERENTE", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/materiais", "/materiais/**")
                        .hasAnyRole("GERENTE", "ADMIN")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/gerentes", "/gerentes/**",
                                "/materiais", "/materiais/**")
                        .hasAnyRole("GERENTE", "VENDEDOR", "ADMIN")
                        .anyRequest()
                        .authenticated());

        return http.build();
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}