package com.challenge.visa.component.CardValidator;

import org.springframework.stereotype.Component;

@Component
public class CardValidator {

    public void validatePan(String pan) {
        int sum = 0; boolean alt = false;
        for (int i = pan.length()-1; i>=0; i--) {
            int n = pan.charAt(i) - '0';
            if (alt) { n *= 2; if (n>9) n -= 9; }
            sum += n; alt = !alt;
        }
        if (sum % 10 != 0) throw new IllegalArgumentException("PAN inválido (Luhn).");
    }

    public static String detectBrand(String pan) {
        if (pan.startsWith("4")) return "VISA";
        if (pan.startsWith("5")) return "MASTERCARD";
        if (pan.startsWith("3")) return "AMEX";
        return "UNKNOWN";
    }
}
