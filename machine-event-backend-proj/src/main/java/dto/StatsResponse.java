package com.chiragkhamparia.machine_event_backend_proj.dto;

import java.time.Instant;

public class StatsResponse {
    public String machineId;
    public Instant start;
    public Instant end;
    public long eventsCount;
    public long defectsCount;
    public double avgDefectRate;
    public String status;

    public StatsResponse(String machineId, Instant start, Instant end,
                         long eventsCount, long defectsCount,
                         double avgDefectRate, String status) {
        this.machineId = machineId;
        this.start = start;
        this.end = end;
        this.eventsCount = eventsCount;
        this.defectsCount = defectsCount;
        this.avgDefectRate = avgDefectRate;
        this.status = status;
    }
}

