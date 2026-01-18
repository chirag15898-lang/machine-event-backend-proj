package com.chiragkhamparia.machine_event_backend_proj.service;

import com.chiragkhamparia.machine_event_backend_proj.dto.EventDTO;
import com.chiragkhamparia.machine_event_backend_proj.exception.ValidationException;
import com.chiragkhamparia.machine_event_backend_proj.model.MachineEvent;
import com.chiragkhamparia.machine_event_backend_proj.repository.EventRepository;
import com.chiragkhamparia.machine_event_backend_proj.util.ResultType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    private void validate(EventDTO dto) {
        if (dto.durationMs < 0 || dto.durationMs > 6 * 60 * 60 * 1000) {
            throw new ValidationException("INVALID_DURATION");
        }
        if (dto.eventTime.isAfter(Instant.now().plus(15, ChronoUnit.MINUTES))) {
            throw new ValidationException("FUTURE_EVENT");
        }
    }

    @Transactional
    public ResultType process(EventDTO dto) {
        validate(dto);

        Instant now = Instant.now();
        Optional<MachineEvent> existingOpt = repository.findByEventId(dto.eventId);

        if (existingOpt.isEmpty()) {
            repository.save(map(dto, now));
            return ResultType.ACCEPTED;
        }

        MachineEvent existing = existingOpt.get();

        if (samePayload(existing, dto)) {
            return ResultType.DEDUPED;
        }

        if (now.isAfter(existing.getReceivedTime())) {
            update(existing, dto, now);
            return ResultType.UPDATED;
        }

        return ResultType.IGNORED;
    }

    private MachineEvent map(EventDTO dto, Instant now) {
        MachineEvent e = new MachineEvent();
        e.setEventId(dto.eventId);
        e.setEventTime(dto.eventTime);
        e.setMachineId(dto.machineId);
        e.setDurationMs(dto.durationMs);
        e.setDefectCount(dto.defectCount);
        e.setReceivedTime(now);
        return e;
    }

    private void update(MachineEvent e, EventDTO dto, Instant now) {
        e.setEventTime(dto.eventTime);
        e.setMachineId(dto.machineId);
        e.setDurationMs(dto.durationMs);
        e.setDefectCount(dto.defectCount);
        e.setReceivedTime(now);
    }

    private boolean samePayload(MachineEvent e, EventDTO dto) {
        return Objects.equals(e.getEventTime(), dto.eventTime)
                && Objects.equals(e.getMachineId(), dto.machineId)
                && Objects.equals(e.getDurationMs(), dto.durationMs)
                && Objects.equals(e.getDefectCount(), dto.defectCount);
    }
}

