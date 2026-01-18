package com.chiragkhamparia.machine_event_backend_proj.controller;

import com.chiragkhamparia.machine_event_backend_proj.dto.*;
import com.chiragkhamparia.machine_event_backend_proj.model.MachineEvent;
import com.chiragkhamparia.machine_event_backend_proj.repository.EventRepository;
import com.chiragkhamparia.machine_event_backend_proj.service.EventService;
import com.chiragkhamparia.machine_event_backend_proj.util.ResultType;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestController
public class EventController {

    private final EventService service;
    private final EventRepository repository;

    public EventController(EventService service, EventRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping("/events/batch")
    public BatchIngestResponse ingest(@RequestBody List<EventDTO> events) {

        int accepted = 0, updated = 0, deduped = 0, rejected = 0;
        List<RejectionDTO> rejections = new ArrayList<>();

        for (EventDTO dto : events) {
            try {
                ResultType r = service.process(dto);
                switch (r) {
                    case ACCEPTED -> accepted++;
                    case UPDATED -> updated++;
                    case DEDUPED -> deduped++;
                }
            } catch (Exception e) {
                rejected++;
                rejections.add(new RejectionDTO(dto.eventId, e.getMessage()));
            }
        }

        return new BatchIngestResponse(
                accepted, updated, deduped, rejected, rejections
        );
    }

    @GetMapping("/stats")
    public StatsResponse stats(
            @RequestParam String machineId,
            @RequestParam Instant start,
            @RequestParam Instant end
    ) {
        List<MachineEvent> events =
                repository.findInWindow(machineId, start, end);

        long eventsCount = events.size();

        long defects = events.stream()
                .filter(e -> e.getDefectCount() != -1)
                .mapToLong(MachineEvent::getDefectCount)
                .sum();

        double hours = Duration.between(start, end).toSeconds() / 3600.0;

        double avgRate = defects / hours;
        String status = avgRate < 2.0 ? "Healthy" : "Warning";

        return new StatsResponse(
                machineId, start, end,
                eventsCount, defects, avgRate, status
        );
    }
}

