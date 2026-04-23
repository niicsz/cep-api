package br.com.niicsz.cepapi.domain.model;

public record Address(
        String cep,
        String logradouro,
        String complemento,
        String bairro,
        String localidade,
        String uf
) {
}
