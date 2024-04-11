package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.pojo.dto.source.BaseSourceResponse;
import com.sunsheen.mom.generate.pojo.dto.source.ComponentDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.LibTdlUploadDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.PageComponentService;
import com.sunsheen.mom.generate.utils.FileUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class PageComponentServiceImpl implements PageComponentService {

    private final BaseSourceApi baseSourceApi;
    private final GlobalProperties globalProperties;
    private final String rootPath;

    public PageComponentServiceImpl(String rootPath, BaseSourceApi baseSourceApi, GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.baseSourceApi = baseSourceApi;
        this.rootPath = rootPath;

    }

    @Override
    public Restful upload(PageComponentDto pageComponentDto) {
        String projectName = pageComponentDto.getProjectName();
        String pageCode = pageComponentDto.getPageCode();
        String code = pageComponentDto.getCode();
        List<String> pageFlows = pageComponentDto.getPageFlows();
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(pageCode).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        String sceneUnit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode).toString();
        File temp = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile();
        try {
            //创建临时目录
            temp.mkdir();
            Path component = Paths.get(temp.getAbsolutePath(), code + ".pcom.info");
            //将构建内容写入文件
            FileUtil.writeString(pageComponentDto.getComponent(), component);
            //复制页面逻辑流文件
            for (String pageFlow : pageFlows) {
                File file = Paths.get(sceneUnit, pageFlow + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
                if (file.exists()) {
                    FileUtil.copy(file.toPath(), temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            //处理实现上传的组件图片
            String storePath = globalProperties.getFileServer().getStorePath(globalProperties.getFileServer().BUCKET);
            Path img = Paths.get(storePath, pageComponentDto.getImg());
            FileUtil.move(img, temp.toPath(), true);
            //压缩
            File zip = ZipUtil.zip(temp);
            LibTdlUploadDto libTdlUploadDto = new LibTdlUploadDto();
            libTdlUploadDto.setLibCode(pageComponentDto.getLibCode());
            libTdlUploadDto.setFile(zip);
            libTdlUploadDto.setCompImg(Paths.get(temp.getAbsolutePath(), pageComponentDto.getImg()).toFile());
            ResponseEntity<BaseSourceResponse> baseSourceResponseResponse = baseSourceApi.uploadLibTdl(libTdlUploadDto);
            BaseSourceResponse baseSourceResponse = baseSourceResponseResponse.getBody();
            if (baseSourceResponse.getCode() == 200) {
                return Restful.builder().msg("上传成功").build();
            } else {
                throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSON.toJSONString(baseSourceResponse) + "]");
            }
        } catch (Exception e) {
            throw new UploadException("上传失败", e);
        } finally {
            //清空tmp目录
            FileUtil.clean(temp.getParentFile());
        }
    }


    @Override
    public Restful get() {
        ResponseEntity<BaseSourceResponse<List<ComponentDto>>> response = baseSourceApi.compPageAll();
        BaseSourceResponse<List<ComponentDto>> componentDto = response.getBody();
        return Restful.builder().msg(componentDto.getMsg()).data(componentDto.getData()).build();
    }

}
