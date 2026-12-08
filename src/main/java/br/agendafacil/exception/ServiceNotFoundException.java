package br.agendafacil.exception;

import org.springframework.http.HttpStatus;

public class ServiceNotFoundException extends BusinessException {

    public ServiceNotFoundException(Long serviceId) {
        super(HttpStatus.NOT_FOUND, "SERVICO_NAO_ENCONTRADO",
                "Serviço com id " + serviceId + " não encontrado.");
    }
}
