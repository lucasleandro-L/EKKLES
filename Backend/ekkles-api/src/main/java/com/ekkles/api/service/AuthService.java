package com.ekkles.api.service;

import com.ekkles.api.dto.LoginRequest;
import com.ekkles.api.dto.LoginResponse;
import com.ekkles.api.dto.RegisterRequest;
import com.ekkles.api.exception.CredenciaisInvalidasException;
import com.ekkles.api.model.Igreja;
import com.ekkles.api.model.Membro;
import com.ekkles.api.model.Perfil;
import com.ekkles.api.model.Usuario;
import com.ekkles.api.repository.MembroRepository;
import com.ekkles.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final MembroRepository membroRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Value("${jwt.expiration-minutes:120}")
    private long expirationMinutes;

    public LoginResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha inválidos."));

        if (!usuario.isAtivo() || !passwordEncoder.matches(req.senha(), usuario.getSenha())) {
            throw new CredenciaisInvalidasException("E-mail ou senha inválidos.");
        }

        return gerarRespostaAutenticada(usuario);
    }

    public LoginResponse register(RegisterRequest req) {
        String emailNormalizado = req.email().trim().toLowerCase();

        if (usuarioRepository.findByEmailIgnoreCase(emailNormalizado).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail já está cadastrado.");
        }

        String telefoneLimpo = (req.telefone() != null && !req.telefone().isBlank())
                ? req.telefone().trim()
                : null;

        Usuario novoUsuario = Usuario.builder()
                .nome(req.nome().trim())
                .email(emailNormalizado)
                .telefone(telefoneLimpo)
                .senha(passwordEncoder.encode(req.senha()))
                .perfil(Perfil.MEMBRO)
                .ativo(true)
                .build();

        Usuario salvo = usuarioRepository.save(novoUsuario);
        return gerarRespostaAutenticada(salvo);
    }

    private LoginResponse gerarRespostaAutenticada(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getEmail())
                .issuedAt(agora)
                .expiresAt(agora.plus(expirationMinutes, ChronoUnit.MINUTES))
                .claim("perfil", usuario.getPerfil().name())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        Membro membro = membroRepository.findByUsuarioId(usuario.getId()).orElse(null);
        Igreja igreja = (membro != null) ? membro.getIgreja() : null;

        return new LoginResponse(
                token,
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                (membro != null) ? membro.getTelefone() : usuario.getTelefone(),
                usuario.getPerfil().name(),
                (igreja != null) ? igreja.getId() : null,
                (igreja != null) ? igreja.getNome() : null,
                (igreja != null && usuario.getPerfil() == Perfil.ADMIN) ? igreja.getCodigoConvite() : null
        );
    }
}