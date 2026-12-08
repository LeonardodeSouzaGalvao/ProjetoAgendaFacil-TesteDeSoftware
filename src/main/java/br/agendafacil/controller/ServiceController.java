package br.agendafacil.controller;

import br.agendafacil.dto.ServiceResponse;
import br.agendafacil.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/services")
@RequiredArgsConstructor
@Tag(name = "Serviços")
public class ServiceController {

    private final CatalogService catalogService;

    @GetMapping
    @Operation(summary = "RF01 - Consultar serviços disponíveis")
    @ApiResponse(responseCode = "200", description = "Lista de serviços com nome, descrição, preço e duração")
    @ApiResponse(responseCode = "503", description = "SERVICO_INDISPONIVEL")
    public List<ServiceResponse> list() {
        return catalogService.listServices();
    }
}
