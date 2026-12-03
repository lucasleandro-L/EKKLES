package com.ekkles.api.service;

import com.ekkles.api.dto.*;
import com.ekkles.api.exception.*;
import com.ekkles.api.model.*;
import com.ekkles.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IgrejaService {

    private final IgrejaRepository igrejaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MembroRepository membroRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public IgrejaResponse cadastrarIgrejaComAdmin(CriarIgrejaRequest req) {
        String telefoneDigits = req.telefoneAdmin().replaceAll("\\D", "");
        if (telefoneDigits.length() < 10 || telefoneDigits.length() > 11) {
            throw new RegraDeNegocioException("Informe um telefone válido com DDD (10 ou 11 dígitos).");
        }
        if (igrejaRepository.existsByAdminTelefone(telefoneDigits)) {
            throw new ConflitoException("Já existe uma igreja/administrador vinculado a este telefone.");
        }

        // Gera código único no formato PREFIXO-XXXX (ex: PIB-7766)
        String prefixo = req.nomeIgreja().trim()
                .replaceAll("[^A-Za-zÀ-ÿ ]", "")
                .toUpperCase();
        String sigla = prefixo.length() >= 3 ? prefixo.substring(0, 3) : "EKK";
        String codigo = sigla + "-" + telefoneDigits.substring(telefoneDigits.length() - 4);
        int sufixo = 1;
        while (igrejaRepository.existsByCodigoConviteIgnoreCase(codigo)) {
            codigo = sigla + "-" + telefoneDigits.substring(telefoneDigits.length() - 3) + (sufixo++);
        }

        Igreja igreja = igrejaRepository.save(Igreja.builder()
                .nome(req.nomeIgreja().trim())
                .cidadeEstado(req.cidadeEstado() != null ? req.cidadeEstado().trim() : "Brasil")
                .codigoConvite(codigo)
                .adminTelefone(telefoneDigits)
                .build());

        String emailFinal = (req.emailAdmin() != null && !req.emailAdmin().isBlank())
                ? req.emailAdmin().trim()
                : telefoneDigits + "@ekkles.app";

        String senhaFinal = (req.senhaAdmin() != null && !req.senhaAdmin().isBlank())
                ? req.senhaAdmin()
                : "123456";

        Usuario admin = Usuario.builder()
                .nome(req.nomeAdmin().trim())
                .email(emailFinal)
                .senha(passwordEncoder.encode(senhaFinal))
                .perfil(Perfil.ADMIN)
                .build();
        admin = usuarioRepository.save(admin);

        Membro membroAdmin = Membro.builder()
                .nome(req.nomeAdmin().trim())
                .telefone(telefoneDigits)
                .status(StatusMembro.ATIVO)
                .usuario(admin)
                .build();
        membroRepository.save(membroAdmin);

        return new IgrejaResponse(
                igreja.getId(),
                igreja.getNome(),
                igreja.getCidadeEstado(),
                igreja.getCodigoConvite(),
                igreja.getAdminTelefone(),
                admin.getId()
        );
    }

    @Transactional
    public IgrejaResponse entrarPorCodigo(EntrarIgrejaRequest req) {
        Igreja igreja = igrejaRepository.findByCodigoConviteIgnoreCase(req.codigoConvite().trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Código de convite inválido ou igreja não encontrada."));

        if (req.usuarioId() != null) {
            Usuario usuario = usuarioRepository.findById(req.usuarioId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

            // Cria automaticamente o registro de Membro caso ainda não exista
            if (membroRepository.findByUsuarioId(usuario.getId()).isEmpty()) {
                Membro novoMembro = Membro.builder()
                        .nome(usuario.getNome())
                        .status(StatusMembro.ATIVO)
                        .usuario(usuario)
                        .build();
                membroRepository.save(novoMembro);
            }
        }

        return new IgrejaResponse(
                igreja.getId(),
                igreja.getNome(),
                igreja.getCidadeEstado(),
                igreja.getCodigoConvite(),
                igreja.getAdminTelefone(),
                null
        );
    }
}