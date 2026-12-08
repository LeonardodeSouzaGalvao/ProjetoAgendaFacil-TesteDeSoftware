package br.agendafacil.service;

import br.agendafacil.dto.ServiceResponse;
import br.agendafacil.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ServiceRepository serviceRepository;

    /** RF01 - lista os serviços disponíveis, ordenados por id. */
    @Transactional(readOnly = true)
    public List<ServiceResponse> listServices() {
        return serviceRepository.findAll().stream()
                .sorted(Comparator.comparing(s -> s.getId()))
                .map(ServiceResponse::from)
                .toList();
    }
}
