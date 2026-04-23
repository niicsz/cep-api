package br.com.niicsz.cepapi.application.service;

import br.com.niicsz.cepapi.application.port.out.ConsultCepPort;
import br.com.niicsz.cepapi.application.port.out.SaveQueryLogPort;
import br.com.niicsz.cepapi.domain.exception.CepNotFoundException;
import br.com.niicsz.cepapi.domain.exception.InvalidCepException;
import br.com.niicsz.cepapi.domain.model.Address;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultCepServiceTest {

    @Mock
    private ConsultCepPort consultCepPort;

    @Mock
    private SaveQueryLogPort saveQueryLogPort;

    @InjectMocks
    private ConsultCepService consultCepService;

    @Test
    void shouldReturnAddressWhenCepIsValidAndFound() {
        String cep = "01001-000";
        String formattedCep = "01001000";
        Address expectedAddress = new Address(formattedCep, "Praça da Sé", "lado ímpar", "Sé", "São Paulo", "SP");
        
        when(consultCepPort.consult(formattedCep)).thenReturn(expectedAddress);

        Address actualAddress = consultCepService.consultCep(cep);

        assertEquals(expectedAddress, actualAddress);
        verify(saveQueryLogPort, times(1)).save(argThat(log -> log.success() && log.cep().equals(formattedCep)));
    }

    @Test
    void shouldThrowInvalidCepExceptionWhenCepFormatIsInvalid() {
        String invalidCep = "0100100A";

        assertThrows(InvalidCepException.class, () -> consultCepService.consultCep(invalidCep));
        verifyNoInteractions(consultCepPort, saveQueryLogPort);
    }

    @Test
    void shouldThrowCepNotFoundExceptionWhenCepIsNotFound() {
        String cep = "99999-999";
        String formattedCep = "99999999";

        when(consultCepPort.consult(formattedCep)).thenThrow(new CepNotFoundException("Não encontrado"));

        assertThrows(CepNotFoundException.class, () -> consultCepService.consultCep(cep));
        verify(saveQueryLogPort, times(1)).save(argThat(log -> !log.success() && log.cep().equals(formattedCep)));
    }
}
