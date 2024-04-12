package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.exception.DownloadException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.pojo.dto.source.BaseSourceResponse;
import com.sunsheen.mom.generate.pojo.dto.source.ComponentDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.LibTdlUploadDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.PageComponentService;
import com.sunsheen.mom.generate.utils.FileUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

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
            Path component = Paths.get(temp.getAbsolutePath(), code + ProjectConstants.SUFFIX_PCOM_INFO);
            //将构件内容写入文件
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

    @Override
    public Restful download(String projectName, String pageCode, String pageComponentCode) {
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(pageCode).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        Path unit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode);
        File tmpZip = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, pageComponentCode + ProjectConstants.SUFFIX_HPK).toFile();
        try {
            Resource resource = baseSourceApi.downloadFile("pagecomp", pageComponentCode);
            if (resource != null && resource.exists()) {
                try (InputStream inputStream = resource.getInputStream()) {
                    FileUtil.writeFromStream(inputStream, tmpZip);
                } catch (IOException e) {
                    throw new DownloadException("从基础资源库下载业务组件失败", e);
                }
            } else {
                throw new DownloadException("从基础资源库下载业务组件失败,下载内容为null");
            }
            ZipUtil.unzip(tmpZip);
            String pageComponentTemp = Paths.get(tmpZip.getParent(), pageComponentCode).toString();
            File[] files = FileUtil.ls(pageComponentTemp);
            List<String> pageFlows = new ArrayList<>();
            for (File file : files) {
                String fileName = file.getName();
                if (fileName.startsWith(ProjectConstants.PAGE_FLOW_CODE_PREFIX_PL) && fileName.endsWith(ProjectConstants.SUFFIX_PFLO_INFO)) {
                    //获取文件内的物质编码
                    PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
                    String plCode = pageFlowMetadata.getMeta().getCode();
                    String plName = pageFlowMetadata.getMeta().getName();
                    //修改业务逻辑流的belong
                    pageFlowMetadata.getReference().setBelong(sceneUnitCode);
                    //重新写入文件
                    FileUtil.writeString(pageFlowMetadata, file.toPath());
                    //将逻辑流加入OML
                    OmlUtil.add(rootPath, projectName, plCode, plName, sceneUnitCode);
                    //移动文件,覆盖操作
                    FileUtil.move(file.toPath(), unit, true);
                    pageFlows.add(fileName.replace(ProjectConstants.SUFFIX_PFLO_INFO, ""));
                }
            }
            Path page = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, pageCode + ProjectConstants.SUFFIX_PAGE_INFO);
            //组装页面文件中的构建信息
            buildPageComponent(page, pageComponentTemp, pageComponentCode, pageFlows);
            return Restful.builder().msg("下载成功").data(pageFlows).build();
        } catch (Exception e) {
            throw new DownloadException("导入页面构件中的页面逻辑流失败", e);
        } finally {
            //清空tmp目录
            FileUtil.clean(tmpZip.getParentFile());
        }
    }

    /**
     * 组装页面文件中的构建信息
     */
    private void buildPageComponent(Path pagePath, String pageComponentTemp, String pageComponentCode, List<String> pageFlows) {
        pageComponentCode = pageComponentCode.substring(0, pageComponentCode.indexOf("_"));
        Path pageComponentFile = Paths.get(pageComponentTemp, pageComponentCode + ProjectConstants.SUFFIX_PCOM_INFO);
        PageComponentsTreeMetadata component = FileUtil.readJsonToBean(pageComponentFile, PageComponentsTreeMetadata.class);
        String componentName = component.getComponentName();
        //组装构件元数据
        PageCompMetadata.Meta meta = new PageCompMetadata.Meta();
        meta.setName(componentName);
        meta.setCode(pageComponentCode);
        long dateTime = new Date().getTime();
        meta.setUpdateTime(dateTime);
        meta.setCreateTime(dateTime);
        meta.setVersion("1.0.0");
        //组装页面组件与逻辑流的引用关系
        PageCompMetadata.Reference reference = new PageCompMetadata.Reference();
        reference.setPageFlow(pageFlows);
        //组装构件
        PageCompMetadata pageCompMetadata = new PageCompMetadata();
        pageCompMetadata.setMeta(meta);
        pageCompMetadata.setReference(reference);
        //将下载的页面逻辑流加入到页面的引用关系里
        PageMetadata pageMetadata = FileUtil.readJsonToBean(pagePath, PageMetadata.class);
        List<PageCompMetadata> pageCompMetadataList = pageMetadata.getComponent();
        Optional.ofNullable(pageCompMetadataList).orElse(new ArrayList<>()).add(pageCompMetadata);
        pageMetadata.setComponent(pageCompMetadataList);
        //回写页面文件内容
        FileUtil.writeString(pageMetadata, pagePath);
    }

}
