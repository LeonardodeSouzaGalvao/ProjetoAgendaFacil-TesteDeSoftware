package br.agendafacil.dto;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Formato único de erro da API: { "error": "...", "message": "...", "timestamp": "..." }.
 */
public record ErrorResponse(
        String error,
        String message,
        LocalDateTime timestamp
) {

    public static ErrorResponse of(String error, String message) {
        return new ErrorResponse(error, message, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
    }
}
