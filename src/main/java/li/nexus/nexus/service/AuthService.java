package li.nexus.nexus.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import li.nexus.nexus.dto.LoginRequest;
import li.nexus.nexus.dto.LoginResponse;
import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.repository.GerenteRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final GerenteRepository gerenteRepository;

    public LoginResponse login(
            LoginRequest loginRequest,
            HttpServletRequest request,
            HttpServletResponse response) {

        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        loginRequest.email(),
                        loginRequest.senha()));

        // Evita reutilizar o identificador de sessão pré-autenticação.
        request.getSession(true);
        request.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return usuarioAtual(authentication);
    }

    public LoginResponse usuarioAtual(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
                .orElseThrow();

        String email = authentication.getName();

        String nome = gerenteRepository.findByEmailIgnoreCase(email)
                .map(Gerente::getNome)
                .orElseGet(() -> switch (role) {
                    case "ADMIN" -> "Admin";
                    case "VENDEDOR" -> "Vendedor";
                    default -> email;
                });

        return new LoginResponse(nome, email, role);
    }
}
