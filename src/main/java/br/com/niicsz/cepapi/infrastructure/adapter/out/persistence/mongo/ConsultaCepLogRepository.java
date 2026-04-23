package br.com.niicsz.cepapi.infrastructure.adapter.out.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsultaCepLogRepository extends MongoRepository<ConsultaCepLogDocument, String> {
}
