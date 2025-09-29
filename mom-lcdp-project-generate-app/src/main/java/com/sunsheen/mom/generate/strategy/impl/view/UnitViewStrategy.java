package com.sunsheen.mom.generate.strategy.impl.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;

@Service(ProjectConstants.UNIT_VIEW)
public class UnitViewStrategy implements ViewStrategy<TreeViewDto> {

	private final PmApi pmApi;

	public UnitViewStrategy(PmApi pmApi) {
		this.pmApi = pmApi;
	}

    @Override
    public List<TreeViewDto> view( String nodeCode, Map<String, OmlMetadata.Reference> ref) {
        List<TreeViewDto> children = new ArrayList<>();
        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            Reference value = entry.getValue();

            if (key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)
                    && (StrUtil.isBlank(nodeCode) || key.equals(nodeCode))) {
                TreeViewDto treeViewDto = new TreeViewDto(value.getCode(), value.getName());
                List<TreeViewDto> moduleChldren = new ArrayList<>();
                treeViewDto.setChildren(moduleChldren);
                TreeViewDto pageDto = new TreeViewDto(key + "-VIEW", "视图",
                        buildUnitChildrenNode(key, ref, Constants.PAGE_CODE_PREFIX_PG));
                moduleChldren.add(pageDto);
                TreeViewDto modelDto = new TreeViewDto(key + "-DM", "数据模型", buildModelNode(value, ref));
                moduleChldren.add(modelDto);

                // 获取属于当前场景单元的流程
                TreeViewDto processDto = new TreeViewDto(key + "-PR", "作业流", buildProcessNode(key));
                moduleChldren.add(processDto);

                TreeViewDto serviceAssembleDto = new TreeViewDto(key + "-SA", "服务装配",
                        buildUnitChildrenNode(key, ref, Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA));
                moduleChldren.add(serviceAssembleDto);
                children.add(treeViewDto);
            }

        }
        return children;
    }

    @Override
	public TreeViewDto view(String rootPath, String projectName, String nodeCode) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata oml = OmlUtil.readOml(workPath, frontName);

		BaseProjectMetadata metadata = ProjectUtil.readDotProject(rootPath, projectName);
		TreeViewDto result = new TreeViewDto();
		result.setCode(projectName);
		result.setName(metadata.getProjectAsName());
		result.setChildren(view(nodeCode, oml.getReference()));
		return result;
	}

	/**
	 * 获取作业流类型下的作业流信息
	 * 
	 * @param type 作业流类型
	 * @return
	 */
	private List<TreeViewDto> buildProcessNode(String type) {
		ResponseEntity<PmResponse> response = pmApi.getDefinitionByType(type);
		PmResponse body = response.getBody();
		if (Objects.isNull(body) || body.getStatus() != 1) {
			throw new DasException("获取作业流信息失败，原因：" + body.getMsg());
		}
		List<ProcessDefinitionDto> dtos = JSON.parseArray(JSON.toJSONString(body.getData()),
				ProcessDefinitionDto.class);
		List<TreeViewDto> processChildren = new ArrayList<>();
		for (ProcessDefinitionDto dto : dtos) {
			processChildren.add(new TreeViewDto(dto.getId(), dto.getName()));
		}
		return processChildren;
	}

	/**
	 * @param value
	 * @return
	 */
	private List<TreeViewDto> buildModelNode(Reference value, Map<String, OmlMetadata.Reference> ref) {
		Set<String> models = value.getModel();
		List<TreeViewDto> modelChldren = new ArrayList<>();
		if (CollUtil.isEmpty(models)) {
			return modelChldren;
		}
		for (String modelCode : models) {
			Reference modelReference = OmlUtil.findReference(ref, modelCode);
			if (modelReference == null) {
				continue;
			}
			TreeViewDto child = new TreeViewDto(modelReference.getCode(), modelReference.getName());
			child.setChildren(ProjectUtil.buildChildrenNode(modelCode, ref));
			modelChldren.add(child);
		}
		return modelChldren;
	}

	private List<TreeViewDto> buildUnitChildrenNode(String code, Map<String, OmlMetadata.Reference> ref,
			String prefix) {
		List<TreeViewDto> children = new ArrayList<>();
		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			Reference value = entry.getValue();
			String belong = value.getBelong();
			if (key.startsWith(prefix) && code.equals(belong)) {
				TreeViewDto treeViewDto = new TreeViewDto();
				treeViewDto.setCode(key);
				treeViewDto.setName(value.getName());
				treeViewDto.addAttachment(CREATE_TIME, value.getCreateTime());
				treeViewDto.setChildren(ProjectUtil.buildChildrenNode(key, ref));
				children.add(treeViewDto);
			}
		}
		return children;
	}

}
