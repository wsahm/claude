package com.sunsheen.mom.base.source.service;

import java.io.File;

/**
 * 压缩包组合服务，下载场景、场景单元等资源时，通过此服务组装压缩包
 *
 * @author wangning 2024/05/07
 */
public interface CombineService {

    File combine(String id);
}
