package br.com.niicsz.cepapi.infrastructure.adapter.in.web;

import br.com.niicsz.cepapi.application.port.in.ConsultCepUseCase;
import br.com.niicsz.cepapi.domain.model.Address;
import br.com.niicsz.cepapi.infrastructure.adapter.in.web.api.CepApi;
import br.com.niicsz.cepapi.infrastructure.adapter.in.web.dto.EnderecoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class CepController implements CepApi {

    private final ConsultCepUseCase consultCepUseCase;

    public CepController(ConsultCepUseCase consultCepUseCase) {
        this.consultCepUseCase = consultCepUseCase;
    }

    @Override
    public ResponseEntity<EnderecoResponse> consultarCep(String cep) {
        log.info("Recebida requisição para consultar CEP: {}", cep);
        Address address = consultCepUseCase.consultCep(cep);
        
        EnderecoResponse response = new EnderecoResponse();
        response.setCep(address.cep());
        response.setLogradouro(address.logradouro());
        response.setComplemento(address.complemento());
        response.setBairro(address.bairro());
        response.setLocalidade(address.localidade());
        response.setUf(address.uf());
        
        log.info("Requisição processada com sucesso para o CEP: {}", cep);
        return ResponseEntity.ok(response);
    }
}
