package br.com.niicsz.cepapi.infrastructure.config;

import br.com.niicsz.cepapi.application.port.out.ConsultCepPort;
import br.com.niicsz.cepapi.application.port.out.SaveQueryLogPort;
import br.com.niicsz.cepapi.application.service.ConsultCepService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeansConfig {

    @Bean
    public ConsultCepService consultCepService(ConsultCepPort consultCepPort, SaveQueryLogPort saveQueryLogPort) {
        return new ConsultCepService(consultCepPort, saveQueryLogPort);
    }
}
