package com.ghg.Portaria.domain.encomenda;

import com.ghg.Portaria.domain.encomenda.dto.*;
import com.ghg.Portaria.domain.morador.Morador;
import com.ghg.Portaria.domain.morador.MoradorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class EncomendaService {

    private final EncomendaRepository encomendaRepository;
    private final MoradorRepository   moradorRepository;

    private static final DateTimeFormatter FMT_PROTOCOLO = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter FMT_EXIBICAO  = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    // ── Listagem ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<EncomendaResumoResponse> listar(String termo, boolean pendentes, Pageable pageable) {
        Page<Encomenda> pagina;
        if (termo != null && !termo.isBlank()) {
            pagina = encomendaRepository.buscar(termo.trim(), pageable);
        } else if (pendentes) {
            pagina = encomendaRepository.listarPendentes(pageable);
        } else {
            pagina = encomendaRepository.findAll(pageable);
        }
        return pagina.map(EncomendaResumoResponse::from);
    }

    @Transactional(readOnly = true)
    public EncomendaResponse buscarPorId(Long id) {
        return EncomendaResponse.from(encontrar(id));
    }

    // ── Registrar ─────────────────────────────────────────────────────────────

    @Transactional
    public EncomendaResponse registrar(EncomendaRequest req) {
        String protocolo = gerarProtocolo();
        Morador morador  = resolverMorador(req.moradorId(), req.bloco(), req.apartamento());
        String  telefone = resolverTelefone(req.telefone(), morador);

        Encomenda encomenda = Encomenda.builder()
                .protocolo(protocolo)
                .nomeDestinatario(req.nomeDestinatario())
                .bloco(req.bloco())
                .apartamento(req.apartamento())
                .telefone(telefone)
                .tipoEncomenda(req.tipoEncomenda() != null ? req.tipoEncomenda() : TipoEncomenda.PACOTE)
                .codigoRastreio(req.codigoRastreio())
                .empresaEntrega(req.empresaEntrega())
                .nomeEntregador(req.nomeEntregador())
                .rgEntregador(req.rgEntregador())
                .nomePorteiro(req.nomePorteiro())
                .observacoes(req.observacoes())
                .morador(morador)
                .build();

        encomenda = encomendaRepository.save(encomenda);
        log.info("Encomenda registrada: protocolo={}, destinatário={}", encomenda.getProtocolo(), encomenda.getNomeDestinatario());
        return EncomendaResponse.from(encomenda);
    }

    // ── Atualizar ─────────────────────────────────────────────────────────────

    @Transactional
    public EncomendaResponse atualizar(Long id, EncomendaRequest req) {
        Encomenda encomenda = encontrar(id);
        Morador   morador   = resolverMorador(req.moradorId(), req.bloco(), req.apartamento());
        String    telefone  = resolverTelefone(req.telefone(), morador);

        encomenda.setNomeDestinatario(req.nomeDestinatario());
        encomenda.setBloco(req.bloco());
        encomenda.setApartamento(req.apartamento());
        encomenda.setTelefone(telefone);
        if (req.tipoEncomenda() != null) encomenda.setTipoEncomenda(req.tipoEncomenda());
        encomenda.setCodigoRastreio(req.codigoRastreio());
        encomenda.setEmpresaEntrega(req.empresaEntrega());
        encomenda.setNomeEntregador(req.nomeEntregador());
        encomenda.setRgEntregador(req.rgEntregador());
        encomenda.setNomePorteiro(req.nomePorteiro());
        encomenda.setObservacoes(req.observacoes());
        encomenda.setMorador(morador);

        encomenda = encomendaRepository.save(encomenda);
        log.info("Encomenda atualizada: id={}, protocolo={}", encomenda.getId(), encomenda.getProtocolo());
        return EncomendaResponse.from(encomenda);
    }

    // ── Registrar retirada ────────────────────────────────────────────────────

    @Transactional
    public EncomendaResponse registrarRetirada(Long id, RegistrarRetiradaRequest req) {
        Encomenda encomenda = encontrar(id);
        if (encomenda.getQuemRetirou() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Encomenda já foi retirada por: " + encomenda.getQuemRetirou());
        }
        encomenda.setQuemRetirou(req.quemRetirou().trim());
        encomenda.setDataHoraRetirada(OffsetDateTime.now());
        encomenda = encomendaRepository.save(encomenda);
        log.info("Retirada registrada: protocolo={}, quem={}", encomenda.getProtocolo(), encomenda.getQuemRetirou());
        return EncomendaResponse.from(encomenda);
    }

    // ── Notificação WhatsApp ──────────────────────────────────────────────────

    @Transactional
    public String gerarLinkWhatsApp(Long id) {
        Encomenda encomenda = encontrar(id);
        String telefone = encomenda.getTelefone();
        if (telefone == null || telefone.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Telefone do destinatário não cadastrado. Informe o telefone para enviar notificação.");
        }

        // Normaliza: remove não-dígitos e adiciona DDI 55 se necessário
        String numero = telefone.replaceAll("[^0-9]", "");
        if (!numero.startsWith("55") || numero.length() < 12) {
            numero = "55" + numero;
        }

        String tipoStr = switch (encomenda.getTipoEncomenda()) {
            case CARTA        -> "Carta / Documento";
            case OBJETO_GRANDE -> "Objeto grande";
            default            -> "Pacote";
        };

        String dataFmt = encomenda.getDataHoraRecebimento() != null
                ? encomenda.getDataHoraRecebimento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "";

        String mensagem = String.format(
                "Olá %s! Sua encomenda chegou na portaria.\nProtocolo: %s\nTipo: %s\nRecebida em: %s\nRetirar na portaria com documento.",
                encomenda.getNomeDestinatario(), encomenda.getProtocolo(), tipoStr, dataFmt);

        String link = "https://wa.me/" + numero + "?text=" + URLEncoder.encode(mensagem, StandardCharsets.UTF_8);

        // Registra notificação nas observações
        String nota  = String.format("\n[%s] Notificação WhatsApp enviada.", OffsetDateTime.now().format(FMT_EXIBICAO));
        String obs   = encomenda.getObservacoes() != null ? encomenda.getObservacoes() : "";
        encomenda.setObservacoes(obs + nota);
        encomendaRepository.save(encomenda);

        log.info("WhatsApp gerado: protocolo={}, numero={}", encomenda.getProtocolo(), numero);
        return link;
    }

    // ── Excluir ───────────────────────────────────────────────────────────────

    @Transactional
    public void excluir(Long id) {
        Encomenda encomenda = encontrar(id);
        encomendaRepository.delete(encomenda);
        log.info("Encomenda excluída: id={}, protocolo={}", encomenda.getId(), encomenda.getProtocolo());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Encomenda encontrar(Long id) {
        return encomendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada"));
    }

    /**
     * Resolve o morador pelo ID fornecido. Se null, tenta vincular automaticamente
     * pelo bloco + apartamento (busca o morador ativo daquela unidade).
     */
    private Morador resolverMorador(Long moradorId, String bloco, String apartamento) {
        if (moradorId != null) {
            return moradorRepository.findById(moradorId).orElse(null);
        }
        return moradorRepository
                .findFirstByBlocoIgnoreCaseAndApartamentoIgnoreCaseAndAtivoTrue(bloco, apartamento)
                .orElse(null);
    }

    /**
     * Usa o telefone fornecido; se vazio, tenta o celular ou fone residencial do morador.
     */
    private String resolverTelefone(String telefoneFornecido, Morador morador) {
        if (telefoneFornecido != null && !telefoneFornecido.isBlank()) {
            return telefoneFornecido.trim();
        }
        if (morador != null) {
            if (morador.getCelular()         != null && !morador.getCelular().isBlank())         return morador.getCelular();
            if (morador.getFoneResidencial()  != null && !morador.getFoneResidencial().isBlank()) return morador.getFoneResidencial();
        }
        return null;
    }

    /**
     * Gera protocolo no formato ENC-YYYYMMDD-XXXX (sequencial por dia, zero-padded 4 dígitos).
     * A unicidade é verificada antes de persistir para evitar conflitos em concorrência.
     */
    private String gerarProtocolo() {
        String hoje    = LocalDate.now().format(FMT_PROTOCOLO);
        String prefixo = "ENC-" + hoje + "-";
        int seq = 1;
        var ultimo = encomendaRepository.findFirstByProtocoloStartsWithOrderByProtocoloDesc(prefixo);
        if (ultimo.isPresent()) {
            String[] partes = ultimo.get().getProtocolo().split("-");
            try {
                seq = Integer.parseInt(partes[partes.length - 1]) + 1;
            } catch (NumberFormatException ignored) {
                // mantém seq = 1 caso o formato seja inesperado
            }
        }
        String protocolo;
        do {
            protocolo = String.format("ENC-%s-%04d", hoje, seq++);
        } while (encomendaRepository.existsByProtocolo(protocolo));
        return protocolo;
    }
}
