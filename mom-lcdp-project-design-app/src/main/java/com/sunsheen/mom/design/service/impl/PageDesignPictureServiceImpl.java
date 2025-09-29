package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.PageDesignPicture;
import com.sunsheen.mom.design.repository.PageDesignPictureRepository;
import com.sunsheen.mom.design.service.PageDesignPictureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PageDesignPictureServiceImpl implements PageDesignPictureService {

    @Autowired
    private PageDesignPictureRepository pageDesignPictureRepository;


    /**
     * 根据 type 和 directory_id 判断是否存在数据
     * 存在就修改，不存在就新增
     */
    public PageDesignPicture saveOrUpdateByTypeAndDirectory(PageDesignPicture picture) {
        Optional<PageDesignPicture> existing =
                pageDesignPictureRepository.findByTypeAndDirectoryId(picture.getType(), picture.getDirectory_id());

        if (existing.isPresent()) {
            // 已存在 → 修改
            PageDesignPicture old = existing.get();
            old.setPicture_base64(picture.getPicture_base64());
            return pageDesignPictureRepository.save(old);
        } else {
            // 不存在 → 新增
            return pageDesignPictureRepository.save(picture);
        }
    }

    @Override
    public List<PageDesignPicture> queryByDirectoryId(String directoryId) {
        return pageDesignPictureRepository.findByDirectoryId(directoryId);
    }


}
