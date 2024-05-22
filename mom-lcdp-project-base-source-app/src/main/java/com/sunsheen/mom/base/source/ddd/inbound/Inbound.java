package com.sunsheen.mom.base.source.ddd.inbound;

import lombok.Data;

import java.time.Instant;
import java.util.List;

/**
 * 入库申请信息 聚合根
 *
 * @author wangning 2024/05/17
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
