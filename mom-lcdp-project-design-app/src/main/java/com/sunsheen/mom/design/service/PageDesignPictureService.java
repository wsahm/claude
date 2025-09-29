package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.PageDesignPicture;

import java.util.List;

public interface PageDesignPictureService {
    public PageDesignPicture saveOrUpdateByTypeAndDirectory(PageDesignPicture picture);

    // 通过目录id查询一组图片
    List<PageDesignPicture> queryByDirectoryId(String directoryId);
}
