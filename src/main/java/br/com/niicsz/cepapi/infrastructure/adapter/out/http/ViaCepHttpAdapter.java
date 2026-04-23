package br.com.niicsz.cepapi.infrastructure.adapter.out.http;

import br.com.niicsz.cepapi.application.port.out.ConsultCepPort;
import br.com.niicsz.cepapi.domain.exception.CepNotFoundException;
import br.com.niicsz.cepapi.domain.exception.ProviderUnavailableException;
import br.com.niicsz.cepapi.domain.model.Address;
import br.com.niicsz.cepapi.infrastructure.config.ViaCepProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class ViaCepHttpAdapter implements ConsultCepPort {

    private final RestClient restClient;
    private final ViaCepProperties viaCepProperties;

    public ViaCepHttpAdapter(RestClient.Builder restClientBuilder, ViaCepProperties viaCepProperties) {
        this.restClient = restClientBuilder.build();
        this.viaCepProperties = viaCepProperties;
    }

    @Override
    @CircuitBreaker(name = "viacep")
    @Retry(name = "viacep")
    public Address consult(String cep) {
        String url = viaCepProperties.getUrl() + "/ws/{cep}/json/";
        log.info("Chamando API externa ViaCEP para o CEP: {}", cep);
        
        long start = System.currentTimeMillis();
        try {
            ViaCepResponse response = restClient.get()
                    .uri(url, cep)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.warn("Erro 4xx ao chamar ViaCEP para o CEP: {}", cep);
                        throw new br.com.niicsz.cepapi.domain.exception.InvalidCepException("Formato de CEP inválido para o provedor.");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        log.error("Erro 5xx ao chamar ViaCEP para o CEP: {}", cep);
                        throw new ProviderUnavailableException("Serviço de CEP indisponível no momento.");
                    })
                    .body(ViaCepResponse.class);

            if (response == null || Boolean.TRUE.equals(response.erro())) {
                log.info("CEP não encontrado pelo provedor externo: {}", cep);
                throw new CepNotFoundException("CEP " + cep + " não encontrado.");
            }

            log.info("Retorno do provedor externo com sucesso para o CEP: {}. Duração: {}ms", cep, (System.currentTimeMillis() - start));

            return new Address(
                    response.cep(),
                    response.logradouro(),
                    response.complemento(),
                    response.bairro(),
                    response.localidade(),
                    response.uf()
            );
        } catch (Exception e) {
            log.error("Falha inesperada ao tentar consultar provedor externo ViaCEP para o CEP: {}. Duração: {}ms", cep, (System.currentTimeMillis() - start), e);
            throw e;
        }
    }
}
