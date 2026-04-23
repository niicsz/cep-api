package br.com.niicsz.cepapi.application.service;

import br.com.niicsz.cepapi.application.port.in.ConsultCepUseCase;
import br.com.niicsz.cepapi.application.port.out.ConsultCepPort;
import br.com.niicsz.cepapi.application.port.out.SaveQueryLogPort;
import br.com.niicsz.cepapi.domain.exception.InvalidCepException;
import br.com.niicsz.cepapi.domain.model.Address;
import br.com.niicsz.cepapi.domain.model.CepQueryLog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ConsultCepService implements ConsultCepUseCase {

    private final ConsultCepPort consultCepPort;
    private final SaveQueryLogPort saveQueryLogPort;

    public ConsultCepService(ConsultCepPort consultCepPort, SaveQueryLogPort saveQueryLogPort) {
        this.consultCepPort = consultCepPort;
        this.saveQueryLogPort = saveQueryLogPort;
    }

    @Override
    public Address consultCep(String cep) {
        log.info("Iniciando consulta para o CEP: {}", cep);
        
        if (cep == null || !cep.matches("^\\d{5}-?\\d{3}$")) {
            log.warn("Formato de CEP inválido fornecido: {}", cep);
            throw new InvalidCepException("O CEP fornecido tem formato inválido.");
        }

        String formattedCep = cep.replace("-", "");

        try {
            Address address = consultCepPort.consult(formattedCep);
            saveQueryLogPort.save(CepQueryLog.success(formattedCep));
            log.info("Consulta concluída com sucesso para o CEP: {}", formattedCep);
            return address;
        } catch (Exception e) {
            log.error("Erro ao consultar o CEP: {}", formattedCep, e);
            saveQueryLogPort.save(CepQueryLog.error(formattedCep, e.getMessage()));
            throw e;
        }
    }
}
