package com.ghg.Portaria.domain.lpr;

import com.ghg.Portaria.domain.lpr.dto.AlertaLpr;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/lpr")
@RequiredArgsConstructor
public class LprController {

    private final LprService lprService;

    @PostMapping(value = "/testar-deteccao", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AlertaLpr testarDeteccao(@RequestParam("file") MultipartFile file) throws IOException {
        ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };
        return lprService.processarDeteccao(resource);
    }
}
