package com.sunsheen.mom.base.source.utils;

import com.sunsheen.mom.base.source.pojo.entity.LibTdl;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;

import java.io.InputStream;

public class BucketUtil {


    public static LibTdl store(StorageStrategy memoryService, BucketLibType bucketLibType, String filename, InputStream fileInputStream) {
        LibTdl libTdl = new LibTdl();
        switch (bucketLibType) {
            case ROLE_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "role/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.ROLE_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/role/" + filename);
                break;
            case DEVICE_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "device/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.DEVICE_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/device/" + filename);
                break;
            case MATERIAL_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "material/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.MATERIAL_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/material/" + filename);
                break;
            case METHOD_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "method/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.METHOD_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/method/" + filename);
                break;
            case ENVIRONMENT_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "environment/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.ENVIRONMENT_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/environment/" + filename);
                break;
            case SERVICE_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "service/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.SERVICE_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/service/" + filename);
                break;
            case SCENE_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "scene/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.SCENE_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/scene/" + filename);
                break;
            case SCENEUNIT_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "sceneunit/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.SCENEUNIT_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/sceneunit/" + filename);
                break;
            case DOMAIN_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "domain/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.DOMAIN_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/domain/" + filename);
                break;
            case PAGECOMP_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "pagecomp/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.PAGECOMP_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/pagecomp/" + filename);
                break;
            case PAGELOGICCOMP_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "pagelogiccomp/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.PAGELOGICCOMP_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/pagelogiccomp/" + filename);
                break;
            case BUSILOGICCOMP_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "busilogiccomp/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.BUSILOGICCOMP_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/busilogiccomp/" + filename);
                break;
            case SERVCOMP_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "servcomp/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.SERVCOMP_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/servcomp/" + filename);
                break;
            case PAGE_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "page/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.PAGE_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/page/" + filename);
                break;
            case PAGELOGIC_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "pagelogic/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.PAGELOGIC_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/pagelogic/" + filename);
                break;
            case BUSILOGIC_BUCKET:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "busilogic/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.BUSILOGIC_BUCKET.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/busilogic/" + filename);
                break;
            case DATA_MODEL:
                memoryService.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "datamodel/" + filename, fileInputStream);
                libTdl.setLibCode(BucketLibType.DATA_MODEL.toString());
                libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/datamodel/" + filename);
                break;
            default:
                libTdl = null;
        }
        return libTdl;
    }
}
