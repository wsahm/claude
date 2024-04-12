package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionGroupPermissionDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;
import com.sunsheen.mom.generate.service.PageService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.FileUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.TransformUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class PageServiceImpl implements PageService {

    private final IamApi iamApi;

    private final CompileStrategy<PageMetadata> compileStrategy;

    private final MaterialCodeStrategy pageCodeStrategy;

    private final MaterialCodeStrategy pageFlowCodeStrategy;

    private final String rootPath;

    public PageServiceImpl(String rootPath, IamApi iamApi, @Qualifier(ProjectConstants.PAGE) MaterialCodeStrategy pageCodeStrategy, @Qualifier(ProjectConstants.SUFFIX_PAGE_INFO) CompileStrategy<PageMetadata> compileStrategy, @Qualifier(ProjectConstants.PAGE_FLOW) MaterialCodeStrategy pageFlowCodeStrategy) {
        this.rootPath = rootPath;
        this.iamApi = iamApi;
        this.compileStrategy = compileStrategy;
        this.pageCodeStrategy = pageCodeStrategy;
        this.pageFlowCodeStrategy = pageFlowCodeStrategy;
    }

    @Override
    public Restful get(String projectName, String code) {
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        PageMetadata pageMetadata = JSON.parseObject(text, PageMetadata.class);
        //页面逻辑流内容转换到页面上
        List<PageComponentsTreeMetadata> sourceTree = pageMetadata.getSource().getComponentsTree();
        List<PageCompMetadata> pageCompMetadata = Optional.ofNullable(pageMetadata.getComponent()).orElse(new ArrayList<>());
        TransformUtil.pageFlowJsMethodTransform(file.getParent(), sourceTree, pageCompMetadata);
        PageDto.PageContentDto page = BeanUtil.copyProperties(pageMetadata.getSource(), PageDto.PageContentDto.class);
        page.setOriginal(Optional.ofNullable(pageMetadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
        return Restful.builder().msg("页面[" + code + "]读取成功").data(page).build();
    }

    @Override
    public Restful getSystem(String projectName, String code) {
        PageMetadata pageMetadata = com.sunsheen.mom.generate.utils.FileUtil.readJsonToBean(Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, code), PageMetadata.class);
        return Restful.builder().data(pageMetadata).msg("页面[" + code + "]获取成功").build();
    }

    @Override
    public Restful create(AddDto addDto) {
        String projectName = addDto.getProjectName();
        String code = addDto.getCode();
        String name = addDto.getName();
        // 创建场景文件夹和文件
        OmlMetadata.Reference ref = OmlUtil.get(rootPath, projectName, addDto.getParentCode());
        File file = ProjectUtil.createFile(rootPath, projectName, ref.getBelong(), addDto.getParentCode(), code + ProjectConstants.SUFFIX_PAGE_INFO);
        // 将场景信息文件写入到.page.info文件内
        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
        long dateTime = DateUtil.current();
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        PageMetadata.Reference reference = new PageMetadata.Reference();
        reference.setBelong(addDto.getParentCode());
        PageMetadata pageMetadata = new PageMetadata();
        pageMetadata.setMeta(meta);
        pageMetadata.setReference(reference);
        pageMetadata.setSource(new PageMetadata.Source());
        pageMetadata.getSource().setOriginal(OriginalEnums.create.name());
        FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
        // 写入.oml文件
        OmlUtil.add(rootPath, projectName, code, name, addDto.getParentCode());
        // 将页面信息地址添加到IAM里面
        addIamPermission(projectName, code, name);
        // 添加页面与场景关联关系
        addIamPermissionPermissionGroup(projectName, code);
        return Restful.builder().msg("页面新建[" + name + "]成功").build();
    }

    @Override
    public Restful save(PageDto pageSaveDto) {
        String projectName = pageSaveDto.getProjectName();
        String code = pageSaveDto.getCode();
        PageDto.PageContentDto pageContentDto = pageSaveDto.getPageDto();
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        PageMetadata pageMetadata = JSON.parseObject(text, PageMetadata.class);
        PageMetadata.Source source = BeanUtil.copyProperties(pageContentDto, PageMetadata.Source.class);
        // 存储源数据
        pageMetadata.setSource(source);
        // 存储页面构件信息
        PageMetadata pm = compileStrategy.analyzeCompMetadata(JSON.toJSONString(source.getComponentsTree()));
        List<PageCompMetadata> pageCompMetadata = pm.getComponent();
        pageMetadata.setComponent(pageCompMetadata);
        // 将关系映射文件写入写入oml文件
        Set<String> pageFlow = new HashSet<>();
        Set<String> service = new HashSet<>();
        for (PageCompMetadata pcm : pageCompMetadata) {
            pageFlow.addAll(Optional.ofNullable(pcm.getReference().getPageFlow()).orElse(new ArrayList<>()));
            service.addAll(Optional.ofNullable(pcm.getReference().getService()).orElse(new ArrayList<>()));
        }
        OmlUtil.updReferenceByPageAndPageFlow(rootPath, projectName, code, pageFlow, service);
        // 写入文件
        FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("页面[" + code + "]保存成功").build();
    }

    @Override
    public Restful copy(PageDto pageDto) {
        String projectName = pageDto.getProjectName();
        String code = pageDto.getCode();
        String sourcePageUnitCode = OmlUtil.findBelong(rootPath, projectName, code);
        String sourcePageSceneCode = OmlUtil.findBelong(rootPath, projectName, sourcePageUnitCode);
        PageDto.CopyTarget copyTarget = pageDto.getCopyTarget();
        String sceneCode = copyTarget.getSceneCode();
        String unitCode = copyTarget.getUnitCode();
        Path sourcePage = Paths.get(projectName, ProjectConstants.BIZ_PARENT_FOLDER, sourcePageSceneCode, sourcePageUnitCode, code + ProjectConstants.SUFFIX_PAGE_INFO);
        String targetCode = pageCodeStrategy.getCode();
        Path targetPage = Paths.get(projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, unitCode, targetCode + ProjectConstants.SUFFIX_PAGE_INFO);
        try {
            targetPage.toFile().createNewFile();
            //复制页面
            FileUtil.copy(sourcePage, targetPage);
        } catch (IOException e) {
            e.printStackTrace();
        }
        //复制完成后,修改元数据
        PageMetadata pageMetadata = FileUtil.readJsonToBean(targetPage, PageMetadata.class);
        pageMetadata.getMeta().setCode(targetCode);
        pageMetadata.getMeta().setName(pageMetadata.getMeta().getName() + "_副本");
        //通过场景和场景单元判断是否在同一个场景单元下,如果不在同一个场景下,就需要复制页面关联的页面逻辑流
        if (!sourcePageUnitCode.equals(unitCode) || !sourcePageSceneCode.equals(sceneCode)) {
            //复制页面关联的页面逻辑流
            List<PageCompMetadata> pageCompMetadata = pageMetadata.getComponent();
            for (PageCompMetadata pcm : pageCompMetadata) {
                List<String> pageFlows = pcm.getReference().getPageFlow();
                List<String> newPageFlows = copyPageFlow(rootPath, projectName, sourcePage.getParent().toString(), targetPage.getParent().toString(), pageFlows);
                pcm.getReference().setPageFlow(newPageFlows);
            }
        }
        //写入文件
        FileUtil.writeString(pageMetadata, targetPage);
        //写入oml文件
        OmlUtil.add(rootPath, projectName, targetCode, pageMetadata.getMeta().getName(), unitCode);
        return Restful.builder().msg("复制成功").build();
    }

    @Override
    public Restful saveSystem(PageDto pageSaveDto) {
        String projectName = pageSaveDto.getProjectName();
        String code = pageSaveDto.getCode();
        PageDto.PageContentDto pageDto = pageSaveDto.getPageDto();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, code).toFile();
        PageMetadata pageMetadata = com.sunsheen.mom.generate.utils.FileUtil.readJsonToBean(file, PageMetadata.class);
        PageMetadata.Source source = BeanUtil.copyProperties(pageDto, PageMetadata.Source.class);
        // 存储源数据
        pageMetadata.setSource(source);
        // 写入文件
        FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("页面[" + code + "]保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
        // 删文件
        FileUtil.del(file);
        // 删除.oml文件内容
        OmlUtil.delete(rootPath, projectName, code);
        // 删除iam权限
        delIamPermission(code);
        return Restful.builder().msg("页面[" + code + "]删除成功").build();
    }

    /**
     * 复制页面逻辑流
     *
     * @return
     */
    private List<String> copyPageFlow(String rootPath, String projectName, String sourceParentPath, String targetParentPath, List<String> flow) {
        if (CollUtil.isEmpty(flow)) {
            return new ArrayList<>();
        }
        List<String> newFlowCode = new ArrayList<>();
        for (String s : flow) {
            Path sourcePageFlow = Paths.get(sourceParentPath, s + ProjectConstants.SUFFIX_PFLO_INFO);
            String newPageFlowCode = pageFlowCodeStrategy.getCode();
            Path targetPageFlow = Paths.get(targetParentPath, newPageFlowCode + ProjectConstants.SUFFIX_PFLO_INFO);
            try {
                targetPageFlow.toFile().createNewFile();
                FileUtil.copy(sourcePageFlow, targetPageFlow);
            } catch (IOException e) {
                e.printStackTrace();
            }
            PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(targetPageFlow, PageFlowMetadata.class);
            pageFlowMetadata.getMeta().setCode(newPageFlowCode);
            pageFlowMetadata.getMeta().setName(pageFlowMetadata.getMeta().getName() + "_副本");
            List<String> pageFlows = pageFlowMetadata.getSource().getPageFlows();
            pageFlowMetadata.getSource().setPageFlows(copyPageFlow(rootPath, projectName, sourceParentPath, targetParentPath, pageFlows));
            //更新数据,并写入文件
            FileUtil.writeString(pageFlowMetadata, targetPageFlow);
            //写入关系到oml;
            List<PageFlowCompMetadata> pageFlowCompMetadataList = pageFlowMetadata.getComponent();
            Set<String> service = new HashSet<>();
            for (PageFlowCompMetadata plcm : pageFlowCompMetadataList) {
                service.addAll(plcm.getReference().getService());
            }
            //将逻辑流加入oml内
            OmlUtil.add(rootPath, projectName, newPageFlowCode, pageFlowMetadata.getMeta().getName(), targetPageFlow.getParent().toFile().getName(), OriginalEnums.create.name(), pageFlowMetadata.getSource().getPageFlows(), new ArrayList<>(service));
            newFlowCode.add(newPageFlowCode);
        }
        return newFlowCode;
    }

    private void addIamPermission(String projectName, String pageCode, String pageName) {
        PermissionsDto permissionsDto = new PermissionsDto();
        permissionsDto.setCode(projectName);
        List<PermissionsDto.Permission> list = new ArrayList<>();
        PermissionsDto.Permission permission = new PermissionsDto.Permission();
        permission.setCode(pageCode);
        permission.setName(pageName);
        permission.setResource(pageCode);
        list.add(permission);
        permissionsDto.setPermissions(list);
        iamApi.addPermissions(permissionsDto);
    }

    private void addIamPermissionPermissionGroup(String projectName, String pageCode) {
        PermissionGroupPermissionDto permissionGroupPermissionDto = new PermissionGroupPermissionDto();
        permissionGroupPermissionDto.setCode(projectName);
        permissionGroupPermissionDto.setPermissionCode(pageCode);
        String sceneBelong = "";
        // 计算页面顶级场景
        OmlMetadata omlMeta = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> omlMetadata = omlMeta.getReference();

        for (Map.Entry<String, OmlMetadata.Reference> entry : omlMetadata.entrySet()) {
            String code = entry.getKey();
            if (!code.equals(pageCode)) {
                continue;
            }
            // 页面肯定在场景单元下，不管他了
            OmlMetadata.Reference pageReference = entry.getValue();
            String pageBelong = pageReference.getBelong();
            // 场景单元肯定在场景下，不用校验
            OmlMetadata.Reference sceneUnitReference = OmlUtil.readOmlReferenceByCode(omlMeta, pageBelong);
            // OmlUtil.get(rootPath, projectName, pageBelong);
            // 子场景也无所谓
            OmlMetadata.Reference sceneReference = OmlUtil.readOmlReferenceByCode(omlMeta, sceneUnitReference.getBelong());
            // OmlUtil.get(rootPath, projectName, sceneUnitReference.getBelong());

            // 获取页面的顶级场景
            sceneBelong = sceneReference.getBelong();
//            if (sceneBelong.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
//                sceneBelong = sceneReference.getCode();
//                break;
//            }
            // 直到scenebelong为子域
            while (!sceneBelong.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
                sceneReference = OmlUtil.readOmlReferenceByCode(omlMeta, sceneBelong);
                // OmlUtil.get(rootPath, projectName, sceneBelong);
                sceneBelong = sceneReference.getBelong();
            }
            sceneBelong = sceneReference.getCode();
            break;
        }
        if (CharSequenceUtil.isEmpty(sceneBelong)) {
            return;
        }
        permissionGroupPermissionDto.setPermissionGroupCode(sceneBelong);
        iamApi.addPermissionGroupPermission(permissionGroupPermissionDto);
    }

    private void delIamPermission(String code) {
        iamApi.delPermissions(code);
    }

}
