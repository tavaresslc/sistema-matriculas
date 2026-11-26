package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.Dtos.LoginRequest;
import br.pucminas.matriculas.dto.Dtos.LoginResponse;
import br.pucminas.matriculas.dto.Dtos.UsuarioResponse;
import br.pucminas.matriculas.exception.CredenciaisInvalidasException;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final Clock relogio;
    private final Duration validade;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtEncoder jwtEncoder, Clock relogio,
            @Value("${app.jwt.validade-horas}") long horas) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.relogio = relogio;
        this.validade = Duration.ofHours(horas);
    }

    public LoginResponse entrar(LoginRequest pedido) {
        Usuario usuario = usuarios.findByLogin(pedido.login())
                .filter(Usuario::isAtivo)
                .filter(u -> encoder.matches(pedido.senha(), u.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);

        Instant agora = Instant.now(relogio);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getId())
                .issuedAt(agora)
                .expiresAt(agora.plus(validade))
                .claim("perfil", usuario.getPerfil().name())
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();

        return new LoginResponse(token, "Bearer", UsuarioResponse.de(usuario));
    }

    public UsuarioResponse perfil(String usuarioId) {
        return usuarios.findById(usuarioId)
                .map(UsuarioResponse::de)
                .orElseThrow(CredenciaisInvalidasException::new);
    }
}
