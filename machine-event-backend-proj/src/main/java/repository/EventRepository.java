package com.chiragkhamparia.machine_event_backend_proj.repository;

import com.chiragkhamparia.machine_event_backend_proj.model.MachineEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<MachineEvent, Long> {

    Optional<MachineEvent> findByEventId(String eventId);

    @Query("""
        SELECT e FROM MachineEvent e
        WHERE e.machineId = :machineId
        AND e.eventTime >= :start
        AND e.eventTime < :end
    """)
    List<MachineEvent> findInWindow(
            String machineId, Instant start, Instant end
    );
}

