package com.challenge.visa.entity;

import com.challenge.visa.auth.User;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @Test
    void shouldCreateAndAccessCardFields() {
        Card card = new Card();
        card.setPan("encryptedPan");
        card.setHolderName("encryptedHolder");
        card.setExpiryMonth("encryptedMonth");
        card.setExpiryYear("encryptedYear");
        card.setCvv("encryptedCvv");
        card.setPanLast4("1234");
        card.setPanHash("hashvalue");
        card.setBrand("VISA");
        Instant now = Instant.now();
        card.setCreatedAt(now);

        assertNotNull(card.getId());
        assertEquals("encryptedPan", card.getPan());
        assertEquals("encryptedHolder", card.getHolderName());
        assertEquals("encryptedMonth", card.getExpiryMonth());
        assertEquals("encryptedYear", card.getExpiryYear());
        assertEquals("encryptedCvv", card.getCvv());
        assertEquals("1234", card.getPanLast4());
        assertEquals("hashvalue", card.getPanHash());
        assertEquals("VISA", card.getBrand());
        assertEquals(now, card.getCreatedAt());
        assertEquals(card, card);
        assertEquals(card.hashCode(), card.hashCode());
    }

    @Test
    void shouldTestCardEntityMethods() {
        Instant now = Instant.now();

        Card card1 = new Card();
        card1.setId("1");
        card1.setPan("encryptedPan");
        card1.setHolderName("encryptedHolder");
        card1.setExpiryMonth("encryptedMonth");
        card1.setExpiryYear("encryptedYear");
        card1.setCvv("encryptedCvv");
        card1.setPanLast4("1234");
        card1.setPanHash("hashvalue");
        card1.setBrand("VISA");
        card1.setCreatedAt(now);

        Card card2 = new Card();
        card2.setId("1");
        card2.setPan("encryptedPan");
        card2.setHolderName("encryptedHolder");
        card2.setExpiryMonth("encryptedMonth");
        card2.setExpiryYear("encryptedYear");
        card2.setCvv("encryptedCvv");
        card2.setPanLast4("1234");
        card2.setPanHash("hashvalue");
        card2.setBrand("VISA");
        card2.setCreatedAt(now);

        Card card3 = new Card();
        card3.setId("2");

        // Getters
        assertEquals("encryptedPan", card1.getPan());
        assertEquals("encryptedHolder", card1.getHolderName());
        assertEquals("encryptedMonth", card1.getExpiryMonth());
        assertEquals("encryptedYear", card1.getExpiryYear());
        assertEquals("encryptedCvv", card1.getCvv());
        assertEquals("1234", card1.getPanLast4());
        assertEquals("hashvalue", card1.getPanHash());
        assertEquals("VISA", card1.getBrand());
        assertEquals(now, card1.getCreatedAt());

        // equals & hashCode
        assertEquals(card1, card2); // objetos iguais
        assertNotEquals(card1, card3); // objetos diferentes
        assertNotEquals(card1, null); // comparando com null
        assertNotEquals(card1, "string"); // comparando com outro tipo
        assertEquals(card1.hashCode(), card2.hashCode()); // mesmo hash
        assertNotEquals(card1.hashCode(), card3.hashCode()); // hash diferente

        // toString
        assertTrue(card1.toString().contains("Card"));

        // canEqual
        assertTrue(card1.canEqual(card2));
        assertFalse(card1.canEqual("string"));
    }


}