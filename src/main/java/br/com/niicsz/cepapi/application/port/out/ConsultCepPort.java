package br.com.niicsz.cepapi.application.port.out;

import br.com.niicsz.cepapi.domain.model.Address;

public interface ConsultCepPort {
    Address consult(String cep);
}
