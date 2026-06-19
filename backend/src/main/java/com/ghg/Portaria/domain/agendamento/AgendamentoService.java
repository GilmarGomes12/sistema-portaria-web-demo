package com.ghg.Portaria.domain.agendamento;

import com.ghg.Portaria.domain.agendamento.dto.*;
import com.ghg.Portaria.domain.morador.Morador;
import com.ghg.Portaria.domain.morador.MoradorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository           agendamentoRepository;
    private final DocumentoAgendamentoRepository  documentoRepository;
    private final MoradorRepository               moradorRepository;

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ── Listagem ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<AgendamentoResumoResponse> listar(String termo, LocalDate data, Pageable pageable) {
        if (data != null) {
            return agendamentoRepository.findByDataReserva(data, pageable)
                    .map(this::toResumo);
        }
        if (termo != null && !termo.isBlank()) {
            return agendamentoRepository.buscar(termo.trim(), pageable)
                    .map(this::toResumo);
        }
        return agendamentoRepository.findAll(pageable).map(this::toResumo);
    }

    @Transactional(readOnly = true)
    public AgendamentoResponse buscarPorId(Long id) {
        return toResponse(encontrar(id));
    }

    // ── Registrar ─────────────────────────────────────────────────────────────

    @Transactional
    public AgendamentoResponse registrar(AgendamentoRequest req) {
        verificarConflito(req.localReserva(), req.dataReserva(), req.periodo(), null);

        Morador morador  = resolverMorador(req.moradorId(), req.bloco(), req.apartamento());
        String  telefone = resolverTelefone(req.telefoneContato(), morador);

        Agendamento agendamento = Agendamento.builder()
                .codigo(gerarCodigo())
                .nomeMorador(req.nomeMorador())
                .bloco(req.bloco().trim().toUpperCase())
                .apartamento(req.apartamento().trim().toUpperCase())
                .dataReserva(req.dataReserva())
                .localReserva(req.localReserva())
                .periodo(req.periodo())
                .telefoneContato(telefone)
                .emailContato(req.emailContato())
                .observacoes(req.observacoes())
                .morador(morador)
                .build();

        agendamento = agendamentoRepository.save(agendamento);
        log.info("Agendamento registrado: codigo={}, local={}, data={}", agendamento.getCodigo(),
                agendamento.getLocalReserva(), agendamento.getDataReserva());
        return toResponse(agendamento);
    }

    // ── Atualizar ─────────────────────────────────────────────────────────────

    @Transactional
    public AgendamentoResponse atualizar(Long id, AgendamentoRequest req) {
        Agendamento agendamento = encontrar(id);
        verificarConflito(req.localReserva(), req.dataReserva(), req.periodo(), id);

        Morador morador  = resolverMorador(req.moradorId(), req.bloco(), req.apartamento());
        String  telefone = resolverTelefone(req.telefoneContato(), morador);

        agendamento.setNomeMorador(req.nomeMorador());
        agendamento.setBloco(req.bloco().trim().toUpperCase());
        agendamento.setApartamento(req.apartamento().trim().toUpperCase());
        agendamento.setDataReserva(req.dataReserva());
        agendamento.setLocalReserva(req.localReserva());
        agendamento.setPeriodo(req.periodo());
        agendamento.setTelefoneContato(telefone);
        agendamento.setEmailContato(req.emailContato());
        agendamento.setObservacoes(req.observacoes());
        agendamento.setMorador(morador);

        agendamento = agendamentoRepository.save(agendamento);
        log.info("Agendamento atualizado: id={}, codigo={}", agendamento.getId(), agendamento.getCodigo());
        return toResponse(agendamento);
    }

    // ── Cancelar / Excluir ────────────────────────────────────────────────────

    @Transactional
    public void excluir(Long id) {
        Agendamento agendamento = encontrar(id);
        agendamentoRepository.delete(agendamento);
        log.info("Agendamento excluído: id={}, codigo={}", agendamento.getId(), agendamento.getCodigo());
    }

    // ── WhatsApp: Enviar Termo ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public String gerarLinkTermo(Long id) {
        Agendamento ag = encontrar(id);
        String numero  = resolverNumeroWhatsApp(ag);

        String dataFmt = ag.getDataReserva() != null ? ag.getDataReserva().format(FMT_DATA) : "";
        String mensagem = String.format(
                "Olá %s! Segue o TERMO DE RESPONSABILIDADE para o agendamento do(a) %s "
                + "no dia %s (%s).\n\n"
                + "Código: %s\nBloco: %s | Apto: %s\n\n"
                + "Ao utilizar o espaço, você concorda com as normas do condomínio. "
                + "Em caso de dúvidas, entre em contato com a administração.",
                ag.getNomeMorador(), ag.getLocalReserva(), dataFmt, ag.getPeriodo().name(),
                ag.getCodigo(), ag.getBloco(), ag.getApartamento());

        log.info("Link Termo WhatsApp gerado: codigo={}", ag.getCodigo());
        return buildWhatsAppLink(numero, mensagem);
    }

    // ── WhatsApp: Solicitar Lista de Convidados ────────────────────────────────

    @Transactional(readOnly = true)
    public String gerarLinkSolicitarLista(Long id) {
        Agendamento ag = encontrar(id);
        String numero  = resolverNumeroWhatsApp(ag);

        String dataFmt = ag.getDataReserva() != null ? ag.getDataReserva().format(FMT_DATA) : "";
        String mensagem = String.format(
                "Olá %s! Para o agendamento do(a) %s no dia %s (%s) — Cód: %s — "
                + "solicitamos que envie a lista com o nome e RG de todos os convidados "
                + "com antecedência mínima de 24 horas.",
                ag.getNomeMorador(), ag.getLocalReserva(), dataFmt, ag.getPeriodo().name(),
                ag.getCodigo());

        log.info("Link Solicitar Lista WhatsApp gerado: codigo={}", ag.getCodigo());
        return buildWhatsAppLink(numero, mensagem);
    }

    // ── WhatsApp: Enviar Regulamento ──────────────────────────────────────────

    @Transactional(readOnly = true)
    public String gerarLinkRegulamento(Long id) {
        Agendamento ag = encontrar(id);
        String numero  = resolverNumeroWhatsApp(ag);

        String dataFmt = ag.getDataReserva() != null ? ag.getDataReserva().format(FMT_DATA) : "";
        String mensagem = String.format(
                "Olá %s! Segue o REGULAMENTO de uso do(a) %s para o agendamento do dia %s (%s) — Cód: %s.\n\n"
                + "Por favor, leia atentamente antes do evento. "
                + "Qualquer irregularidade poderá implicar em advertência conforme regimento interno.",
                ag.getNomeMorador(), ag.getLocalReserva(), dataFmt, ag.getPeriodo().name(),
                ag.getCodigo());

        log.info("Link Regulamento WhatsApp gerado: codigo={}", ag.getCodigo());
        return buildWhatsAppLink(numero, mensagem);
    }

    // ── Documentos (Termo / Regulamento PDF) ──────────────────────────────────

    @Transactional
    public DocumentoAgendamentoResponse salvarDocumento(TipoDocumentoAgendamento tipo,
                                                        MultipartFile arquivo,
                                                        String usuarioUpload) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo PDF não informado.");
        }
        String contentType = arquivo.getContentType();
        if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Apenas arquivos PDF são aceitos.");
        }

        int novaVersao = documentoRepository.findMaxVersaoByTipo(tipo) + 1;
        documentoRepository.desativarPorTipo(tipo);

        byte[] conteudo;
        try {
            conteudo = arquivo.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao ler arquivo.");
        }

        DocumentoAgendamento doc = DocumentoAgendamento.builder()
                .tipo(tipo)
                .nomeArquivo(arquivo.getOriginalFilename())
                .conteudoPdf(conteudo)
                .tamanhoBytes(arquivo.getSize())
                .dataUpload(OffsetDateTime.now())
                .usuarioUpload(usuarioUpload)
                .versao(novaVersao)
                .ativo(true)
                .build();

        doc = documentoRepository.save(doc);
        log.info("Documento salvo: tipo={}, versao={}, arquivo={}", tipo, novaVersao, doc.getNomeArquivo());
        return toDocResponse(doc);
    }

    @Transactional(readOnly = true)
    public DocumentoAgendamentoResponse buscarDocumentoAtivo(TipoDocumentoAgendamento tipo) {
        DocumentoAgendamento doc = documentoRepository
                .findFirstByTipoAndAtivoTrueOrderByVersaoDesc(tipo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Nenhum documento ativo encontrado para o tipo: " + tipo));
        return toDocResponse(doc);
    }

    @Transactional(readOnly = true)
    public DocumentoAgendamento buscarConteudoDocumento(TipoDocumentoAgendamento tipo) {
        return documentoRepository
                .findFirstByTipoAndAtivoTrueOrderByVersaoDesc(tipo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Nenhum documento ativo encontrado para o tipo: " + tipo));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Agendamento encontrar(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));
    }

    private String gerarCodigo() {
        String codigo;
        do {
            codigo = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (agendamentoRepository.existsByCodigo(codigo));
        return codigo;
    }

    private void verificarConflito(String localReserva, LocalDate dataReserva,
                                   PeriodoReserva periodo, Long excludeId) {
        boolean conflito;
        if (excludeId != null) {
            conflito = agendamentoRepository.existsConflito(localReserva, dataReserva, periodo, excludeId);
        } else {
            conflito = agendamentoRepository
                    .existsByLocalReservaIgnoreCaseAndDataReservaAndPeriodoAndStatusNot(
                            localReserva, dataReserva, periodo, StatusAgendamento.CANCELADO);
        }
        if (conflito) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe um agendamento ativo para " + localReserva
                    + " em " + dataReserva.format(FMT_DATA) + " (" + periodo.name() + ").");
        }
    }

    private Morador resolverMorador(Long moradorId, String bloco, String apartamento) {
        if (moradorId != null) {
            return moradorRepository.findById(moradorId).orElse(null);
        }
        return moradorRepository
                .findFirstByBlocoIgnoreCaseAndApartamentoIgnoreCaseAndAtivoTrue(bloco, apartamento)
                .orElse(null);
    }

    private String resolverTelefone(String telefoneFornecido, Morador morador) {
        if (telefoneFornecido != null && !telefoneFornecido.isBlank()) {
            return telefoneFornecido.trim();
        }
        if (morador != null) {
            if (morador.getCelular()        != null && !morador.getCelular().isBlank())        return morador.getCelular();
            if (morador.getFoneResidencial() != null && !morador.getFoneResidencial().isBlank()) return morador.getFoneResidencial();
        }
        return null;
    }

    private String resolverNumeroWhatsApp(Agendamento ag) {
        String telefone = ag.getTelefoneContato();
        if (telefone == null || telefone.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Telefone de contato não cadastrado para este agendamento.");
        }
        String numero = telefone.replaceAll("[^0-9]", "");
        if (!numero.startsWith("55") || numero.length() < 12) {
            numero = "55" + numero;
        }
        return numero;
    }

    private String buildWhatsAppLink(String numero, String mensagem) {
        return "https://wa.me/" + numero + "?text=" + URLEncoder.encode(mensagem, StandardCharsets.UTF_8);
    }

    private AgendamentoResumoResponse toResumo(Agendamento a) {
        return new AgendamentoResumoResponse(
                a.getId(), a.getCodigo(), a.getNomeMorador(), a.getBloco(), a.getApartamento(),
                a.getDataReserva(), a.getLocalReserva(), a.getPeriodo(),
                a.getTelefoneContato(), a.getStatus(), a.getCriadoEm());
    }

    private AgendamentoResponse toResponse(Agendamento a) {
        return new AgendamentoResponse(
                a.getId(), a.getCodigo(), a.getNomeMorador(), a.getBloco(), a.getApartamento(),
                a.getDataReserva(), a.getLocalReserva(), a.getPeriodo(),
                a.getTelefoneContato(), a.getEmailContato(), a.getObservacoes(),
                a.getStatus(), a.getMorador() != null ? a.getMorador().getId() : null,
                a.getCriadoEm(), a.getAtualizadoEm());
    }

    private DocumentoAgendamentoResponse toDocResponse(DocumentoAgendamento d) {
        return new DocumentoAgendamentoResponse(
                d.getId(), d.getTipo(), d.getNomeArquivo(),
                d.getTamanhoBytes(), d.getVersao(), d.getAtivo(),
                d.getDataUpload(), d.getUsuarioUpload());
    }
}
