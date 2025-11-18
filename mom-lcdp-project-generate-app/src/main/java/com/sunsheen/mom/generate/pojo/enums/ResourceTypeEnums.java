package com.sunsheen.mom.generate.pojo.enums;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.ProjectException;
import com.sunsheen.mom.common.pojo.metadata.*;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BusinessComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.enterprise.EnterpriseViewMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.*;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.code.ObjectEnums;
import com.sunsheen.mom.generate.strategy.impl.code.SceneUnitCodeStrategy;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;
import java.util.function.Function;

@Getter
@AllArgsConstructor
public enum ResourceTypeEnums {
    PROJECT("project", "项目", "", "", null),
    ENTERPRISE("enterprise", "企业运营管控", Constants.PRO_ENTERPRISE_VIEW_CODE_PREFIX_PFR,
            ProjectConstants.ENTERPRISE_VIEW, EnterpriseViewMetadata.class),
    FACTORY("factory", "工厂", Constants.PRO_FACTORY_CODE_PREFIX_PROF,
            ProjectConstants.FACTORY, FactoryMetadata.class),
    SPECIALIZED("specialized", "专业", Constants.PROFESSIONAL_CODE_PREFIX_PRO,
            ProjectConstants.FACTORY_OPERATIONS, SpecializedMetadata.class),
    FACTORY_MODEL("factoryModel", "工厂模型", Constants.PRO_FACTORY_MODEL_CODE_PREFIX_PFR,
            ProjectConstants.FACTORY_MODEL, FactoryModelMetadata.class),
    FACTORY_VIEW("factoryView", "工厂视图", Constants.PRO_FACTORY_VIEW_CODE_PREFIX_PFR,
            ProjectConstants.FACTORY_VIEW, FactoryViewMetadata.class),
    FACTORY_PROCESS("factoryProcess", "工厂业务流程", Constants.PRO_FACTORY_PROCESS_CODE_PREFIX_PFR,
            ProjectConstants.FACTORY_PROCESS, FactoryProcessMetadata.class),
    SCENE("scene", "场景", Constants.SCENE_CODE_PREFIX_CJ,
            ProjectConstants.SCENE, SceneMetadata.class),
    SCENE_UNIT("sceneUnit", "场景单元", Constants.SCENE_UNIT_CODE_PREFIX_DY,
            ProjectConstants.SCENE_UNIT_CODE_STRATEGY, SceneUnitMetadata.class),
    DATA_MODEL("dataModel", "数据模型", Constants.DATA_MODEL_PREFIX_DM,
            ProjectConstants.DATA_MODEL, DataModelMetadata.class),
    DATA_MODEL_JSON("dataModelJson", "数据模型JSON", Constants.DATA_MODEL_JSON_PREFIX_DM,
            ProjectConstants.DATA_MODEL_JSON, DataModelMetadata.class, new String[]{ObjectEnums.data.name()}),
    PAGE("page", "页面", Constants.PAGE_CODE_PREFIX_PG,
            ProjectConstants.PAGE, PageMetadata.class),
    PAGE_FLOW("pageFlow", "页面逻辑流", Constants.PAGE_FLOW_CODE_PREFIX_PL,
            ProjectConstants.PAGE_FLOW, PageFlowMetadata.class),
    BUSINESS_COMPONENT("businessComponent", "业务组件", Constants.COMPONENT_CODE_PREFIX_CP,
            ProjectConstants.COMPONENT_CODE_STRATEGY, BusinessComponentMetadata.class),
    SERVICE_ASSEMBLE("serviceAssemble", "服务构件", Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA,
            ProjectConstants.SERVICE_ASSEMBLE, ServiceAssembleMetadata.class),
    ROLE("role", "角色", Constants.ROLE_CODE_PREFIX_DX_R,
            "object", RoleMetadata.class, new String[]{ObjectEnums.role.name()}),
    SERVICE("service", "接口", Constants.SERVICE_CODE_PREFIX_DX_V,
            "object", RoleMetadata.class, new String[]{ObjectEnums.role.name()}),

    YW("YW", "业务域", "YW", "", null),
    ZY("ZY", "业务子域", "ZY", "", null)
    ;
    private String code;
    private String name;
    private String resourceCodePrefix;
    private String codeStrategy;
    private Class<? extends BaseMetadata> metadataClass;
    private String[] codeParams;

    ResourceTypeEnums(String code, String name, String resourceCodePrefix, String codeStrategy, Class<? extends BaseMetadata> metadataClass) {
        this.code = code;
        this.name = name;
        this.resourceCodePrefix = resourceCodePrefix;
        this.codeStrategy = codeStrategy;
        this.metadataClass = metadataClass;
    }

    public static String findByCode(String code, ResourceTypeEnums resourceTypeEnums) {
        String typeCode = "";
        for (ResourceTypeEnums type : ResourceTypeEnums.values()) {
            if (StrUtil.isNotBlank(type.getResourceCodePrefix())
                    && code.startsWith(type.getResourceCodePrefix())) {
                typeCode = type.getCode();
            }
        }
        if (Objects.nonNull(resourceTypeEnums) && !resourceTypeEnums.equals(ResourceTypeEnums.PROJECT)) {
            typeCode = resourceTypeEnums.getCode();
        }
        if (StrUtil.isBlank(typeCode)) {
            return PROJECT.getCode();
        }
        return typeCode;
    }
    public static ResourceTypeEnums findByCodePrefix(String code) {
        for (ResourceTypeEnums type : ResourceTypeEnums.values()) {
            if (StrUtil.isBlank(type.getResourceCodePrefix())) {
                continue;
            }
            if (code.equals(type.getResourceCodePrefix())) {
                return type;
            }
        }
        throw new RuntimeException("未找到资源类型【" + code + "】");
    }

    public static ResourceTypeEnums startsWithCodePrefix(String code) {
        for (ResourceTypeEnums type : ResourceTypeEnums.values()) {
            if (StrUtil.isBlank(type.getResourceCodePrefix())) {
                continue;
            }
            if (code.startsWith(type.getResourceCodePrefix())) {
                return type;
            }
        }
        throw new RuntimeException("未找到资源类型");
    }

    public static String getMetadataPath(ResourceTypeEnums typeEnums, String rootPath, String projectName,
                                         String code, String belong, String ext) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        switch (typeEnums) {
            case ENTERPRISE:
                return PathFactory.getProjectOperationViewInfoPath(rootPath, projectName, code);
            case SPECIALIZED:
                return PathFactory.getProjectSpecializedInfoPath(rootPath, projectName, code);
            case FACTORY:
                return PathFactory.getProjectFactoryInfoPath(rootPath, projectName, code);
            case FACTORY_MODEL:
                return PathFactory.getProjectFactoryModelInfoPath(workPath, frontName, belong, code);
            case FACTORY_VIEW:
                return PathFactory.getProjectFactoryViewInfoPath(workPath, frontName, belong, code);
            case FACTORY_PROCESS:
                return PathFactory.getProjectFactoryProcessInfoPath(workPath, frontName, belong, code);
            case SCENE:
                return PathFactory.getProjectSceneInfoPath(rootPath, projectName, code);
            case SCENE_UNIT:
                return PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, code);
            case DATA_MODEL:
                return PathFactory.getProjectDataModelInfoPath(rootPath, projectName, code);
            case DATA_MODEL_JSON:
                return PathFactory.getProjectDataModelJsonInfoPath(rootPath, projectName, code);
            case PAGE:
                return PathFactory.getWebProjectPageInfoPath(rootPath, projectName, belong, code);
            case PAGE_FLOW:
                return PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, belong, code, ext);
            case SERVICE_ASSEMBLE:
                return PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, belong, code);
            case ROLE:
                return PathFactory.getProjectRoleInfoPath(rootPath, projectName, code);
            case SERVICE:
                return PathFactory.getProjectServiceInfoPath(rootPath, projectName, code);
        }
        throw new ProjectException("不存储[" + typeEnums.name() + "]类型的元数据");
    }
}
