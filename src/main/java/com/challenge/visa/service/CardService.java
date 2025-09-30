package com.challenge.visa.service;

import com.challenge.visa.component.CardValidator.CardValidator;
import com.challenge.visa.dto.CardInsertRequest;
import com.challenge.visa.dto.CardResponse;
import com.challenge.visa.entity.Card;
import com.challenge.visa.repository.CardRepository;
import com.challenge.visa.security.AesGcmCrypto;
import com.challenge.visa.security.PanHash;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.challenge.visa.component.CardValidator.CardValidator.detectBrand;

@Service
@RequiredArgsConstructor
public class CardService {
    private final CardRepository repo;
    private final PanHash panHash;
    private final CardValidator validator;
    private final AesGcmCrypto crypto;

    public CardResponse insertOne(CardInsertRequest req) {
        validator.validatePan(req.pan());

        var c = new Card();
        c.setPan(req.pan());
        c.setPanLast4(StringUtils.right(req.pan(), 4));
        c.setBrand(detectBrand(req.pan()));
        c.setHolderName(crypto.encrypt(req.holderName()));
        c.setPanHash(panHash.hash(req.pan()));
        c.setPan(crypto.encrypt(req.pan()));
        c.setExpiryMonth(crypto.encrypt(String.valueOf(req.expiryMonth())));
        c.setExpiryYear(crypto.encrypt(String.valueOf(req.expiryYear())));
        c.setCvv(crypto.encrypt(req.cvv()));
        repo.save(c);

        repo.save(c);

        return new CardResponse(
                c.getId(),
                c.getPanLast4(),
                c.getBrand(),
                c.getCreatedAt().toString()
        );
    }

    public Optional<CardResponse> getByPan(String pan) {
        validator.validatePan(pan);
        return repo.findByPanHash(panHash.hash(pan))
                .map(c -> new CardResponse(c.getId(), c.getPanLast4(), c.getBrand(), c.getCreatedAt().toString()));
    }

}
