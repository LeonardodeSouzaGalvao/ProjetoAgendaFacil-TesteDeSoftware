package br.agendafacil.service;

import br.agendafacil.dto.AppointmentRequest;
import br.agendafacil.dto.AppointmentResponse;
import br.agendafacil.exception.PastDateException;
import br.agendafacil.exception.ServiceNotFoundException;
import br.agendafacil.exception.TimeSlotUnavailableException;
import br.agendafacil.model.Appointment;
import br.agendafacil.model.AppointmentStatus;
import br.agendafacil.model.ServiceEntity;
import br.agendafacil.repository.AppointmentRepository;
import br.agendafacil.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceRepository serviceRepository;

    @Transactional
    public AppointmentResponse create(AppointmentRequest request) {
        // RN02
        ServiceEntity service = serviceRepository.findById(request.serviceId())
                .orElseThrow(() -> new ServiceNotFoundException(request.serviceId()));

        // RN03
        LocalDateTime start = request.startTime();
        if (!start.isAfter(LocalDateTime.now())) {
            throw new PastDateException();
        }

        // RN04
        LocalDateTime end = start.plusMinutes(service.getDurationMinutes());
        if (appointmentRepository.existsConflict(start, end)) {
            throw new TimeSlotUnavailableException();
        }

        // RN07
        Appointment appointment = new Appointment(
                request.clientName().trim(),
                request.clientContact().trim(),
                service,
                start,
                end,
                AppointmentStatus.CONFIRMADO
        );
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

}
