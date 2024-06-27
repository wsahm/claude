package com.sunsheen.mom.base.source.strategy.download;


import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.ResourceReview;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.repository.ResourceReviewRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service("download" + BaseSourceConstants.TEMP_BUCKET)
@RequiredArgsConstructor
public class TempDownloadStrategy implements DownloadStrategy {

    private final ResourceReviewRepository resourceReviewRepository;

    public final StorageStrategy storageStrategy;

    @Override
    public DownloadVo download(String id) {
        ResourceReview resourceReview = resourceReviewRepository.findById(id).get();
        String bucket = resourceReview.getBucket();
        String type = resourceReview.getType().getCode();
        String fileName = resourceReview.getFileName();
        File file = storageStrategy.getFile(bucket, type, fileName);
        DownloadVo downloadVo = new DownloadVo();
        downloadVo.setFile(file);
        downloadVo.setFileName(fileName);
        return downloadVo;
    }
}
