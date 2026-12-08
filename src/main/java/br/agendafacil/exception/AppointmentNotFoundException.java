package br.agendafacil.exception;

import org.springframework.http.HttpStatus;

public class AppointmentNotFoundException extends BusinessException {

    public AppointmentNotFoundException(Long appointmentId) {
        super(HttpStatus.NOT_FOUND, "AGENDAMENTO_NAO_ENCONTRADO",
                "Agendamento com id " + appointmentId + " não encontrado.");
    }
}
