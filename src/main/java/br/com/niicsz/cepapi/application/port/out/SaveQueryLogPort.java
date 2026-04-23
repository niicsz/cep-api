package br.com.niicsz.cepapi.application.port.out;

import br.com.niicsz.cepapi.domain.model.CepQueryLog;

public interface SaveQueryLogPort {
    void save(CepQueryLog log);
}
