package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;

import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.pojo.dto.BaseSourceDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.CopyTargetDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.PageFlowDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.service.PageFlowService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;

@Slf4j
@Service
public class PageFlowServiceImpl implements PageFlowService {

	private final String rootPath;

	private final CompileStrategy<PageFlowMetadata> compileStrategy;

	private final MaterialCodeStrategy pageFlowCodeStrategy;

	private final BaseSourceApi baseSourceApi;


	public PageFlowServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath,
                               @Qualifier(Constants.SUFFIX_PFLO_INFO) CompileStrategy<PageFlowMetadata> compileStrategy,
                               @Qualifier(ProjectConstants.PAGE_FLOW) MaterialCodeStrategy pageFlowCodeStrategy, BaseSourceApi baseSourceApi) {
		this.compileStrategy = compileStrategy;
		this.pageFlowCodeStrategy = pageFlowCodeStrategy;
		this.rootPath = rootPath;
        this.baseSourceApi = baseSourceApi;
    }

	@Override
	public Restful find(String projectName) {
		OmlMetadata metadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName));
		Map<String, Reference> referenceMap = metadata.getReference();
		List<Reference> res = new ArrayList<>();
		for (String key : referenceMap.keySet()) {
			if (key.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
				res.add(referenceMap.get(key));
			}
		}
		return Restful.builder().data(res).build();
	}

	@Override
	public Restful getByPageCode(String projectName, String pageCode) {
		Map<String, Reference> referenceMap = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName)).getReference();
		List<Reference> res = referenceMap.values().stream()
				.filter(item -> item.getCode().startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)
						&& item.getBelong().equals(pageCode))
				.toList();
		return Restful.okWithData(res);
	}

	@Override
	public Restful search(String projectName, String keyword) {
		Map<String, Reference> referenceMap = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName)).getReference();
		List<Reference> res = referenceMap.values().stream().filter(item -> {
			if (!item.getCode().startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
				return false;
			}
			return item.getName().contains(keyword) || item.getCode().contains(keyword);
		}).toList();
		return Restful.okWithData(res);
	}

    @Override
    public Restful copyBaseSource(String projectName, String pageFlowId, String parentCode) {
        // 校验父级是否是页面
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        Reference reference = omlMetadata.getReference().get(parentCode);
        if (Objects.isNull(reference) || !reference.getCode().startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
            return Restful.error("父级页面不存在", null);
        }
        Reference unitRef = omlMetadata.getReference().get(reference.getBelong());
        if (Objects.isNull(unitRef)) {
            return Restful.error("父级页面[" + parentCode + "]所在的场景单元不存在", null);
        }
        Restful<BaseSourceDto> restful = baseSourceApi.findResourceSummary(pageFlowId);
        if (!restful.isSuccess()) {
            return Restful.error(restful.getMsg(), null);
        }
        BaseSourceDto data = restful.getData();
        if (!"pageFlowComponent".equals(data.getBucket())) {
            return Restful.error("资源[" + pageFlowId + "]不是页面逻辑流构件", null);
        }
        // 生成页面逻辑流的物质编码
        String code = pageFlowCodeStrategy.getCode();
        // 从基础资源库中下载对应的页面
        Resource resource = baseSourceApi.downloadFile(pageFlowId);
        if (Objects.isNull(resource) || !resource.exists()) {
            return Restful.error("基础资源[" + pageFlowId + "]不存在", null);
        }
        // 记录引用关系
        List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
        String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, parentCode) + resource.getFilename();
        try {
            // 从输出流中获取到文件信息
            ZipUtil.unzip(resource.getInputStream(), new File(tmpPath), StandardCharsets.UTF_8);
            // 取第一个文件
            File file = Paths.get(tmpPath, data.getCode() + Constants.SUFFIX_PFLO_INFO).toFile();
            if (!file.exists()) {
                return Restful.error("基础资源[" + pageFlowId + "]不存在", null);
            }
            PageFlowMetadata metadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
            Map<String, String> oldNewCodeMap = new HashMap<>();

            List<PageMetadata.Script> scripts = new ArrayList<>();
            for (File page : FileUtil.ls(tmpPath)) {
                if (page.isFile() && page.getName().startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
                    PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(page, PageFlowMetadata.class);
                    String functionName = pageFlowMetadata.getMeta().getCode().replace(".", "_");
                    scripts.add(new PageMetadata.Script(functionName, pageFlowMetadata.getMeta().getCode()));
                }
                if (page.isFile() || !page.getName().startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                    continue;
                }
                String pageCode = page.getName();
                ProjectUtil.copyTmpToPage(projectName, pageCode, rootPath, unitRef.getCode(), page.getAbsolutePath(), oldNewCodeMap);
            }
            ProjectUtil.copyTmpToPageFlow(scripts, rootPath, projectName, parentCode, unitRef.getCode(), tmpPath, oldNewCodeMap);

            // 扫描本次下载的资源替换其中旧的code
            ProjectUtil.replaceResourceCode(rootPath, projectName, oldNewCodeMap);
            // 设置引用关系
            ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder()
                    .refCode(oldNewCodeMap.get(metadata.getMeta().getCode()))
                    .resourceCode(metadata.getMeta().getCode())
                    .resourceVersion(metadata.getReference().getBaseResourceVersion()).build();
            refItems.add(refItem);
        }catch (Exception e) {
            log.error("复制基础资源失败", e);
            return Restful.error("基础资源[" + pageFlowId + "]下载失败", null);
        }finally {
            FileUtil.del(new File(tmpPath).getParent());
        }
        // 增加工程引用该页面的记录
        try{
            baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
        }catch (Exception e) {
            log.error("增加工程引用[{}]页面逻辑流的记录失败", pageFlowId, e);
        }
        return Restful.ok("复制成功", code);
    }

    @Override
    public Restful uploadBaseSource(String projectName, String code) {
        if (!code.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
            throw new UploadException("[" + code + "]此页面逻辑流不存在");
        }
        File temp = FileUtil.mkdir(Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile());
        OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName));
        Reference reference = omlMetadata.getReference().get(code);
        if (Objects.isNull(reference)) {
            throw new UploadException("[" + code + "]此页面逻辑流不存在");
        }
        // 所在页面
        Reference pageRef = omlMetadata.getReference().get(reference.getBelong());
        if (Objects.isNull(pageRef)) {
            throw new UploadException("[" + code + "]此页面逻辑流所在页面不存在");
        }
        // 获取逻辑流信息
        String infoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, reference.getBelong(), code, pageRef.getBelong());
        if (!FileUtil.exist(infoPath)) {
            throw new UploadException("[" + code + "]此页面逻辑流不存在");
        }
        PageFlowMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), PageFlowMetadata.class);
        try {
            // 压缩页面逻辑流文件
            File zip = zipFile(temp, projectName, code, reference, pageRef);
            // 组装资源上传信息
            ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
            resourceUploadDto.setType("pageFlowSystemComponent");
            resourceUploadDto.setFile(zip);
            resourceUploadDto.setName(metadata.getMeta().getName());
            // 上传
            ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
            Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
            if (baseSourceResponse.getCode() != Restful.CODE_OK) {
                throw new UploadException("页面逻辑流失败;错误信息[" + baseSourceResponse.getData() + "]");
            }
        } finally {
            // 清空tmp目录
            FileUtil.clean(temp.getParentFile());
        }
        // 增加工程引用该页面的记录
        ProjectUtil.projectReferenceRecord(baseSourceApi, projectName, code, code);

        return Restful.ok("上传成功");
    }

    @Override
    public Restful findBaseSource() {
        ResponseEntity<Restful<?>> response = baseSourceApi.findAllPageFlowComponent();
        return response.getBody();
    }

	@Override
	public Restful getBaseSourceTree() {
		return baseSourceApi.findPageFlowTree();
	}

	private File zipFile(File temp, String projectName, String code, Reference reference, Reference pageRef) {
        Set<String> codeSet = new CopyOnWriteArraySet<>();
        OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName));
        // 拿场景单元的元数据
        String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, pageRef.getBelong());
        if (!FileUtil.exist(unitInfoPath)) {
            throw new UploadException("[" + code + "]此页面逻辑流所在场景单元不存在");
        }
        SceneUnitMetadata unitMetadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
        // 拿场景元数据
        String sceneInfoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, unitMetadata.getReference().getBelong());
        if (!FileUtil.exist(sceneInfoPath)) {
            throw new UploadException("[" + code + "]此页面逻辑流所在场景不存在");
        }
        SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(sceneInfoPath), SceneMetadata.class);
        // 获取所属域
        String mainBizDomain = unitMetadata.getReference().getMainBizDomain();
        if (StrUtil.isBlank(mainBizDomain)) {
            mainBizDomain = sceneMetadata.getReference().getMainBizDomain();
        }
        String mainBizDomainType = unitMetadata.getReference().getMainBizDomainType();
        if (StrUtil.isBlank(mainBizDomainType)) {
            mainBizDomainType = sceneMetadata.getReference().getMainBizDomainType();
        }
        //copy改页面逻辑流
        ProjectUtil.copyPageFlowToTmp(omlMetadata, code, reference.getBelong(), rootPath, projectName,
                temp.getAbsolutePath(), mainBizDomain, mainBizDomainType, codeSet);
        // copy页面逻辑流中引用的页面和逻辑流
        ProjectUtil.copyPageFlowPageRef(rootPath, projectName, pageRef.getBelong(), temp, codeSet, mainBizDomain, mainBizDomainType);
        ProjectUtil.copyPageFlowRef(rootPath, projectName, pageRef.getBelong(), temp, codeSet, mainBizDomain, mainBizDomainType);
        return ZipUtil.zip(temp);
    }

    @Override
	public Restful get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
        Reference reference = metadata.getReference().get(code);
        String pageCode = reference.getBelong();
		String unitCode = OmlUtil.findBelong(frontWork, frontName, pageCode);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, unitCode, pageCode,
				code + Constants.SUFFIX_PFLO_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此页面逻辑流不存在").data(code).build();
		}
		PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
		PageFlowMetadata.Source pageFlowDto = pageFlowMetadata.getSource();
		return Restful.builder().msg("页面逻辑流[" + code + "]查询成功").data(pageFlowDto).build();
	}

	@Override
	public Restful create(AddDto addDto) {
		String projectName = addDto.getProjectName();
		String code = addDto.getCode();
		String name = addDto.getName();
		String parentCode = addDto.getParentCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		String unitCode = OmlUtil.findBelong(frontWork, frontName, parentCode);
		// TODO 先写死
		File file = FileUtil.touch(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, unitCode,
				parentCode, code + Constants.SUFFIX_PFLO_INFO).toFile());
		PageFlowMetadata.Meta meta = BeanUtil.copyProperties(addDto, PageFlowMetadata.Meta.class);
		long dateTime = System.currentTimeMillis();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
        PageFlowMetadata.Reference reference = new PageFlowMetadata.Reference();
		reference.setBelong(addDto.getParentCode());
		PageFlowMetadata flowMetadata = new PageFlowMetadata();
		flowMetadata.setMeta(meta);
		flowMetadata.setReference(reference);
		flowMetadata.setSource(new PageFlowMetadata.Source());
		flowMetadata.getSource().setOriginal(OriginalEnums.create.name());
		FileUtil.writeString(flowMetadata, file);
		OmlUtil.add(frontWork, frontName, code, name, parentCode);
		// 将页面逻辑流写到场景单元的结构图中
		ProjectUtil.addSceneUnitPageFlowNode(rootPath, projectName, addDto, unitCode);
//        //创建场景文件夹和文件
//        OmlMetadata.Reference ref = OmlUtil.get(rootPath, projectName, addDto.getParentCode());
//        File file = ProjectUtil.createFile(rootPath, projectName, ref.getBelong(), addDto.getParentCode(), code + Constants.SUFFIX_PFLO_INFO);
//        //将场景信息文件写入到.page.info文件内
//        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
//        long dateTime = DateUtil.current();
//        meta.setVersion("1.0");
//        meta.setCreateTime(dateTime);
//        meta.setUpdateTime(dateTime);
//        BaseMetadata.Reference reference = new BaseMetadata.Reference();
//        reference.setBelong(addDto.getParentCode());
//        PageFlowMetadata pl = new PageFlowMetadata();
//        pl.setMeta(meta);
//        pl.setReference(reference);
//        pl.setSource(new PageFlowMetadata.Source());
//        pl.getSource().setOriginal(OriginalEnums.create.name());
//        JsMethodMetadata jsMethodMetadata = new JsMethodMetadata();
//        String function = "function " + code.replace(".", "_") + "() {\n       \n      }";
//        jsMethodMetadata.setSource(function);
//        jsMethodMetadata.setValue(function);
//        pl.getSource().setJsMethod(jsMethodMetadata);
//        FileUtil.writeString(JSON.toJSONString(pl), file, CharsetUtil.CHARSET_UTF_8);
//        //写入.oml文件
//        OmlUtil.add(rootPath, projectName, code, name, addDto.getParentCode());
		return Restful.builder().msg("页面逻辑流新建[" + name + "]成功").data(addDto.getCode()).build();
	}

	@Override
	public Restful save(PageFlowDto pageFlowDto) {
		String projectName = pageFlowDto.getProjectName();
		String code = pageFlowDto.getCode();

		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		PageFlowMetadata.Source pageFlowContentDto = pageFlowDto.getPageFlowDto();
		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String pageCode = metadata.getReference().get(code).getBelong();
		String unitCode = OmlUtil.findBelong(frontWork, frontName, pageCode);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, unitCode, pageCode,
				code + Constants.SUFFIX_PFLO_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此页面逻辑流不存在").data(code).build();
		}
		PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
		String newName = pageFlowDto.getName();
		String oldName = pageFlowMetadata.getMeta().getName();
		if (StrUtil.isNotEmpty(newName)) {
			pageFlowMetadata.getMeta().setName(newName);
		}
		long now = System.currentTimeMillis();
		pageFlowMetadata.getMeta().setUpdateTime(now);
		pageFlowMetadata.setSource(pageFlowContentDto);

		FileUtil.writeString(pageFlowMetadata, file);
		if (StrUtil.isNotEmpty(newName) && !oldName.equals(newName)) {
			OmlUtil.rename(frontWork, frontName, code, newName);
		}
        List<String> list = pageFlowContentDto.getPageFlows().stream().map(PageFlowMetadata.RefFlow::getPflow).toList();
        Set<String> plSet = new HashSet<>(list);
        OmlUtil.updReferenceByPageAndPageFlow(frontWork, frontName, code, plSet, new HashSet<>());

		return Restful.builder().msg("页面逻辑流[" + code + "]保存成功").build();
//        //解析逻辑流构件关系
//        PageFlowMetadata pfm = compileStrategy.analyzeCompMetadata(JSON.toJSONString(source));
//        List<PageFlowCompMetadata> pageFlowCompMetadataList = pfm.getComponent();
//        pageFlowMetadata.setComponent(pageFlowCompMetadataList);
//        //将关系映射文件写入写入oml文件
//        Set<String> service = new HashSet<>();
//        for (PageFlowCompMetadata pfcm : pageFlowCompMetadataList) {
//            service.addAll(Optional.ofNullable(pfcm.getReference().getService()).orElse(new ArrayList<>()));
//        }


	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
        Reference reference = metadata.getReference().get(code);
        String pageCode = reference.getBelong();
		String unitCode = OmlUtil.findBelong(frontWork, frontName, pageCode);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, unitCode, pageCode,
				code + Constants.SUFFIX_PFLO_INFO).toFile();
		PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
		// 删文件
		FileUtil.del(file);
		// 删除.oml文件内容
		List<String> codes = OmlUtil.delete(frontWork, frontName, code);
		// 删除场景单元结构图中对应的页面逻辑流
		 ProjectUtil.delSceneUnitNode(rootPath, projectName, unitCode, code);
		// 逻辑流被删除了,需要将页面里面的引用关系也删除
		delPageComponent(code, pageCode, projectName, unitCode);
        // 删除该逻辑流的引用
        deleteRef(metadata.getReference(), code, projectName);
        // 如果删除的页面逻辑流中的引用版本不为空代表该页面逻辑流是下载基础资源库中的，需要删除引用关系
		if (StrUtil.isNotBlank(pageFlowMetadata.getReference().getBaseResourceVersion())) {
			baseSourceApi.deleteProjectReferenceRecord(projectName, codes);
		}
		return Restful.builder().msg("页面逻辑流[" + code + "]删除成功").build();
	}

	@Override
	public Restful<?> deleteByParentCode(String projectName, String parentCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		List<String> references = OmlUtil.findChildren(frontWork, frontName, parentCode);
		// 只处理是json的
		references = references.stream().filter(item -> item.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)).toList();
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        // 找到该父级的父级
		String sceneUnitCode = OmlUtil.findBelong(omlMetadata.getReference(), parentCode);
		for (String reference : references) {
			// 删除对应的info
			FileUtil.del(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT,
					reference + Constants.SUFFIX_PFLO_INFO).toFile());
			// 删除场景单元结构图中对应的页面逻辑流, 只有sceneUnitCode是场景单元时才做这个操作
			if (sceneUnitCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				ProjectUtil.delSceneUnitNode(rootPath, projectName, sceneUnitCode, reference);
			}
            // 逻辑流被删除了,需要将页面里面的引用关系也删除
            delPageComponent(reference, parentCode, projectName, sceneUnitCode);
            deleteRef(omlMetadata.getReference(), reference, projectName);
			// 在oml中删除
			OmlUtil.delete(frontWork, frontName, reference);
		}
		return Restful.builder().msg("页面逻辑流[" + parentCode + "]删除成功").build();
	}

	@Override
	public Restful<String> copy(PageFlowDto pageFlowDto) {
		String projectName = pageFlowDto.getProjectName();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String code = pageFlowDto.getCode();
		String sourcePageCode = OmlUtil.findBelong(frontWork, frontName, code);
		String sourceUnitCode = OmlUtil.findBelong(frontWork, frontName, sourcePageCode);
		CopyTargetDto copyTarget = pageFlowDto.getCopyTarget();
		String targetPageCode = copyTarget.getBelong();
//		if (targetPageCode.equals(sourcePageCode)) {
//			return Restful.error("页面逻辑流已存在");
//		}
		String targetUnitCode = OmlUtil.findBelong(frontWork, frontName, targetPageCode);

		Path sourcePath = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sourceUnitCode,
				sourcePageCode, code + Constants.SUFFIX_PFLO_INFO);
		String targetCode = pageFlowCodeStrategy.getCode();
		Path targetPath = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, targetUnitCode,
				targetPageCode, targetCode + Constants.SUFFIX_PFLO_INFO);
		// 复制页面逻辑流
		FileUtil.copy(sourcePath, targetPath);
		PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(targetPath, PageFlowMetadata.class);
		pageFlowMetadata.getMeta().setCode(targetCode);
		if (StrUtil.isNotEmpty(pageFlowDto.getName())) {
			pageFlowMetadata.getMeta().setName(pageFlowDto.getName());;
		}
		pageFlowMetadata.getReference().setBelong(targetPageCode);
		// 写入文件
		FileUtil.writeString(pageFlowMetadata, targetPath);
		// 旧 code 替换
		String oldCode = pageFlowMetadata.getMeta().getCode();
		String newCode = pageFlowCodeStrategy.getCode();
		String plReplace = FileUtil.readString(targetPath.toString()).replace(oldCode, newCode).replace(oldCode.replace('.', '_'), newCode.replace('.', '_'));
		FileUtil.writeString(plReplace, targetPath);
		// 写入oml文件
		OmlUtil.add(frontWork, frontName, targetCode, pageFlowMetadata.getMeta().getName(), targetPageCode);
		return Restful.<String>builder().msg("页面逻辑流复制成功").build();
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String pageCode = metadata.getReference().get(code).getBelong();

		String unitCode = metadata.getReference().get(pageCode).getBelong();
		Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, unitCode, pageCode,
				code + Constants.SUFFIX_PFLO_INFO);
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, path, name);
		// 修改场景单元中页面逻辑流的名称
		ProjectUtil.renameSceneUnitNode(rootPath, projectName, unitCode, code, name);

		return Restful.builder().msg("页面逻辑流重命名成功[" + code + "]").build();
	}
	
	/**
	 * 删除逻辑流后,需要删除页面上对逻辑流的引用关系
	 */
	private void delPageComponent(String code, String pageCode, String projectName, String unitCode) {
        String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, unitCode, pageCode);
        if (!FileUtil.exist(pageInfoPath)) {
            log.error("逻辑流[{}]的父级[{}]页面不存在", code, pageCode);
            return;
        }
        PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
		if (Objects.isNull(pageMetadata.getSource()) || Objects.isNull(pageMetadata.getSource().getScripts())) {
			return;
		}
        pageMetadata.getSource().getScripts().removeIf(item -> item.getPath().equals(code));
        String content = JSON.toJSONString(pageMetadata);
        content = content.replace(code, "");
        String functionName = code.replace(".", "_");
        content = content.replace(functionName, "");
        FileUtil.writeString(content, pageInfoPath);
    }

    /**
     * 删除引用
     *
     * @param referenceMap
     * @param code
     * @param projectName
     */
    private void deleteRef(Map<String, Reference> referenceMap, String code, String projectName) {
        List<Reference> references = OmlUtil.findReferencesStartsWith(referenceMap, Constants.PAGE_FLOW_CODE_PREFIX_PL);
        for (Reference item : references) {
            if (Objects.isNull(item.getPageFlow())) {
                continue;
            }
            Reference page = referenceMap.get(item.getBelong());
            if (Objects.isNull(page)) {
                continue;
            }
            String flowInfoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, item.getBelong(), item.getCode(), page.getBelong());
            if (!FileUtil.exist(flowInfoPath)) {
                continue;
            }
            PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(new File(flowInfoPath), PageFlowMetadata.class);
            if (Objects.isNull(pageFlowMetadata.getSource()) || Objects.isNull(pageFlowMetadata.getSource().getPageFlows())) {
                continue;
            }
            List<PageFlowMetadata.RefFlow> list = pageFlowMetadata.getSource().getPageFlows().stream().filter(flow -> !flow.getPflow().equals(code)).toList();
            pageFlowMetadata.getSource().setPageFlows(list);
            item.getPageFlow().remove(code);
        }
    }
}
