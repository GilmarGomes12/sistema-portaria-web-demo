package com.ghg.Portaria.infra.ocr;

import com.ghg.Portaria.infra.ocr.dto.OcrResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class OcrClient {

    private final RestClient restClient;

    public OcrClient(@Value("${ocr.service.url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public OcrResponse extrairPlaca(Resource imageResource) {
        try {
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("file", imageResource)
                   .contentType(MediaType.IMAGE_JPEG);

            MultiValueMap<String, HttpEntity<?>> multipartBody = builder.build();

            return restClient.post()
                    .uri("/v1/ocr/placa")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(multipartBody)
                    .retrieve()
                    .onStatus(status -> status.isError(), (request, response) -> {
                        throw new RuntimeException("Serviço OCR retornou erro: " + response.getStatusCode());
                    })
                    .body(OcrResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao processar imagem no OCR Client: " + e.getMessage(), e);
        }
    }
}
