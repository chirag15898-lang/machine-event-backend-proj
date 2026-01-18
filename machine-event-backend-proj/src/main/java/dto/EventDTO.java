package com.chiragkhamparia.machine_event_backend_proj.dto;

import java.time.Instant;

public class EventDTO {
    public String eventId;
    public Instant eventTime;
    public String machineId;
    public Long durationMs;
    public Integer defectCount;
}
