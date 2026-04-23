package br.com.niicsz.cepapi.domain.model;

import java.time.LocalDateTime;

public record CepQueryLog(
        String id,
        String cep,
        boolean success,
        String errorMessage,
        LocalDateTime timestamp
) {
    public static CepQueryLog success(String cep) {
        return new CepQueryLog(null, cep, true, null, LocalDateTime.now());
    }

    public static CepQueryLog error(String cep, String errorMessage) {
        return new CepQueryLog(null, cep, false, errorMessage, LocalDateTime.now());
    }
}
