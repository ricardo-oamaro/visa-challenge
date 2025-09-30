package com.challenge.visa.controller;

import com.challenge.visa.dto.CardInsertRequest;
import com.challenge.visa.dto.CardResponse;
import com.challenge.visa.service.CardService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cards")
@Slf4j
public class CardController {

    private final CardService service;
    public CardController(CardService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse insertOne(@RequestBody @Valid CardInsertRequest req,
                                  @RequestHeader(value = "Idempotency-Key", required = false) String idem) {
        return service.insertOne(req);
    }

    @PostMapping(value="/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> upload(@RequestParam("file") MultipartFile file) throws IOException {
        int total=0, ok=0; List<Map<String,Object>> errors=new ArrayList<>();
        try (var br = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line; while ((line = br.readLine()) != null) {
                total++;
                if (line.isBlank()) continue;
                try {
                    var parts = line.split(";");
                    if (parts.length != 5) throw new IllegalArgumentException("Formato inválido. Esperado 5 colunas.");
                    var req = new CardInsertRequest(parts[0].trim(), parts[1].trim(),
                            Integer.valueOf(parts[2].trim()), Integer.valueOf(parts[3].trim()),
                            parts[4].trim());
                    service.insertOne(req);
                    ok++;
                } catch (Exception e) {
                    errors.add(Map.of("line", total, "error", e.getMessage()));
                }
            }
        }
        return Map.of("total", total, "inserted", ok, "failed", total-ok, "errors", errors);
    }

    @GetMapping("/getCardNumber/{pan}")
    public ResponseEntity<CardResponse> getCardNumber(@PathVariable String pan) {
        log.info("Consulta por PAN recebido");
        return service.getByPan(pan)
                .map(resp -> {
                    log.info("Cartão encontrado. id={}", resp.id());
                    return ResponseEntity.ok(resp);
                })
                .orElseGet(() -> {
                    log.warn("Cartão não encontrado para panHash={}", pan);
                    return ResponseEntity.notFound().build();
                });
    }
}