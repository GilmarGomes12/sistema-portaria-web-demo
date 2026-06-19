package com.ghg.Portaria.domain.morador;

import com.ghg.Portaria.domain.morador.dto.*;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MoradorService {

    private final MoradorRepository moradorRepository;

    // ── Listagem / busca ─────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<MoradorResumoResponse> listar(String termo, Pageable pageable) {
        Page<Morador> pagina = (termo == null || termo.isBlank())
                ? moradorRepository.listarAtivos(pageable)
                : moradorRepository.buscar(termo.trim(), pageable);

        return pagina.map(m -> new MoradorResumoResponse(
                m.getId(),
                m.getBloco(),
                m.getApartamento(),
                m.getNome(),
                m.getTipoOcupacao().name(),
                m.getDataCadastro()
        ));
    }

    @Transactional(readOnly = true)
    public Page<ExMoradorResumoResponse> listarExMoradores(String termo, Pageable pageable) {
        Page<Morador> pagina = (termo == null || termo.isBlank())
                ? moradorRepository.listarInativos(pageable)
                : moradorRepository.buscarInativos(termo.trim(), pageable);

        return pagina.map(m -> new ExMoradorResumoResponse(
                m.getId(),
                m.getBloco(),
                m.getApartamento(),
                m.getNome(),
                m.getTipoOcupacao().name(),
                m.getDataCadastro(),
                m.getDataSaida(),
                m.getMotivoSaida()
        ));
    }

    @Transactional
    public MoradorResponse reativar(Long id) {
        Morador morador = moradorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ex-morador não encontrado"));
        if (morador.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Morador já está ativo");
        }
        morador.setAtivo(true);
        morador.setDataSaida(null);
        morador.setMotivoSaida(null);
        moradorRepository.save(morador);
        log.info("Morador reativado: id={}", id);
        return MoradorResponse.from(morador);
    }

    // ── Buscar por ID ────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public MoradorResponse buscarPorId(Long id) {
        return MoradorResponse.from(encontrarAtivo(id));
    }

    /** Busca o morador ativo de uma unidade (bloco + apartamento). Retorna vazio se não encontrado. */
    @Transactional(readOnly = true)
    public Optional<MoradorResponse> buscarPorUnidade(String bloco, String apartamento) {
        return moradorRepository
                .findFirstByBlocoIgnoreCaseAndApartamentoIgnoreCaseAndAtivoTrue(bloco, apartamento)
                .map(MoradorResponse::from);
    }

    // ── Criar ────────────────────────────────────────────────────────────────

    @Transactional
    public MoradorResponse criar(MoradorRequest request) {
        Morador morador = fromRequest(new Morador(), request);
        morador = moradorRepository.save(morador);
        log.info("Morador criado: id={}, bloco={}, apto={}", morador.getId(), morador.getBloco(), morador.getApartamento());
        return MoradorResponse.from(morador);
    }

    // ── Atualizar ────────────────────────────────────────────────────────────

    @Transactional
    public MoradorResponse atualizar(Long id, MoradorRequest request) {
        Morador morador = encontrarAtivo(id);
        morador = moradorRepository.save(fromRequest(morador, request));
        log.info("Morador atualizado: id={}", morador.getId());
        return MoradorResponse.from(morador);
    }

    // ── Excluir (soft-delete com histórico) ────────────────────────────────────

    @Transactional
    public void excluir(Long id) {
        excluir(id, "Exclusão manual pelo sistema");
    }

    @Transactional
    public void excluir(Long id, String motivoSaida) {
        Morador morador = encontrarAtivo(id);
        morador.setAtivo(false);
        morador.setDataSaida(OffsetDateTime.now());
        morador.setMotivoSaida(motivoSaida);
        moradorRepository.save(morador);
        log.info("Morador desativado: id={}, motivo={}", id, motivoSaida);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Morador encontrarAtivo(Long id) {
        Morador m = moradorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Morador não encontrado"));
        if (!m.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Morador não encontrado");
        }
        return m;
    }

    /** Mapeia um MoradorRequest para a entidade, sincronizando listas de ocupantes e veículos. */
    private Morador fromRequest(Morador morador, MoradorRequest req) {
        morador.setBloco(req.bloco());
        morador.setApartamento(req.apartamento());
        morador.setTipoOcupacao(req.tipoOcupacao());
        morador.setImobiliaria(req.imobiliaria());
        morador.setNome(req.nome());
        morador.setDataNasc(req.dataNasc());
        morador.setFoneResidencial(req.foneResidencial());
        morador.setFoneComercial(req.foneComercial());
        morador.setCelular(req.celular());
        morador.setEmail(req.email());
        morador.setProfissao(req.profissao());
        morador.setNomeConjuge(req.nomeConjuge());
        morador.setDataNascConjuge(req.dataNascConjuge());
        morador.setCelularConjuge(req.celularConjuge());
        morador.setFoneComercialConjuge(req.foneComercialConjuge());
        morador.setEmailConjuge(req.emailConjuge());
        morador.setContatoEmergencia(req.contatoEmergencia());
        morador.setCelularEmergencia(req.celularEmergencia());
        morador.setPossuiAnimais(req.possuiAnimais());
        morador.setQuantidadeAnimais(req.quantidadeAnimais());
        morador.setQuaisAnimais(req.quaisAnimais());
        morador.setObservacoes(req.observacoes());

        // Sincroniza ocupantes
        if (morador.getOcupantes() == null) morador.setOcupantes(new ArrayList<>());
        morador.getOcupantes().clear();
        if (req.ocupantes() != null) {
            req.ocupantes().forEach(dto -> {
                OcupanteUnidade o = OcupanteUnidade.builder()
                        .morador(morador)
                        .nome(dto.nome())
                        .parentesco(dto.parentesco())
                        .dataNasc(dto.dataNasc())
                        .celular(dto.celular())
                        .build();
                morador.getOcupantes().add(o);
            });
        }

        // Sincroniza veículos
        if (morador.getVeiculos() == null) morador.setVeiculos(new ArrayList<>());
        morador.getVeiculos().clear();
        if (req.veiculos() != null) {
            req.veiculos().forEach(dto -> {
                Veiculo v = Veiculo.builder()
                        .morador(morador)
                        .marca(dto.marca())
                        .modelo(dto.modelo())
                        .cor(dto.cor())
                        .placa(dto.placa())
                        .build();
                morador.getVeiculos().add(v);
            });
        }

        return morador;
    }
}
