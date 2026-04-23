package br.com.niicsz.cepapi.infrastructure.adapter.out.persistence.mongo;

import br.com.niicsz.cepapi.application.port.out.SaveQueryLogPort;
import br.com.niicsz.cepapi.domain.model.CepQueryLog;
import org.springframework.stereotype.Component;

@Component
public class ConsultaCepLogMongoAdapter implements SaveQueryLogPort {

    private final ConsultaCepLogRepository repository;

    public ConsultaCepLogMongoAdapter(ConsultaCepLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(CepQueryLog log) {
        ConsultaCepLogDocument document = new ConsultaCepLogDocument(
                log.cep(),
                log.success(),
                log.errorMessage(),
                log.timestamp()
        );
        repository.save(document);
    }
}
