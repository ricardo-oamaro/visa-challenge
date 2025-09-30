package com.challenge.visa.controller;

import com.challenge.visa.dto.CardInsertRequest;
import com.challenge.visa.dto.CardResponse;
import com.challenge.visa.service.CardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CardControllerTest {


    private CardService service;
    private CardController controller;

    @BeforeEach
    void setUp() {
        service = mock(CardService.class);
        controller = new CardController(service);
    }

    @Test
    void shouldInsertOneCard() {
        CardInsertRequest req = new CardInsertRequest("4539578763621486", "Maria Souza", 12, 2030, "123");
        CardResponse resp = new CardResponse("1", "VISA", "1486", "Maria Souza");
        when(service.insertOne(req)).thenReturn(resp);

        CardResponse result = controller.insertOne(req, null);

        assertEquals(resp, result);
        verify(service).insertOne(req);
    }

    @Test
    void shouldUploadCardsAndReturnSummary() throws Exception {
        String content = "4539578763621486;Maria Souza;12;2030;123\ninvalid;Test;1;2;3\n";
        MockMultipartFile file = new MockMultipartFile("file", "cards.csv", "text/csv", content.getBytes());
        when(service.insertOne(any(CardInsertRequest.class)))
                .thenReturn(new CardResponse("1", "VISA", "1486", "Maria Souza"))
                .thenThrow(new IllegalArgumentException("Formato inválido. Esperado 5 colunas."));

        Map<String, Object> result = controller.upload(file);

        assertEquals(2, result.get("total"));
        assertEquals(1, result.get("inserted"));
        assertEquals(1, result.get("failed"));
        List<?> errors = (List<?>) result.get("errors");
        assertEquals(1, errors.size());
    }

    @Test
    void shouldReturnCardWhenFound() {
        CardResponse resp = new CardResponse("1", "VISA", "1486", "Maria Souza");
        when(service.getByPan("4539578763621486")).thenReturn(Optional.of(resp));

        ResponseEntity<CardResponse> result = controller.getCardNumber("4539578763621486");

        assertEquals(200, result.getStatusCodeValue());
        assertEquals(resp, result.getBody());
    }

    @Test
    void shouldReturnNotFoundWhenCardMissing() {
        when(service.getByPan("notfound")).thenReturn(Optional.empty());

        ResponseEntity<CardResponse> result = controller.getCardNumber("notfound");

        assertEquals(404, result.getStatusCodeValue());
        assertNull(result.getBody());
    }
}