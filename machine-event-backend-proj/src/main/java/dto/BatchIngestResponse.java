package com.chiragkhamparia.machine_event_backend_proj.dto;

import java.util.List;

public class BatchIngestResponse {
    public int accepted;
    public int updated;
    public int deduped;
    public int rejected;
    public List<RejectionDTO> rejections;

    public BatchIngestResponse(int accepted, int updated, int deduped,
                               int rejected, List<RejectionDTO> rejections) {
        this.accepted = accepted;
        this.updated = updated;
        this.deduped = deduped;
        this.rejected = rejected;
        this.rejections = rejections;
    }
}

