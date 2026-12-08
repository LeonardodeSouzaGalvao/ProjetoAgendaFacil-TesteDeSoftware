package br.agendafacil.config;

import br.agendafacil.model.ServiceEntity;
import br.agendafacil.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Carrega os 3 serviços fixos (ids 1, 2 e 3) ao iniciar a aplicação.
 * Só insere se a tabela estiver vazia, para não duplicar no banco em arquivo.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ServiceRepository serviceRepository;

    @Override
    public void run(String... args) {
        if (serviceRepository.count() > 0) {
            return;
        }
        serviceRepository.saveAll(List.of(
                new ServiceEntity("Corte de cabelo", "Corte masculino ou feminino", new BigDecimal("40.00"), 30),
                new ServiceEntity("Barba", "Barba com toalha quente", new BigDecimal("30.00"), 30),
                new ServiceEntity("Corte + barba", "Pacote completo", new BigDecimal("65.00"), 60)
        ));
        log.info("Seed de serviços carregado: {} serviços", serviceRepository.count());
    }
}
