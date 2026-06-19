package com.ghg.Portaria.domain.visitante;

import com.ghg.Portaria.domain.morador.Morador;
import com.ghg.Portaria.domain.morador.MoradorRepository;
import com.ghg.Portaria.domain.visitante.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitanteService {

    private final VisitaRepository visitaRepository;
    private final PerfilVisitanteRepository perfilRepository;
    private final MoradorRepository moradorRepository;

    // ── Perfis ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<PerfilVisitanteResponse> listarPerfis(String termo, Pageable pageable) {
        Page<PerfilVisitante> pagina = (termo == null || termo.isBlank())
                ? perfilRepository.findAll(pageable)
                : perfilRepository.buscar(termo.trim(), pageable);
        return pagina.map(PerfilVisitanteResponse::from);
    }

    @Transactional
    public PerfilVisitanteResponse criarPerfil(PerfilVisitanteRequest req) {
        PerfilVisitante perfil = PerfilVisitante.builder()
                .nome(req.nome())
                .rg(req.rg())
                .telefone(req.telefone())
                .build();
        perfil = perfilRepository.save(perfil);
        log.info("Perfil visitante criado: id={}, nome={}", perfil.getId(), perfil.getNome());
        return PerfilVisitanteResponse.from(perfil);
    }

    @Transactional
    public PerfilVisitanteResponse atualizarPerfil(Long id, PerfilVisitanteRequest req) {
        PerfilVisitante perfil = encontrarPerfil(id);
        perfil.setNome(req.nome());
        perfil.setRg(req.rg());
        perfil.setTelefone(req.telefone());
        perfil = perfilRepository.save(perfil);
        log.info("Perfil visitante atualizado: id={}", perfil.getId());
        return PerfilVisitanteResponse.from(perfil);
    }

    // ── Visitas ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<VisitaResumoResponse> listarVisitas(String termo, Pageable pageable) {
        Page<Visita> pagina = (termo == null || termo.isBlank())
                ? visitaRepository.listarTodas(pageable)
                : visitaRepository.buscar(termo.trim(), pageable);
        return pagina.map(VisitaResumoResponse::from);
    }

    @Transactional(readOnly = true)
    public VisitaResponse buscarVisitaPorId(Long id) {
        return VisitaResponse.from(encontrarVisita(id));
    }

    @Transactional(readOnly = true)
    public VisitaResponse buscarVisitaPorCodigo(String codigo) {
        Visita v = visitaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Visita não encontrada"));
        return VisitaResponse.from(v);
    }

    @Transactional
    public VisitaResponse registrarEntrada(VisitaRequest req) {
        String codigo = resolverCodigo(req.codigo());

        PerfilVisitante perfil = req.perfilId() != null ? encontrarPerfil(req.perfilId()) : null;
        Morador morador = req.moradorId() != null ? encontrarMorador(req.moradorId()) : null;

        Visita visita = Visita.builder()
                .codigo(codigo)
                .nomeVisitante(req.nomeVisitante())
                .bloco(req.bloco())
                .apartamento(req.apartamento())
                .dataVisita(req.dataVisita() != null ? req.dataVisita() : LocalDate.now())
                .horaEntrada(req.horaEntrada() != null ? req.horaEntrada() : LocalTime.now().withNano(0))
                .horaSaida(req.horaSaida())
                .quemAutorizou(req.quemAutorizou())
                .observacoes(req.observacoes())
                .perfil(perfil)
                .morador(morador)
                .build();

        visita = visitaRepository.save(visita);
        log.info("Visita registrada: id={}, codigo={}, visitante={}", visita.getId(), visita.getCodigo(), visita.getNomeVisitante());
        return VisitaResponse.from(visita);
    }

    @Transactional
    public VisitaResponse registrarSaida(Long id) {
        Visita visita = encontrarVisita(id);
        if (visita.getHoraSaida() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Saída já registrada para esta visita");
        }
        visita.setHoraSaida(LocalTime.now().withNano(0));
        visita = visitaRepository.save(visita);
        log.info("Saída registrada: id={}, codigo={}", visita.getId(), visita.getCodigo());
        return VisitaResponse.from(visita);
    }

    @Transactional
    public VisitaResponse atualizar(Long id, VisitaRequest req) {
        Visita visita = encontrarVisita(id);

        PerfilVisitante perfil = req.perfilId() != null ? encontrarPerfil(req.perfilId()) : null;
        Morador morador = req.moradorId() != null ? encontrarMorador(req.moradorId()) : null;

        visita.setNomeVisitante(req.nomeVisitante());
        visita.setBloco(req.bloco());
        visita.setApartamento(req.apartamento());
        if (req.dataVisita() != null) visita.setDataVisita(req.dataVisita());
        if (req.horaEntrada() != null) visita.setHoraEntrada(req.horaEntrada());
        visita.setHoraSaida(req.horaSaida());
        visita.setQuemAutorizou(req.quemAutorizou());
        visita.setObservacoes(req.observacoes());
        visita.setPerfil(perfil);
        visita.setMorador(morador);

        visita = visitaRepository.save(visita);
        log.info("Visita atualizada: id={}", visita.getId());
        return VisitaResponse.from(visita);
    }

    @Transactional
    public void excluir(Long id) {
        Visita visita = encontrarVisita(id);
        visitaRepository.delete(visita);
        log.info("Visita excluída: id={}, codigo={}", visita.getId(), visita.getCodigo());
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Visita encontrarVisita(Long id) {
        return visitaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Visita não encontrada"));
    }

    private PerfilVisitante encontrarPerfil(Long id) {
        return perfilRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil de visitante não encontrado"));
    }

    private Morador encontrarMorador(Long id) {
        return moradorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Morador não encontrado"));
    }

    /**
     * Retorna o código fornecido (se válido e único) ou gera um novo UUID curto.
     * A unicidade é verificada antes de persistir.
     */
    private String resolverCodigo(String codigoSolicitado) {
        if (codigoSolicitado != null && !codigoSolicitado.isBlank()) {
            String trimmed = codigoSolicitado.trim();
            if (visitaRepository.existsByCodigo(trimmed)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Código de visita já utilizado: " + trimmed);
            }
            return trimmed;
        }
        // Gera UUID sem hífens, maiúsculo, truncado em 8 chars (suficientemente único para uso operacional)
        String candidato;
        do {
            candidato = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (visitaRepository.existsByCodigo(candidato));
        return candidato;
    }
}
