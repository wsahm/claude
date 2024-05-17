package com.sunsheen.mom.base.source.domain;

import com.sunsheen.mom.base.source.domain.id.InboundId;
import lombok.Data;

import java.time.Instant;
import java.util.List;

/**
 * 入库申请信息
 */
@Data
public class Inbound {
    private InboundId id;
    private String storagePath;
    private String originalFilename;
    private List<Conflict> conflicts;
    private Instant createdAt;
    private String creatorId;
    private String createdIP;
    private Instant updatedAt;
    private String updaterId;
    private String updatedIP;
}
