package com.ekkles.api.service;

import com.ekkles.api.dto.*;
import com.ekkles.api.exception.*;
import com.ekkles.api.model.*;
import com.ekkles.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartamentoMembroService {

    private final DepartamentoRepository departamentoRepository;
    private final MembroRepository membroRepository;

    /**
     * Lista apenas os membros ativos cadastrados na mesma igreja do departamento,
     * permitindo ao líder escolher quem adicionar.
     */
    @Transactional(readOnly = true)
    public List<MembroResumo> listarMembrosDisponiveisDaIgreja(Long departamentoId, Long liderMembroId) {
        Departamento depto = validarPermissaoLiderNaMesmaIgreja(departamentoId, liderMembroId);
        Long igrejaId = depto.getIgreja().getId();

        return membroRepository.findByIgrejaIdAndStatus(igrejaId, StatusMembro.ATIVO)
                .stream()
                .map(m -> new MembroResumo(m.getId(), m.getNome()))
                .toList();
    }

    /**
     * Adiciona um membro ao departamento garantindo que:
     * 1) O solicitante é o líder do departamento;
     * 2) Líder, departamento e membro pertencem à mesma igreja.
     */
    @Transactional
    public void adicionarMembroAoDepartamento(Long departamentoId, AdicionarMembroDepartamentoRequest req) {
        Departamento depto = validarPermissaoLiderNaMesmaIgreja(departamentoId, req.liderMembroId());

        Membro membroAlvo = membroRepository.findById(req.membroId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro não encontrado."));

        if (membroAlvo.getIgreja() == null || !membroAlvo.getIgreja().getId().equals(depto.getIgreja().getId())) {
            throw new RegraDeNegocioException("Só é permitido adicionar membros cadastrados na mesma igreja do departamento.");
        }

        if (depto.getMembros().contains(membroAlvo)) {
            throw new ConflitoException("Este membro já faz parte do departamento " + depto.getNome() + ".");
        }

        depto.getMembros().add(membroAlvo);
        departamentoRepository.save(depto);
    }

    @Transactional
    public void removerMembroDoDepartamento(Long departamentoId, Long membroId, Long liderMembroId) {
        Departamento depto = validarPermissaoLiderNaMesmaIgreja(departamentoId, liderMembroId);
        depto.getMembros().removeIf(m -> m.getId().equals(membroId));
        departamentoRepository.save(depto);
    }

    private Departamento validarPermissaoLiderNaMesmaIgreja(Long departamentoId, Long liderMembroId) {
        Departamento depto = departamentoRepository.findById(departamentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Departamento não encontrado."));

        Membro lider = membroRepository.findById(liderMembroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Líder não encontrado."));

        if (depto.getIgreja() == null || lider.getIgreja() == null
                || !depto.getIgreja().getId().equals(lider.getIgreja().getId())) {
            throw new RegraDeNegocioException("O líder e o departamento devem pertencer à mesma igreja.");
        }

        if (depto.getLider() == null || !depto.getLider().getId().equals(lider.getId())) {
            throw new RegraDeNegocioException("Apenas o líder responsável por este departamento pode gerenciar seus membros.");
        }

        return depto;
    }
}