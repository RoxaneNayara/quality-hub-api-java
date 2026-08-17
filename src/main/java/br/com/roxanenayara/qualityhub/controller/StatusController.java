package br.com.roxanenayara.qualityhub.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.roxanenayara.qualityhub.dto.StatusResponse;

@RestController
@RequestMapping("/api/status")
public class StatusController {

    @GetMapping
    public StatusResponse verificarStatus() {
        return new StatusResponse(
                "quality-hub-api-java",
                "UP"
        );
    }
}