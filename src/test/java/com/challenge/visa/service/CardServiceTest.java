package com.challenge.visa.service;

import com.challenge.visa.component.CardValidator.CardValidator;
import com.challenge.visa.dto.CardInsertRequest;
import com.challenge.visa.dto.CardResponse;
import com.challenge.visa.entity.Card;
import com.challenge.visa.repository.CardRepository;
import com.challenge.visa.security.AesGcmCrypto;
import com.challenge.visa.security.PanHash;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CardServiceTest {

    private CardRepository repo;
    private PanHash panHash;
    private CardValidator validator;
    private AesGcmCrypto crypto;
    private CardService service;

    @BeforeEach
    void setUp() {
        repo = mock(CardRepository.class);
        panHash = mock(PanHash.class);
        validator = mock(CardValidator.class);
        crypto = mock(AesGcmCrypto.class);
        service = new CardService(repo, panHash, validator, crypto);
    }

    @Test
    void insertOne_success() {
        CardInsertRequest req = new CardInsertRequest("4123456789012345", "John Doe", 12, 2025, "123");
        when(crypto.encrypt(anyString())).thenReturn("encrypted");
        when(panHash.hash(anyString())).thenReturn("hashed");
        Card savedCard = new Card();
        savedCard.setId("1L");
        savedCard.setPanLast4("2345");
        savedCard.setBrand("VISA");
        savedCard.setCreatedAt(Instant.now());
        when(repo.save(any(Card.class))).thenReturn(savedCard);

        CardResponse resp = service.insertOne(req);

        assertNotNull(resp);
        assertEquals("2345", resp.last4());
        assertEquals("VISA", resp.brand());
        verify(validator).validatePan("4123456789012345");
        verify(repo, times(2)).save(any(Card.class));
    }

    @Test
    void insertOne_invalidPan_throws() {
        CardInsertRequest req = new CardInsertRequest("badpan", "John Doe", 12, 2025, "123");
        doThrow(new IllegalArgumentException("Invalid PAN")).when(validator).validatePan("badpan");

        assertThrows(IllegalArgumentException.class, () -> service.insertOne(req));
        verify(validator).validatePan("badpan");
        verifyNoMoreInteractions(repo);
    }

    @Test
    void getByPan_found() {
        String pan = "1234567890123456";
        String panHashValue = "hashed";
        Card card = new Card();
        card.setId("1L");
        card.setPanLast4("3456");
        card.setBrand("VISA");
        card.setCreatedAt(java.time.Instant.now());
        when(panHash.hash(pan)).thenReturn(panHashValue);
        when(repo.findByPanHash(panHashValue)).thenReturn(Optional.of(card));

        Optional<CardResponse> resp = service.getByPan(pan);

        assertTrue(resp.isPresent());
        assertEquals("3456", resp.get().last4());
        assertEquals("VISA", resp.get().brand());
        verify(validator).validatePan(pan);
    }

    @Test
    void getByPan_notFound() {
        String pan = "1234567890123456";
        when(panHash.hash(pan)).thenReturn("hashed");
        when(repo.findByPanHash("hashed")).thenReturn(Optional.empty());

        Optional<CardResponse> resp = service.getByPan(pan);

        assertFalse(resp.isPresent());
        verify(validator).validatePan(pan);
    }

    @Test
    void shouldInsertCardSuccessfully() {
        // given
        String pan = "4539578763621486"; // PAN válido VISA
        when(panHash.hash(pan)).thenReturn("hash123");
        when(crypto.encrypt(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        CardInsertRequest req = new CardInsertRequest(pan, "Maria Souza", 12, 2030, "123");

        ArgumentCaptor<Card> captor = ArgumentCaptor.forClass(Card.class);
        when(repo.save(any(Card.class))).thenAnswer(invocation -> {
            Card saved = invocation.getArgument(0);
            saved.setId("1L");
            return saved;
        });

        // when
        CardResponse resp = service.insertOne(req);

        // then
        assertNotNull(resp);
        assertEquals("VISA", resp.brand());
        assertEquals("1486", resp.last4());

        verify(repo, atLeastOnce()).save(captor.capture());
        Card saved = captor.getValue();
        assertEquals("Maria Souza", saved.getHolderName());
    }

    @Test
    void shouldThrowExceptionWhenPanInvalid() {
        String invalidPan = "1234567890123456"; // does not pass Luhn
        CardInsertRequest req = new CardInsertRequest(invalidPan, "Teste", 12, 2030, "123");

        doThrow(new IllegalArgumentException("Invalid PAN")).when(validator).validatePan(invalidPan);

        assertThrows(IllegalArgumentException.class, () -> service.insertOne(req));
        verify(repo, never()).save(any());
    }

    @Test
    void shouldDetectBrandsCorrectly() {
        assertEquals("VISA", CardValidator.detectBrand("4539578763621486"));
        assertEquals("MASTERCARD", CardValidator.detectBrand("5105105105105100"));
        assertEquals("AMEX", CardValidator.detectBrand("371449635398431"));
        assertEquals("UNKNOWN", CardValidator.detectBrand("6011000990139424"));
    }

    @Test
    void shouldGetCardByPan() {
        String pan = "4539578763621486";
        String hash = "hash123";
        when(panHash.hash(pan)).thenReturn(hash);

        Card card = new Card();
        card.setId("99L");
        card.setPanLast4("1486");
        card.setBrand("VISA");
        card.setCreatedAt(java.time.Instant.now());

        when(repo.findByPanHash(hash)).thenReturn(Optional.of(card));

        Optional<CardResponse> resp = service.getByPan(pan);

        assertTrue(resp.isPresent());
        assertEquals("VISA", resp.get().brand());
        assertEquals("1486", resp.get().last4());
    }

    // helper privado para chamar detectBrand()
    private String callDetect(String pan) {
        try {
            var method = CardService.class.getDeclaredMethod("detectBrand", String.class);
            method.setAccessible(true);
            return (String) method.invoke(service, pan);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void insertOne_shouldSaveCardAndReturnResponse() {
        CardInsertRequest req = new CardInsertRequest("4539578763621486", "Maria Souza", 12, 2030, "123");
        when(crypto.encrypt(anyString())).thenReturn("encrypted");
        when(panHash.hash(anyString())).thenReturn("hashed");
        Card savedCard = new Card();
        savedCard.setId("1L");
        savedCard.setPanLast4("1486");
        savedCard.setBrand("VISA");
        savedCard.setCreatedAt(Instant.now());
        when(repo.save(any(Card.class))).thenReturn(savedCard);

        CardResponse resp = service.insertOne(req);

        assertNotNull(resp);
        assertEquals("1486", resp.last4());
        assertEquals("VISA", resp.brand());
        verify(validator).validatePan("4539578763621486");
        verify(repo, times(2)).save(any(Card.class));
    }

    @Test
    void insertOne_shouldThrowIfPanInvalid() {
        CardInsertRequest req = new CardInsertRequest("badpan", "Maria Souza", 12, 2030, "123");
        doThrow(new IllegalArgumentException("Invalid PAN")).when(validator).validatePan("badpan");

        assertThrows(IllegalArgumentException.class, () -> service.insertOne(req));
        verify(validator).validatePan("badpan");
        verifyNoMoreInteractions(repo);
    }

    @Test
    void getByPan_shouldReturnCardResponseIfFound() {
        String pan = "4539578763621486";
        String hash = "hashed";
        Card card = new Card();
        card.setId("1L");
        card.setPanLast4("1486");
        card.setBrand("VISA");
        card.setCreatedAt(Instant.now());
        when(panHash.hash(pan)).thenReturn(hash);
        when(repo.findByPanHash(hash)).thenReturn(Optional.of(card));

        Optional<CardResponse> resp = service.getByPan(pan);

        assertTrue(resp.isPresent());
        assertEquals("1486", resp.get().last4());
        assertEquals("VISA", resp.get().brand());
        verify(validator).validatePan(pan);
    }

    @Test
    void getByPan_shouldReturnEmptyIfNotFound() {
        String pan = "4539578763621486";
        when(panHash.hash(pan)).thenReturn("hashed");
        when(repo.findByPanHash("hashed")).thenReturn(Optional.empty());

        Optional<CardResponse> resp = service.getByPan(pan);

        assertFalse(resp.isPresent());
        verify(validator).validatePan(pan);
    }


}