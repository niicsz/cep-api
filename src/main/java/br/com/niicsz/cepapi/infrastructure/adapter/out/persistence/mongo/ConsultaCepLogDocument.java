package br.com.niicsz.cepapi.infrastructure.adapter.out.persistence.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "cep_query_logs")
public class ConsultaCepLogDocument {
    @Id
    private String id;
    private String cep;
    private boolean success;
    private String errorMessage;
    private LocalDateTime timestamp;

    public ConsultaCepLogDocument() {
    }

    public ConsultaCepLogDocument(String cep, boolean success, String errorMessage, LocalDateTime timestamp) {
        this.cep = cep;
        this.success = success;
        this.errorMessage = errorMessage;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getCep() { return cep; }
    public boolean isSuccess() { return success; }
    public String getErrorMessage() { return errorMessage; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
