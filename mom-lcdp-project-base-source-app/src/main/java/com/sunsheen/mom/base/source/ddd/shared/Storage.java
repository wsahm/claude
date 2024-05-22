package com.sunsheen.mom.base.source.ddd.shared;

import com.sunsheen.mom.base.source.service.StorageService;

/**
 * 可存储
 */
public interface Storage {

    void storageBy(StorageService storageService);
}
