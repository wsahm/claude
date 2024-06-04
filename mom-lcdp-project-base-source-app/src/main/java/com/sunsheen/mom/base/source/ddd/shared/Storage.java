package com.sunsheen.mom.base.source.ddd.shared;

import com.sunsheen.mom.base.source.strategy.StorageStrategy;

/**
 * 可存储
 */
public interface Storage {

    void storageBy(StorageStrategy storageStrategy);
}
