package br.agendafacil.exception;

import org.springframework.http.HttpStatus;


public class PastDateException extends BusinessException {

    public PastDateException() {
        super(HttpStatus.BAD_REQUEST, "DATA_PASSADA",
                "Não é possível agendar para uma data ou horário que já passou.");
    }
}
