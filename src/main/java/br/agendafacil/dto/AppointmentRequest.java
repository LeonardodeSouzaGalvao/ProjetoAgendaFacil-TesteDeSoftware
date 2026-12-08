package br.agendafacil.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AppointmentRequest(
        @NotBlank(message = "O nome do cliente é obrigatório.")
        String clientName,

        @NotBlank(message = "O contato do cliente é obrigatório.")
        String clientContact,

        @NotNull(message = "O serviço é obrigatório.")
        Long serviceId,

        @NotNull(message = "A data e o horário são obrigatórios.")
        LocalDateTime startTime
) {
}
