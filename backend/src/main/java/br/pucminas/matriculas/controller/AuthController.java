package br.pucminas.matriculas.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.Dtos.LoginRequest;
import br.pucminas.matriculas.dto.Dtos.LoginResponse;
import br.pucminas.matriculas.dto.Dtos.UsuarioResponse;
import br.pucminas.matriculas.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest pedido) {
        return auth.entrar(pedido);
    }

    @GetMapping("/eu")
    public UsuarioResponse eu(@AuthenticationPrincipal Jwt jwt) {
        return auth.perfil(jwt.getSubject());
    }
}
