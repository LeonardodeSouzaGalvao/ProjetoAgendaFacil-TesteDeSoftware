package br.agendafacil.controller;

import br.agendafacil.dto.AppointmentRequest;
import br.agendafacil.dto.AppointmentResponse;
import br.agendafacil.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@Tag(name = "Agendamentos")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @Operation(summary = "RF02 - Realizar agendamento")
    @ApiResponse(responseCode = "201", description = "Agendamento confirmado")
    @ApiResponse(responseCode = "400", description = "DADOS_INVALIDOS ou DATA_PASSADA")
    @ApiResponse(responseCode = "404", description = "SERVICO_NAO_ENCONTRADO")
    @ApiResponse(responseCode = "409", description = "HORARIO_INDISPONIVEL")
    @ApiResponse(responseCode = "503", description = "SERVICO_INDISPONIVEL")
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest request) {
        AppointmentResponse created = appointmentService.create(request);
        return ResponseEntity
                .created(URI.create("/appointments/" + created.id()))
                .body(created);
    }
}
