package br.agendafacil.exception;

import org.springframework.http.HttpStatus;

public class TimeSlotUnavailableException extends BusinessException {

    public TimeSlotUnavailableException() {
        super(HttpStatus.CONFLICT, "HORARIO_INDISPONIVEL",
                "O horário solicitado não está disponível.");
    }
}
