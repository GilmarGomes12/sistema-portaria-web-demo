package com.ghg.Portaria.domain.prestador;

import com.ghg.Portaria.domain.morador.Morador;
import com.ghg.Portaria.domain.morador.MoradorRepository;
import com.ghg.Portaria.domain.prestador.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrestadorService {

    private final PrestadorRepository prestadorRepository;
    private final PerfilPrestadorRepository perfilRepository;
    private final MoradorRepository moradorRepository;

    // ── Perfis ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<PerfilPrestadorResponse> listarPerfis(String termo, Pageable pageable) {
        Page<PerfilPrestador> page = (termo == null || termo.isBlank())
                ? perfilRepository.findAll(pageable)
                : perfilRepository.buscar(termo.trim(), pageable);
        return page.map(PerfilPrestadorResponse::from);
    }

    @Transactional
    public PerfilPrestadorResponse criarPerfil(PerfilPrestadorRequest req) {
        validarRgUnico(req.rg(), null);
        PerfilPrestador perfil = construirPerfil(req);
        perfil = perfilRepository.save(perfil);
        log.info("Perfil prestador criado: id={}, rg={}", perfil.getId(), perfil.getRg());
        return PerfilPrestadorResponse.from(perfil);
    }

    @Transactional
    public PerfilPrestadorResponse atualizarPerfil(Long id, PerfilPrestadorRequest req) {
        PerfilPrestador perfil = encontrarPerfil(id);
        // Valida unicidade do RG apenas se mudou
        if (!perfil.getRg().equalsIgnoreCase(req.rg())) {
            validarRgUnico(req.rg(), id);
        }
        perfil.setNomeEmpresa(req.nomeEmpresa());
        perfil.setNomePrestador(req.nomePrestador());
        perfil.setRg(req.rg());
        perfil.setTelefone(req.telefone());
        if (req.categoria()    != null) perfil.setCategoria(req.categoria());
        if (req.periodicidade() != null) perfil.setPeriodicidade(req.periodicidade());
        perfil.setServicoPadrao(req.servicoPadrao());
        perfil.setObservacoes(req.observacoes());
        perfil = perfilRepository.save(perfil);
        log.info("Perfil prestador atualizado: id={}", perfil.getId());
        return PerfilPrestadorResponse.from(perfil);
    }

    @Transactional
    public PerfilPrestadorResponse desativarPerfil(Long id) {
        PerfilPrestador perfil = encontrarPerfil(id);
        perfil.setAtivo(false);
        perfil = perfilRepository.save(perfil);
        log.info("Perfil prestador desativado: id={}", perfil.getId());
        return PerfilPrestadorResponse.from(perfil);
    }

    // ── Registros de Visita ──────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<PrestadorResumoResponse> listar(
            String termo,
            CategoriaPrestador categoria,
            OffsetDateTime inicio,
            OffsetDateTime fim,
            Pageable pageable) {
        return prestadorRepository
                .buscar(termo, categoria, inicio, fim, pageable)
                .map(PrestadorResumoResponse::from);
    }

    @Transactional(readOnly = true)
    public PrestadorResponse buscarPorId(Long id) {
        return PrestadorResponse.from(encontrarPrestador(id));
    }

    @Transactional
    public PrestadorResponse registrarEntrada(PrestadorRequest req) {
        validarCamposApartamento(req);

        // Resolve ou cria perfil automaticamente pelo RG
        PerfilPrestador perfil = resolverPerfil(req);

        // Resolve morador por bloco+apartamento quando local = APARTAMENTO
        Morador morador = resolverMorador(req);

        Prestador prestador = Prestador.builder()
                .nomePrestador(req.nomePrestador())
                .rg(req.rg())
                .telefone(req.telefone())
                .nomeEmpresa(req.nomeEmpresa())
                .servico(req.servico())
                .localServico(req.localServico())
                .bloco(req.bloco())
                .apartamento(req.apartamento())
                .dataHoraEntrada(req.dataHoraEntrada() != null ? req.dataHoraEntrada() : OffsetDateTime.now())
                .dataHoraSaida(req.dataHoraSaida())
                .quemAutorizou(req.quemAutorizou())
                .observacoes(req.observacoes())
                .perfil(perfil)
                .morador(morador)
                .build();

        prestador = prestadorRepository.save(prestador);
        atualizarEstatisticasPerfil(perfil, prestador.getDataHoraEntrada());

        log.info("Entrada registrada: id={}, nomePrestador={}, rg={}", prestador.getId(), prestador.getNomePrestador(), prestador.getRg());
        return PrestadorResponse.from(prestador);
    }

    @Transactional
    public PrestadorResponse registrarSaida(Long id) {
        Prestador prestador = encontrarPrestador(id);
        if (prestador.getDataHoraSaida() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Saída já registrada para este prestador");
        }
        prestador.setDataHoraSaida(OffsetDateTime.now());
        prestador = prestadorRepository.save(prestador);
        log.info("Saída registrada: id={}", prestador.getId());
        return PrestadorResponse.from(prestador);
    }

    @Transactional
    public PrestadorResponse atualizar(Long id, PrestadorRequest req) {
        validarCamposApartamento(req);
        Prestador prestador = encontrarPrestador(id);

        PerfilPrestador perfil = resolverPerfil(req);
        Morador morador        = resolverMorador(req);

        prestador.setNomePrestador(req.nomePrestador());
        prestador.setRg(req.rg());
        prestador.setTelefone(req.telefone());
        prestador.setNomeEmpresa(req.nomeEmpresa());
        prestador.setServico(req.servico());
        prestador.setLocalServico(req.localServico());
        prestador.setBloco(req.bloco());
        prestador.setApartamento(req.apartamento());
        if (req.dataHoraEntrada() != null) prestador.setDataHoraEntrada(req.dataHoraEntrada());
        prestador.setDataHoraSaida(req.dataHoraSaida());
        prestador.setQuemAutorizou(req.quemAutorizou());
        prestador.setObservacoes(req.observacoes());
        prestador.setPerfil(perfil);
        prestador.setMorador(morador);

        prestador = prestadorRepository.save(prestador);
        log.info("Prestador atualizado: id={}", prestador.getId());
        return PrestadorResponse.from(prestador);
    }

    @Transactional
    public void excluir(Long id) {
        Prestador prestador = encontrarPrestador(id);
        prestadorRepository.delete(prestador);
        log.info("Prestador excluído: id={}", prestador.getId());
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Prestador encontrarPrestador(Long id) {
        return prestadorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro de prestador não encontrado"));
    }

    private PerfilPrestador encontrarPerfil(Long id) {
        return perfilRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil de prestador não encontrado"));
    }

    private void validarRgUnico(String rg, Long idExcluir) {
        perfilRepository.findByRgIgnoreCase(rg).ifPresent(existente -> {
            if (!existente.getId().equals(idExcluir)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um perfil cadastrado com o RG: " + rg);
            }
        });
    }

    private PerfilPrestador construirPerfil(PerfilPrestadorRequest req) {
        return PerfilPrestador.builder()
                .nomeEmpresa(req.nomeEmpresa())
                .nomePrestador(req.nomePrestador())
                .rg(req.rg())
                .telefone(req.telefone())
                .categoria(req.categoria() != null ? req.categoria() : CategoriaPrestador.OUTROS)
                .periodicidade(req.periodicidade() != null ? req.periodicidade() : Periodicidade.ESPORADICA)
                .servicoPadrao(req.servicoPadrao())
                .observacoes(req.observacoes())
                .build();
    }

    /**
     * Busca o perfil pelo RG ou cria um novo se ainda não existir.
     * Isso garante que todo registro seja vinculado a um perfil rastreável.
     */
    private PerfilPrestador resolverPerfil(PrestadorRequest req) {
        if (req.perfilId() != null) {
            return encontrarPerfil(req.perfilId());
        }
        return perfilRepository.findByRgIgnoreCase(req.rg()).orElseGet(() -> {
            PerfilPrestador novo = PerfilPrestador.builder()
                    .nomeEmpresa(req.nomeEmpresa() != null ? req.nomeEmpresa() : "")
                    .nomePrestador(req.nomePrestador())
                    .rg(req.rg())
                    .telefone(req.telefone())
                    .build();
            novo = perfilRepository.save(novo);
            log.info("Perfil auto-criado ao registrar entrada: rg={}", req.rg());
            return novo;
        });
    }

    private Morador resolverMorador(PrestadorRequest req) {
        if (req.moradorId() != null) {
            return moradorRepository.findById(req.moradorId()).orElse(null);
        }
        if (req.localServico() == LocalServico.APARTAMENTO
                && req.bloco() != null && req.apartamento() != null) {
            return moradorRepository
                    .findFirstByBlocoIgnoreCaseAndApartamentoIgnoreCaseAndAtivoTrue(req.bloco(), req.apartamento())
                    .orElse(null);
        }
        return null;
    }

    private void validarCamposApartamento(PrestadorRequest req) {
        if (req.localServico() == LocalServico.APARTAMENTO) {
            if (req.bloco() == null || req.bloco().isBlank()) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Bloco é obrigatório quando local de serviço é Apartamento");
            }
            if (req.apartamento() == null || req.apartamento().isBlank()) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Apartamento é obrigatório quando local de serviço é Apartamento");
            }
        }
    }

    private void atualizarEstatisticasPerfil(PerfilPrestador perfil, OffsetDateTime dataVisita) {
        if (perfil == null) return;
        perfil.setTotalVisitas(perfil.getTotalVisitas() + 1);
        perfil.setUltimaVisita(dataVisita);
        perfilRepository.save(perfil);
    }
}
