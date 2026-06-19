package com.ghg.Portaria.domain.ocorrencia;

import com.ghg.Portaria.domain.ocorrencia.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private static final long   MAX_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final int    MAX_FOTOS = 10;
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final OcorrenciaRepository       ocorrenciaRepository;
    private final AnexoOcorrenciaRepository  anexoRepository;

    // ── Listagem ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<OcorrenciaResumoResponse> listar(String data) {
        List<Ocorrencia> lista;
        if (data != null && !data.isBlank()) {
            LocalDate dia    = parsarData(data);
            OffsetDateTime inicio = dia.atStartOfDay().atOffset(ZoneOffset.UTC);
            OffsetDateTime fim    = inicio.plusDays(1);
            lista = ocorrenciaRepository.findByDataRange(inicio, fim);
        } else {
            lista = ocorrenciaRepository.findAllByOrderByDataHoraDesc();
        }
        return lista.stream()
                .map(o -> OcorrenciaResumoResponse.from(o,
                        anexoRepository.countByOcorrenciaProtocolo(o.getProtocolo())))
                .toList();
    }

    // ── Buscar por protocolo ──────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public OcorrenciaResponse buscarPorProtocolo(String protocolo) {
        Ocorrencia o  = encontrar(protocolo);
        List<AnexoOcorrencia> anexos = anexoRepository
                .findByOcorrenciaProtocoloOrderByOrdemExibicaoAsc(protocolo);
        return OcorrenciaResponse.from(o, anexos);
    }

    // ── Registrar ─────────────────────────────────────────────────────────────

    @Transactional
    public OcorrenciaResponse registrar(OcorrenciaRequest req, List<MultipartFile> fotos) {
        int qtdFotos = (fotos != null) ? (int) fotos.stream().filter(f -> !f.isEmpty()).count() : 0;
        if (qtdFotos > MAX_FOTOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Máximo de " + MAX_FOTOS + " fotos por ocorrência.");
        }

        // Protocolo: frontend pode pré-gerar; backend usa ou cria novo
        String protocolo = (req.protocolo() != null && !req.protocolo().isBlank())
                ? req.protocolo().trim()
                : UUID.randomUUID().toString();

        // Garante unicidade em caso de colisão (extremamente raro com UUID)
        if (ocorrenciaRepository.existsById(protocolo)) {
            protocolo = UUID.randomUUID().toString();
        }

        Ocorrencia ocorrencia = Ocorrencia.builder()
                .protocolo(protocolo)
                .nomeFuncionario(req.nomeFuncionario().trim())
                .descricao(req.descricao().trim())
                .build();

        ocorrenciaRepository.save(ocorrencia);

        // Persistir anexos
        if (fotos != null) {
            int ordem = 0;
            for (MultipartFile foto : fotos) {
                if (foto.isEmpty()) continue;
                AnexoOcorrencia anexo = processarFoto(foto, ocorrencia, ordem++);
                anexoRepository.save(anexo);
            }
        }

        log.info("Ocorrência registrada: protocolo={}, funcionario={}, fotos={}",
                protocolo, req.nomeFuncionario(), qtdFotos);

        List<AnexoOcorrencia> anexosSalvos = anexoRepository
                .findByOcorrenciaProtocoloOrderByOrdemExibicaoAsc(protocolo);
        return OcorrenciaResponse.from(ocorrencia, anexosSalvos);
    }

    // ── Excluir ───────────────────────────────────────────────────────────────

    @Transactional
    public void excluir(String protocolo) {
        Ocorrencia o = encontrar(protocolo);
        ocorrenciaRepository.delete(o);
        log.info("Ocorrência excluída: protocolo={}", protocolo);
    }

    // ── Obter bytes de um anexo ───────────────────────────────────────────────

    @Transactional(readOnly = true)
    public AnexoOcorrencia getAnexo(String protocolo, Long id) {
        AnexoOcorrencia anexo = anexoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Anexo não encontrado"));
        // Confirma que o anexo pertence à ocorrência informada
        String proto = anexo.getOcorrencia().getProtocolo();
        if (!proto.equals(protocolo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Anexo não pertence a esta ocorrência");
        }
        return anexo;
    }

    // ── Helpers privados ──────────────────────────────────────────────────────

    private Ocorrencia encontrar(String protocolo) {
        return ocorrenciaRepository.findById(protocolo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ocorrência não encontrada"));
    }

    private AnexoOcorrencia processarFoto(MultipartFile foto, Ocorrencia ocorrencia, int ordem) {
        if (foto.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Arquivo '" + foto.getOriginalFilename() + "' excede 5 MB.");
        }
        try {
            byte[]  bytes = foto.getBytes();
            String  mime  = detectarMime(bytes, foto.getOriginalFilename());
            return AnexoOcorrencia.builder()
                    .ocorrencia(ocorrencia)
                    .imagemBlob(bytes)
                    .nomeArquivo(foto.getOriginalFilename())
                    .tipoMime(mime)
                    .tamanhoBytes(foto.getSize())
                    .ordemExibicao(ordem)
                    .build();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Erro ao ler o arquivo: " + foto.getOriginalFilename());
        }
    }

    /**
     * Valida o tipo da imagem pelos magic bytes (não pela extensão).
     * Aceita: JPEG (FF D8 FF), PNG (89 50 4E 47), GIF (47 49 46 38).
     */
    private String detectarMime(byte[] bytes, String nomeArquivo) {
        if (bytes.length < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Arquivo inválido ou corrompido: " + nomeArquivo);
        }
        // JPEG: FF D8 FF
        if ((bytes[0] & 0xFF) == 0xFF &&
            (bytes[1] & 0xFF) == 0xD8 &&
            (bytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        // PNG: 89 50 4E 47
        if ((bytes[0] & 0xFF) == 0x89 &&
             bytes[1]         == 0x50 &&
             bytes[2]         == 0x4E &&
             bytes[3]         == 0x47) {
            return "image/png";
        }
        // GIF: 47 49 46 38 (GIF8)
        if (bytes[0] == 0x47 &&
            bytes[1] == 0x49 &&
            bytes[2] == 0x46 &&
            bytes[3] == 0x38) {
            return "image/gif";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Formato não suportado: '" + nomeArquivo + "'. Use JPG, PNG ou GIF.");
    }

    private LocalDate parsarData(String data) {
        try {
            return LocalDate.parse(data.trim(), FMT_DATA);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Data inválida. Use o formato dd/MM/yyyy.");
        }
    }
}
