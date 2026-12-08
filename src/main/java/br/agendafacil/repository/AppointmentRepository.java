package br.agendafacil.repository;

import br.agendafacil.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
            select case when count(a) > 0 then true else false end
            from Appointment a
            where a.startTime < :end and a.endTime > :start
            """)
    boolean existsConflict(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
