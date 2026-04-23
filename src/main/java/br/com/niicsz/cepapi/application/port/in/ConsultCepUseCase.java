package br.com.niicsz.cepapi.application.port.in;

import br.com.niicsz.cepapi.domain.model.Address;

public interface ConsultCepUseCase {
    Address consultCep(String cep);
}
