package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BaseCompMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BusinessComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsMetadata;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.service.BusinessComponentService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class BusinessComponentServiceImpl implements BusinessComponentService {
	@Resource
	private BaseSourceApi baseSourceApi;
	@Resource(name = ProjectConstants.ROOT_PATH)
	private String rootPath;
	@Resource
	private PmApi pmApi;
	@Override
	public Restful find() {
		ResponseEntity<Restful<?>> response = baseSourceApi.businessComponentTree();
		return response.getBody();
	}

	@Override
	public Restful upload(BusinessComponentDto dto) {
		String projectName = dto.getProjectName();
		String code = dto.getCode();
		String name = dto.getName();

		File temp = FileUtil.mkdir(Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile());
		try {
			// 压缩
			File zip = zipFile(temp, dto);
			ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
			resourceUploadDto.setType("businessComponent");
			resourceUploadDto.setFile(zip);
			resourceUploadDto.setName(name);
			ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
			Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
			if (baseSourceResponse.getCode() != Restful.CODE_OK) {
				throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSONUtil.toJsonStr(baseSourceResponse) + "]");
			}
			return Restful.ok("上传成功");
		} catch (Exception e) {
			throw new UploadException("上传失败" + e.getMessage(), e);
		} finally {
			// 清空tmp目录
			FileUtil.clean(temp.getParentFile());
		}
	}

	private File zipFile(File temp, BusinessComponentDto dto) throws IOException {
		String code = dto.getCode();
		// 1.先创建业务构件本身的元数据文件
		Path component = Paths.get(temp.getAbsolutePath(), code + Constants.SUFFIX_BS_INFO);
		BusinessComponentMetadata metadata = transform(dto);
		// 将构件内容写入文件
		FileUtil.writeString(metadata, component);

		//2.复制页面逻辑流
		String frontWork = PathFactory.getProjectWorkPath(rootPath, dto.getProjectName());
		String frontName = StringFactory.getProjectFrontName(dto.getProjectName());
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		// 判断页面是否存在
		if (Objects.isNull(omlMetadata.getReference().get(dto.getPageCode()))) {
			throw new UploadException("页面[" + dto.getPageCode() + "]不存在");
		}
		String sceneUnitCode = omlMetadata.getReference().get(dto.getPageCode()).getBelong();
		List<PageComponentsMetadata.Script> pageFlows = dto.getComponent().getScripts();
		String pageFlowTempPath = temp.getAbsolutePath() + File.separator + "pf";
		FileUtil.mkdir(pageFlowTempPath);
		for (PageComponentsMetadata.Script script : pageFlows) {
			String pageFlow = script.getPath();
			String flowInfoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, dto.getProjectName(), dto.getPageCode(), pageFlow, sceneUnitCode);
			FileUtil.copy(flowInfoPath, pageFlowTempPath, true);
		}
		// 3. 复制数据模型
		List<String> dataModelList = dto.getRefComponents().stream().filter(item -> item.startsWith(Constants.DATA_MODEL_PREFIX_DM)).toList();
		String dataModelTempPath = temp.getAbsolutePath() + File.separator + "model";
		ProjectUtil.copyDataModelToTarget(dto.getProjectName(), code, dataModelList, dataModelTempPath, rootPath, omlMetadata);
		// 4. 复制服务装配
		List<String> servicceAssembleList = dto.getRefComponents().stream().filter(item -> item.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)).toList();
		String saTempPath = temp.getAbsolutePath() + File.separator + "sa";
		String unitPath = PathFactory.getProjectSceneUnitPath(rootPath, dto.getProjectName(), sceneUnitCode);
		for (String serviceAssembleCode : servicceAssembleList) {
			FileUtil.copy(unitPath + File.separator + serviceAssembleCode, saTempPath, true);
		}
		// 5. 复制作业流
		List<String> pmList = dto.getRefComponents().stream().filter(item -> {
			return !item.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA) && !item.startsWith(Constants.DATA_MODEL_PREFIX_DM);
		}).toList();
		String pmTempPath = temp.getAbsolutePath() + File.separator + "pm" + File.separator;
		FileUtil.mkdir(pmTempPath);
		for (String pmId : pmList) {
			PmResponse pmInfo = pmApi.getDefinitionById(pmId).getBody();
			if (!pmInfo.isSuccess()) {
				throw new DasException("流程[" + pmId + "]不存在");
			}
			ProcessDefinitionDto processDefinitionDto = BeanUtil.toBean(pmInfo.getData(), ProcessDefinitionDto.class);
			ProjectUtil.copyPmToTarget(pmApi, processDefinitionDto, pmId, pmTempPath);
		}

		return ZipUtil.zip(temp);
	}

	private BusinessComponentMetadata transform(BusinessComponentDto dto) {
		BusinessComponentMetadata metadata = new BusinessComponentMetadata();
		// 组装元数据
		BaseCompMetadata.Meta meta = new BaseCompMetadata.Meta();
		meta.setCode(dto.getCode());
		meta.setName(dto.getName());
		meta.setIcon(dto.getImg());
		long now = System.currentTimeMillis();
		meta.setCreateTime(now);
		meta.setUpdateTime(now);
		// 组装关系
		BaseMetadata.Reference reference = new BaseMetadata.Reference();
		reference.setBelong(dto.getDomainCode());
		// 组装资源
		BusinessComponentMetadata.Source source = new BusinessComponentMetadata.Source();
		source.setPageComponentsMetadata(dto.getComponent());
		source.setRefComponents(dto.getRefComponents());
		metadata.setMeta(meta);
		metadata.setReference(reference);
		metadata.setSource(source);
		return metadata;
	}

	@Override
	public Restful download(String projectName, String pageCode, String id) {
		return null;
	}
}
