package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DownloadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.vo.UpdCodeVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.PageComponentService;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;

@Service
public class PageComponentServiceImpl implements PageComponentService {

    private final BaseSourceApi baseSourceApi;
    private final GlobalProperties globalProperties;
    private final String rootPath;
    private final MaterialCodeStrategy materialCodeStrategy;

    public PageComponentServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH)String rootPath, BaseSourceApi baseSourceApi, GlobalProperties globalProperties, @Qualifier(ProjectConstants.PAGE_FLOW) MaterialCodeStrategy materialCodeStrategy) {
        this.globalProperties = globalProperties;
        this.baseSourceApi = baseSourceApi;
        this.rootPath = rootPath;
        this.materialCodeStrategy = materialCodeStrategy;

    }

    @Override
    public Restful upload(PageComponentDto pageComponentDto) {
    	return null;
//        String projectName = pageComponentDto.getProjectName();
//        String pageCode = pageComponentDto.getPageCode();
//        String code = pageComponentDto.getCode();
//        String name = pageComponentDto.getName();
//        pageComponentDto.getComponent().setProjectName(projectName);
//        List<String> pageFlows = pageComponentDto.getPageFlows();
//        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
//        String sceneUnitCode = metadata.getReference().get(pageCode).getBelong();
//        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
//        String domainCode = getDomainCode(pageComponentDto, sceneCode);
//        String sceneUnit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode).toString();
//        File temp = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile();
//        try {
//            //创建临时目录
//            temp.mkdir();
//            Path component = Paths.get(temp.getAbsolutePath(), code + Constants.SUFFIX_PCOM_INFO);
//            PageCombineComponentMetadata pageCombineComponentMetadata = new PageCombineComponentMetadata();
//            //组装元数据
//            BaseCompMetadata.Meta meta = new BaseCompMetadata.Meta();
//            meta.setCode(code);
//            meta.setName(name);
//            meta.setIcon(pageComponentDto.getImg());
//            long now = System.currentTimeMillis();
//            meta.setCreateTime(now);
//            meta.setUpdateTime(now);
//            //组装关系
//            BaseMetadata.Reference reference = new BaseMetadata.Reference();
//            reference.setBelong(domainCode);
//            //组装资源
//            PageCombineComponentMetadata.Source source = new PageCombineComponentMetadata.Source();
//            source.setPageComponentsMetadata(pageComponentDto.getComponent());
//            pageCombineComponentMetadata.setMeta(meta);
//            pageCombineComponentMetadata.setReference(reference);
//            pageCombineComponentMetadata.setSource(source);
//            //将构件内容写入文件
//            FileUtil.writeString(pageCombineComponentMetadata, component);
//            //复制页面逻辑流文件
//            for (String pageFlow : pageFlows) {
//                File file = Paths.get(sceneUnit, pageFlow + Constants.SUFFIX_PFLO_INFO).toFile();
//                if (file.exists()) {
//                    FileUtil.copy(file.toPath(), temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
//                    Path copyFile = Paths.get(temp.getAbsolutePath(), pageFlow + Constants.SUFFIX_PFLO_INFO);
//                    PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(copyFile, PageFlowMetadata.class);
//                    pageFlowMetadata.getReference().setBelong(code);
//                    FileUtil.writeString(pageFlowMetadata, copyFile);
//                }
//            }
//            //处理实现上传的组件图片
//            String storePath = globalProperties.getFileServer().getStorePath(ProjectConstants.ICON_UPLOAD);
//            Path img = Paths.get(storePath, pageComponentDto.getImg());
//            FileUtil.move(img, temp.toPath(), true);
//            //压缩
//            File zip = ZipUtil.zip(temp);
//            ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
//            resourceUploadDto.setType(pageComponentDto.getType());
//            resourceUploadDto.setFile(zip);
//            resourceUploadDto.setName(name);
//            ResponseEntity<Restful> baseSourceResponseResponse = baseSourceApi.uploadResource(resourceUploadDto);
//            Restful baseSourceResponse = baseSourceResponseResponse.getBody();
//            if (baseSourceResponse.getCode() == Restful.CODE_OK) {
//                return Restful.builder().msg("上传成功").build();
//            } else {
//                throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSON.toJSONString(baseSourceResponse) + "]");
//            }
//        } catch (Exception e) {
//            throw new UploadException("上传失败", e);
//        } finally {
//            //清空tmp目录
//            FileUtil.clean(temp.getParentFile());
//        }
    }


    @Override
    public Restful find() {
        ResponseEntity<Restful<List<PageComponentVo>>> response = baseSourceApi.findPageComponent();
        Restful<List<PageComponentVo>> componentDto = response.getBody();
        return Restful.builder().msg(componentDto.getMsg()).data(componentDto.getData()).build();
    }

    @Override
    public Restful download(String projectName, String pageCode, String id) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
        String sceneUnitCode = metadata.getReference().get(pageCode).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File tmpZip = null;
        try {
            Resource resource = baseSourceApi.downloadFile(id);
            if (resource != null && resource.exists()) {
                try (InputStream inputStream = resource.getInputStream()) {
                    String fileName = resource.getFilename();
                    tmpZip = Paths.get(frontWork, frontName, ProjectConstants.TMP_DIR, fileName).toFile();
                    FileUtil.writeFromStream(inputStream, tmpZip);
                } catch (IOException e) {
                    throw new DownloadException("从基础资源库下载业务组件失败", e);
                }
            } else {
                throw new DownloadException("从基础资源库下载业务组件失败,下载内容为null");
            }
            File unzipFile = ZipUtil.unzip(tmpZip);
            String pageComponentTemp = unzipFile.getAbsolutePath();
            File[] files = FileUtil.ls(pageComponentTemp);
            List<UpdCodeVo> pageFlows = new ArrayList<>();
            for (File file : files) {
                String fileName = file.getName();
                if (fileName.endsWith(Constants.SUFFIX_PFLO_INFO)) {
                    //获取文件内的物质编码
                    PageFlowMetadata pageFlowMetadata = updateInfo(file, sceneUnitCode);
                    String flCode = pageFlowMetadata.getMeta().getCode();
                    String flName = pageFlowMetadata.getMeta().getName();
                    //将逻辑流加入OML
                    OmlUtil.add(frontWork, frontName, flCode, flName, sceneUnitCode);
                    Path flFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER,
                            sceneCode, sceneUnitCode, flCode + Constants.SUFFIX_PFLO_INFO);
                    FileUtil.writeString(pageFlowMetadata, flFile);
                    UpdCodeVo updCodeVo = new UpdCodeVo();
                    updCodeVo.setNewCode(flCode);
                    updCodeVo.setOldCode(fileName.replace(Constants.SUFFIX_PFLO_INFO, ""));
                    pageFlows.add(updCodeVo);
                }
            }
            Path page = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, pageCode + Constants.SUFFIX_PAGE_INFO);
            //组装页面文件中的构建信息
            List<String> newFlowCode = pageFlows.stream().map(UpdCodeVo::getNewCode).toList();
            buildPageComponent(page, pageComponentTemp, unzipFile.getName(), newFlowCode);
            return Restful.builder().msg("下载成功").data(pageFlows).build();
        } catch (Exception e) {
            throw new DownloadException("导入页面构件中的页面逻辑流失败", e);
        } finally {
            //清空tmp目录
            FileUtil.clean(tmpZip.getParentFile());
        }
    }

    private PageFlowMetadata updateInfo(File file, String sceneUnitCode) {
        PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
        //获取新的物质编码
        String newCode = materialCodeStrategy.getCode();
        pageFlowMetadata.getMeta().setCode(newCode);
        //修改业务逻辑流的belong
        pageFlowMetadata.getReference().setBelong(sceneUnitCode);
        return pageFlowMetadata;
    }

    /**
     * 组装页面文件中的构建信息
     */
    private void buildPageComponent(Path pagePath, String pageComponentTemp, String pageComponentCode, List<String> pageFlows) {
//        Path pageComponentFile = Paths.get(pageComponentTemp, pageComponentCode + Constants.SUFFIX_PCOM_INFO);
//        PageCombineComponentMetadata component = FileUtil.readJsonToBean(pageComponentFile, PageCombineComponentMetadata.class);
//        //组装构件元数据
//        PageCompMetadata.Meta meta = new PageCompMetadata.Meta();
//        meta.setCode(component.getMeta().getCode());
//        meta.setName(component.getMeta().getName());
//        long dateTime = new Date().getTime();
//        meta.setUpdateTime(dateTime);
//        meta.setCreateTime(dateTime);
//        meta.setVersion("1.0.0");
//        //组装页面组件与逻辑流的引用关系
//        PageCompMetadata.Reference reference = new PageCompMetadata.Reference();
//        reference.setPageFlow(pageFlows);
//        //组装构件
//        PageCompMetadata pageCompMetadata = new PageCompMetadata();
//        pageCompMetadata.setMeta(meta);
//        pageCompMetadata.setReference(reference);
//        //将下载的页面逻辑流加入到页面的引用关系里
//        PageMetadata pageMetadata = FileUtil.readJsonToBean(pagePath, PageMetadata.class);
//        List<PageCompMetadata> pageCompMetadataList = pageMetadata.getComponent();
//        Optional.ofNullable(pageCompMetadataList).orElse(new ArrayList<>()).add(pageCompMetadata);
//        pageMetadata.setComponent(pageCompMetadataList);
//        //回写页面文件内容
//        FileUtil.writeString(pageMetadata, pagePath);
    }

    private String getDomainCode(PageComponentDto pageComponentDto, String sceneCode) {
        String domainCode = pageComponentDto.getDomainCode();
        if (StrUtil.isEmpty(domainCode)) {
            String frontWork = PathFactory.getProjectWorkPath(rootPath, pageComponentDto.getProjectName());
            String frontName = StringFactory.getProjectFrontName(pageComponentDto.getProjectName());
            domainCode = OmlUtil.getDomain(frontWork, frontName, sceneCode);
        }
        return domainCode;
    }

}
