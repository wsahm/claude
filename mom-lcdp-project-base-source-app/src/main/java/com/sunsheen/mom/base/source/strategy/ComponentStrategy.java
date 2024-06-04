/**
 *
 */
package com.sunsheen.mom.base.source.strategy;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.tmp.MomBrTbTmp;
import com.sunsheen.mom.base.source.properties.MomBaseSourceProperties;
import com.sunsheen.mom.base.source.service.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
public interface ComponentStrategy<T> {
    static String ZIP_SUFFIX = ".hpk";
    String HANDLE_TYPE_COVER = "cover";
    String HANDLE_TYPE_CREATE = "create";
    String HANDLE_TYPE_NORMAL = "normal";
    static String NPM_CODE_SUFFIX = ".npmcode.zip";
    static Logger logger = LoggerFactory.getLogger(ComponentStrategy.class);
    String DOMAIN = ResLibType.DOAMIN.toString() + "1233";

    default File downLoad(String id, String fileName) {
        TmpMapper tmpMapper = SpringContextUtil.getBean(TmpMapper.class);
        MomBaseSourceProperties momBaseSourceProperties = SpringContextUtil.getBean(MomBaseSourceProperties.class);
        StorageService memoryService = SpringContextUtil.getBean(StorageService.class);
        try {
            fileName = fileName.substring(0, fileName.indexOf("/"));
            MomBrTbTmp momBrTbTmp = tmpMapper.selecTbTmpById(id);
            String path = momBrTbTmp.getPath();
            int index = path.indexOf("/");
            String bucketName = path.substring(0, index);
            InputStream in = memoryService.getObject(bucketName, path.substring(index + 1));

            File file = Paths.get(momBaseSourceProperties.getTmp().getAnalysisPath(), fileName + BaseSourceConstants.ZIP_SUFFIX)
                    .toFile();

            FileUtil.writeFromStream(in, file);
            return file;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return null;
    }

    List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath) throws Exception;

    default void inputLib(Conflict conflict, String resType, String minioStorPath, List<T> datas,
                          Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
    }

    /**
     * 根据冲突存储组件
     *
     * @param conflict 冲突
     * @return 组件
     */
    default T storageWith(Conflict conflict, Map<String, String> codeIdMapping) {
        logger.error("类{}不支持storageWith(Conflict conflict, Map<String, String> codeIdMapping)", this.getClass().getName());
        throw new UnsupportedOperationException("this class %s not support operation".formatted(this.getClass()));
    }

    /**
     * 获取物质编码到版本号的映射
     *
     * @return key是物质编码，value是版本号
     */
    default Map<String, String> getCodeVersionMapping(Conflict conflict) {
        logger.error("类{}不支持getCodeVersionMapping(Conflict conflict)", this.getClass().getName());
        throw new UnsupportedOperationException("this class %s not support operation".formatted(this.getClass()));
    }

}
