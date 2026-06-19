package com.ghg.Portaria.domain.lpr;

import com.ghg.Portaria.domain.lpr.dto.AlertaLpr;
import com.ghg.Portaria.domain.morador.Veiculo;
import com.ghg.Portaria.domain.morador.VeiculoRepository;
import com.ghg.Portaria.infra.ocr.OcrClient;
import com.ghg.Portaria.infra.ocr.dto.OcrResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LprService {

    private final OcrClient ocrClient;
    private final VeiculoRepository veiculoRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public AlertaLpr processarDeteccao(Resource imagem) {
        log.info("Iniciando processamento de detecção de placa...");
        
        OcrResponse ocrResponse = ocrClient.extrairPlaca(imagem);
        String placa = ocrResponse.placa();

        AlertaLpr alerta;

        if ("NAO_DETECTADA".equals(placa)) {
            alerta = new AlertaLpr(placa, false, "Desconhecido", "N/A", "Nenhuma placa detectada na imagem.");
        } else {
            Optional<Veiculo> veiculoOpt = veiculoRepository.findByPlacaAndMoradorAtivo(placa);

            if (veiculoOpt.isPresent()) {
                Veiculo v = veiculoOpt.get();
                alerta = new AlertaLpr(
                    placa,
                    true,
                    v.getMorador().getNome(),
                    v.getMorador().getBloco() + " - " + v.getMorador().getApartamento(),
                    "Veículo de morador identificado."
                );
            } else {
                alerta = new AlertaLpr(placa, false, "Desconhecido", "N/A", "Placa não encontrada no cadastro.");
            }
        }

        // Dispara o alerta via WebSocket para o tópico
        log.info("Enviando alerta LPR via WebSocket: {}", alerta);
        messagingTemplate.convertAndSend("/topic/lpr-alert", alerta);

        return alerta;
    }
}
