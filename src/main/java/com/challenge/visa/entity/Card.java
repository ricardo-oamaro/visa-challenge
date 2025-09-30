package com.challenge.visa.entity;

import com.challenge.visa.security.EncryptedStringConverter;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name="cards", indexes = {
        @Index(name="ix_cards_pan_hash", columnList = "pan_hash", unique = true)
})
public class Card {
    @Id
    private String id = UUID.randomUUID().toString();

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name="pan_enc", nullable=false, length=2048)
    private String pan;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name="holder_name_enc", nullable=false, length=2048)
    private String holderName;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name="expiry_month_enc", nullable=false, length=512)
    private String expiryMonth;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name="expiry_year_enc", nullable=false, length=512)
    private String expiryYear;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name="cvv_enc", nullable=false, length=512)
    private String cvv;

    @Column(name="pan_last4", nullable=false, length=4)
    private String panLast4;

    @Column(name="pan_hash", nullable=false, length=64, unique=true)
    private String panHash;

    @Column(name="brand", length=20)
    private String brand;

    @Column(name="created_at", nullable=false)
    private Instant createdAt = Instant.now();

}
