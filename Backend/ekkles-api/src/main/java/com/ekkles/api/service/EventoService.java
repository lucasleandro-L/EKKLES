package com.ekkles.api.service;

import com.ekkles.api.dto.*;
import com.ekkles.api.exception.*;
import com.ekkles.api.model.*;
import com.ekkles.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventoService {

    private final EventoRepository eventoRepository;
    private final MembroRepository membroRepository;
    private final DepartamentoRepository departamentoRepository;
    private final FuncaoRepository funcaoRepository;
    private final InscricaoEventoRepository inscricaoEventoRepository;

    @Transactional(readOnly = true)
    public List<EventoResponse> listarEventos(Long membroId, boolean apenasMeusDepartamentos) {
        return eventoRepository.findAll()
                .stream()
                .filter(ev -> {
                    if (!apenasMeusDepartamentos || membroId == null) return true;
                    if (ev.getDepartamento() == null) return true; // Evento para igreja toda
                    return ev.getDepartamento().getMembros().stream()
                            .anyMatch(m -> m.getId().equals(membroId));
                })
                .map(ev -> toResponse(ev, membroId))
                .toList();
    }

    @Transactional
    public EventoResponse criar(EventoRequest req) {
        Departamento depto = req.departamentoId() != null
                ? departamentoRepository.findById(req.departamentoId()).orElse(null)
                : null;

        Funcao funcao = req.funcaoId() != null
                ? funcaoRepository.findById(req.funcaoId()).orElse(null)
                : null;

        Evento evento = Evento.builder()
                .titulo(req.titulo())
                .descricao(req.descricao())
                .dataHora(req.dataHora() != null ? req.dataHora() : LocalDateTime.now().plusDays(2))
                .local(req.local() != null ? req.local() : "Templo Principal")
                .departamento(depto)
                .funcao(funcao)
                .status(StatusEvento.AGENDADO)
                .build();

        return toResponse(eventoRepository.save(evento), null);
    }

    @Transactional
    public void inscreverMembro(Long eventoId, Long membroId) {
        if (inscricaoEventoRepository.existsByEventoIdAndMembroId(eventoId, membroId)) {
            return; // Já está inscrito
        }
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
        Membro membro = membroRepository.findById(membroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro não encontrado."));

        inscricaoEventoRepository.save(InscricaoEvento.builder()
                .evento(evento)
                .membro(membro)
                .dataConfirmacao(LocalDateTime.now())
                .build());
    }

    @Transactional
    public void cancelarInscricao(Long eventoId, Long membroId) {
        inscricaoEventoRepository.findByEventoIdAndMembroId(eventoId, membroId)
                .ifPresent(inscricaoEventoRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<InscritoResumoResponse> listarInscritos(Long eventoId) {
        return inscricaoEventoRepository.findByEventoId(eventoId)
                .stream()
                .map(insc -> new InscritoResumoResponse(
                        insc.getMembro().getId(),
                        insc.getMembro().getNome(),
                        insc.getEvento().getDepartamento() != null ? insc.getEvento().getDepartamento().getNome() : "Igreja toda",
                        insc.getEvento().getFuncao() != null ? insc.getEvento().getFuncao().getNome() : "Membro",
                        insc.getDataConfirmacao()
                ))
                .toList();
    }

    private EventoResponse toResponse(Evento ev, Long membroId) {
        String publico = "Igreja toda";
        if (ev.getDepartamento() != null && ev.getFuncao() != null) {
            publico = ev.getDepartamento().getNome() + " · " + ev.getFuncao().getNome();
        } else if (ev.getDepartamento() != null) {
            publico = ev.getDepartamento().getNome();
        }

        int total = inscricaoEventoRepository.countByEventoId(ev.getId());
        boolean inscrito = membroId != null && inscricaoEventoRepository.existsByEventoIdAndMembroId(ev.getId(), membroId);

        return new EventoResponse(
                ev.getId(),
                ev.getTitulo(),
                ev.getDescricao(),
                ev.getDataHora(),
                ev.getLocal(),
                publico,
                ev.getDepartamento() != null ? ev.getDepartamento().getId() : null,
                ev.getFuncao() != null ? ev.getFuncao().getId() : null,
                total,
                inscrito
        );
    }
}