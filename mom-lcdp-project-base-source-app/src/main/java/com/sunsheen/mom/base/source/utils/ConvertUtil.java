/**
 *
 */
package com.sunsheen.mom.base.source.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.CompPagelogic;
import com.sunsheen.mom.base.source.pojo.entity.DataModelMain;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.PrimaryObj;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.ImlFileMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.InfoFileMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageCompMetadata;

import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
public class ConvertUtil {
    public static String convertFileSuffixToType(FileSuffixEnum suffixEnum) {
        switch (suffixEnum) {

            case DOMAIN:
                return ResLibType.DOAMIN.getValue();
            case SCENE:
                return ResLibType.SCENE.getValue();
            case SCENE_UNIT:
                return ResLibType.SCENE_UNIT.getValue();
            case OBJ_ROLE:
                return ResLibType.OBJECT_ROLE.getValue();
            case OBJ_DEVICE:
                return ResLibType.OBJECT_DEVICE.getValue();
            case OBJ_METERIAL:
                return ResLibType.OBJECT_MATERIAL.getValue();
            case OBJ_METHOD:
                return ResLibType.OBJECT_METHOD.getValue();
            case OBJ_DATA:
                return ResLibType.OBEJCT_DATA.getValue();
            case OBJ_ENVIRONMENT:
                return ResLibType.OBEJCT_ENVIR.getValue();
            case COMPONENT_PAGE:
                return ResLibType.PAGE_COMP.getValue();
            case COMPONENT_PAGELOGIC:
                return ResLibType.PAGE_LOGIC_COMP.getValue();
            case COMPONENT_SERVICE:
                return ResLibType.SERVICE.getValue();
            case COMPONENT_BUSLOGIC:
                return ResLibType.BUSI_LOGIC_COMP.getValue();
            case SERVICE:
                return ResLibType.SERVICE.getValue();
            case DATA_MODEL:
                return ResLibType.DATA_MODEL.getValue();
            case PAGE:
                return ResLibType.PAGE.getValue();
            case PAGELOGIC:
                return ResLibType.PAGE_LOGIC.getValue();
            default:
                return null;
        }
    }

    public static String convertFileSuffixToType(String suffix) {
        return null;
    }

    public static Page convertPageMetadataToPage(PageMetadata pageMetadata) {
        Page page = new Page();
        page.setPageCode(pageMetadata.getMeta().getCode());
        page.setPageName(pageMetadata.getMeta().getName());
        page.setPageDesc(pageMetadata.getMeta().getDescribe());
        page.setPageInfo(JSONUtil.toJsonStr(pageMetadata));
        page.setVersion(
                StringUtils.isNotEmpty(pageMetadata.getMeta().getVersion()) ? pageMetadata.getMeta().getVersion()
                        : "1.00");
        page.setPageId(pageMetadata.getMeta().getCode() + "_" + page.getVersion());
        page.setPageStorePath(pageMetadata.getMeta().getCode() + "/" + pageMetadata.getMeta().getCode()
                + FileSuffixEnum.PAGE + FileEndEnum.INFO);
        page.setCreatedBy(pageMetadata.getMeta().getCreator());
        page.setCompPages1(pageMetadata.getComponent());
        if (pageMetadata.getMeta().getCreateTime() != 0) {
            page.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(pageMetadata.getMeta().getCreateTime())));
        }
        if (pageMetadata.getMeta().getUpdateTime() != 0) {
            page.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(pageMetadata.getMeta().getUpdateTime())));
        }
        return page;
    }

    public static CompPage convertPageCompMetadataToPageComp(PageCompMetadata compMetadata) {
        CompPage compPage = new CompPage();
        compPage.setPageType(compMetadata.getReference().getBelong());
        compPage.setPageCode(compMetadata.getMeta().getCode());
        compPage.setPageName(compMetadata.getMeta().getName());
        compPage.setPageDesc(compMetadata.getMeta().getDescribe());
        compPage.setPageInfo(JSONUtil.toJsonStr(compMetadata));
        compPage.setPageVersion(Double.parseDouble(
                StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion()
                        : "1.00"));
        compPage.setPageId(compMetadata.getMeta().getCode() + "_" + compPage.getPageVersion());
        compPage.setPagePath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode()
                + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
        compPage.setCreatedBy(compMetadata.getMeta().getCreator());
        compPage.setPageView(compMetadata.getMeta().getCompView());
        compPage.setPageDemo(compMetadata.getMeta().getCompDemo());
        if (compMetadata.getMeta().getCreateTime() != 0) {
            compPage.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(compMetadata.getMeta().getCreateTime())));
        }
        if (compMetadata.getMeta().getUpdateTime() != 0) {
            compPage.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(compMetadata.getMeta().getUpdateTime())));
        }
        return compPage;
    }

    public static SceneUnit convertSceneUnitMetadataToSceneUnit(SceneUnitMetadata metadata) {
        SceneUnit unit = new SceneUnit();
        unit.setUnitName(metadata.getMeta().getName());
        unit.setUnitCode(metadata.getMeta().getCode());
        unit.setUnitDesc(metadata.getMeta().getDescribe());
        unit.setVersion(
                StringUtils.isNotEmpty(metadata.getMeta().getVersion()) ? metadata.getMeta().getVersion() : "1.00");
        unit.setUnitId(metadata.getMeta().getCode() + "_" + unit.getVersion());
        unit.setUnitStorPath(metadata.getMeta().getCode() + "/" + metadata.getMeta().getCode()
                + FileSuffixEnum.SCENE_UNIT + FileEndEnum.INFO);
        unit.setScenId(metadata.getReference().getBelong());
        // unit.setPrimaryPageId(metadata.getReference().getPrimaryPage());
        PrimaryObj primaryObj = new PrimaryObj();
        primaryObj.setPrimObjId(metadata.getReference().getMainBizObject());
        unit.setPrimaryObj(primaryObj);
        unit.setCreatedBy(metadata.getMeta().getCreator());
        if (metadata.getMeta().getCreateTime() != 0) {
            unit.setCreationDate(
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getCreateTime())));
        }
        if (metadata.getMeta().getUpdateTime() != 0) {
            unit.setLastEditDate(
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getUpdateTime())));
        }
        return unit;
    }

    public static Scene convertSceneMetadataToScene(SceneMetadata baseMetadata) {
        Scene scene = new Scene();
        scene.setScenName(baseMetadata.getMeta().getName());
        scene.setScenCode(baseMetadata.getMeta().getCode());
        scene.setScenDesc(baseMetadata.getMeta().getDescribe());
        scene.setVersion(
                StringUtils.isNotEmpty(baseMetadata.getMeta().getVersion()) ? baseMetadata.getMeta().getVersion()
                        : BaseSourceConstants.INIT_VERSION);
        scene.setScenId(baseMetadata.getMeta().getCode() + "_" + scene.getVersion());
        scene.setScenStorPath(baseMetadata.getMeta().getCode() + "/" + baseMetadata.getMeta().getCode()
                + FileSuffixEnum.SCENE + FileEndEnum.INFO);
        scene.setParScenId(baseMetadata.getReference().getBelong());
        scene.setPreScenId(baseMetadata.getReference().getPreScene());
        scene.setDomnId(baseMetadata.getReference().getBelongSubDomain());
        scene.setCreatedBy(baseMetadata.getMeta().getCreator());
        if (baseMetadata.getMeta().getCreateTime() != 0) {
            scene.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(baseMetadata.getMeta().getCreateTime())));
        }
        if (baseMetadata.getMeta().getUpdateTime() != 0) {
            scene.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(baseMetadata.getMeta().getUpdateTime())));
        }
        return scene;
    }

    /**
     * @param serviceMetadata
     * @return
     */
    public static FuncServ convertServiceMetadataToService(
            com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata serviceMetadata) {
        FuncServ funcServ = new FuncServ();
        funcServ.setCode(serviceMetadata.getMeta().getCode());
        funcServ.setName(serviceMetadata.getMeta().getName());
        funcServ.setDesc(serviceMetadata.getMeta().getDescribe());
        funcServ.setStorePath(serviceMetadata.getMeta().getCode() + "/" + serviceMetadata.getMeta().getCode()
                + FileSuffixEnum.SERVICE + FileEndEnum.INFO);
        funcServ.setVersion(Double.parseDouble(
                StringUtils.isNotEmpty(serviceMetadata.getMeta().getVersion()) ? serviceMetadata.getMeta().getVersion()
                        : "1.00"));
        funcServ.setId(serviceMetadata.getMeta().getCode() + "_" + funcServ.getVersion());
        funcServ.setUrl(serviceMetadata.getSource().getBind());
        funcServ.setArgs(JSONUtil.toJsonStr(serviceMetadata.getSource().getAttribute()));
        // funcServ.setRet(serviceMetadata.getMeta().getRet());
        // 内部或者外部接口
//		funcServ.setLibType(serviceMetadata.getMeta().getType());
        funcServ.setHkdasInfo(JSONUtil.toJsonStr(serviceMetadata));
        funcServ.setCreatedBy(serviceMetadata.getMeta().getCreator());
        // funcServ.setCompServices(serviceMetadata.getComponent());
        if (serviceMetadata.getMeta().getCreateTime() != 0) {
            funcServ.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(serviceMetadata.getMeta().getCreateTime())));
        }
        if (serviceMetadata.getMeta().getUpdateTime() != 0) {
            funcServ.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(serviceMetadata.getMeta().getUpdateTime())));
        }
        return funcServ;
    }

    public static double getDoubleVersion(String maxVersion, double addValue) {
        // 设置默认值
        if (Double.isNaN(addValue)) {
            addValue = 0.01d;
        }
        return Double.parseDouble(maxVersion != null ? maxVersion : "0.99") + addValue;
    }

    public static Domain describeToDomain(com.sunsheen.mom.base.source.pojo.metadata.BaseMetadata baseMetadata) {
        Domain domain = new Domain();
        domain.setDomnName(baseMetadata.getMeta().getName());
        domain.setDomnCode(baseMetadata.getMeta().getCode());
        domain.setDomnDesc(baseMetadata.getMeta().getDescribe());
        domain.setVersion(
                StringUtils.isNotEmpty(baseMetadata.getMeta().getVersion()) ? baseMetadata.getMeta().getVersion()
                        : "1.00");
        domain.setDomnId(baseMetadata.getMeta().getCode() + "_" + domain.getVersion());
        domain.setDomnStorPath(baseMetadata.getMeta().getCode() + "/" + baseMetadata.getMeta().getCode()
                + FileSuffixEnum.DOMAIN + FileEndEnum.INFO);
        domain.setDomnTypeCode("prof_custom");
        domain.setDomnCplx("专业");
        domain.setDomnStyp("自定义");
        domain.setParDomnId(baseMetadata.getReference().getBelong());
        domain.setCreatedBy(baseMetadata.getMeta().getCreator());
        if (baseMetadata.getMeta().getCreateTime() != 0) {
            domain.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(baseMetadata.getMeta().getCreateTime())));
        }
        if (baseMetadata.getMeta().getUpdateTime() != 0) {
            domain.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(baseMetadata.getMeta().getUpdateTime())));
        }
        return domain;
    }

    public static Scene describeToScene(com.sunsheen.mom.base.source.pojo.metadata.SceneMetadata baseMetadata) {
        Scene scene = new Scene();
        scene.setScenName(baseMetadata.getMeta().getName());
        scene.setScenCode(baseMetadata.getMeta().getCode());
        scene.setScenDesc(baseMetadata.getMeta().getDescribe());
        scene.setVersion(
                StringUtils.isNotEmpty(baseMetadata.getMeta().getVersion()) ? baseMetadata.getMeta().getVersion()
                        : BaseSourceConstants.INIT_VERSION);
        scene.setScenId(baseMetadata.getMeta().getCode() + "_" + scene.getVersion());
        scene.setScenStorPath(baseMetadata.getMeta().getCode() + "/" + baseMetadata.getMeta().getCode()
                + FileSuffixEnum.SCENE + FileEndEnum.INFO);
        scene.setParScenId(baseMetadata.getReference().getBelong());
        scene.setPreScenId(baseMetadata.getReference().getPreScene());
        scene.setDomnId(baseMetadata.getReference().getBelongSubDomain());
        scene.setCreatedBy(baseMetadata.getMeta().getCreator());
        if (baseMetadata.getMeta().getCreateTime() != 0) {
            scene.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(baseMetadata.getMeta().getCreateTime())));
        }
        if (baseMetadata.getMeta().getUpdateTime() != 0) {
            scene.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(baseMetadata.getMeta().getUpdateTime())));
        }
        return scene;
    }

    public static SceneUnit describeToSceneUnit(com.sunsheen.mom.base.source.pojo.metadata.SceneUnitMetadata metadata) {
        SceneUnit unit = new SceneUnit();
        unit.setUnitName(metadata.getMeta().getName());
        unit.setUnitCode(metadata.getMeta().getCode());
        unit.setUnitDesc(metadata.getMeta().getDescribe());
        unit.setVersion(
                StringUtils.isNotEmpty(metadata.getMeta().getVersion()) ? metadata.getMeta().getVersion() : "1.00");
        unit.setUnitId(metadata.getMeta().getCode() + "_" + unit.getVersion());
        unit.setUnitStorPath(metadata.getMeta().getCode() + "/" + metadata.getMeta().getCode()
                + FileSuffixEnum.SCENE_UNIT + FileEndEnum.INFO);
        unit.setScenId(metadata.getReference().getBelong());
        unit.setPrimaryPageId(metadata.getReference().getPrimaryPage());
        PrimaryObj primaryObj = new PrimaryObj();
        primaryObj.setPrimObjId(metadata.getReference().getMainBizObject());
        unit.setPrimaryObj(primaryObj);
//        unit.set(metadata.getReference().getPrimaryObj());
        unit.setCreatedBy(metadata.getMeta().getCreator());
        if (metadata.getMeta().getCreateTime() != 0) {
            unit.setCreationDate(
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getCreateTime())));
        }
        if (metadata.getMeta().getUpdateTime() != 0) {
            unit.setLastEditDate(
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getUpdateTime())));
        }
        return unit;
    }

    public static Page describeToPage(com.sunsheen.mom.base.source.pojo.metadata.PageMetadata pageMetadata) {
        Page page = new Page();
        page.setPageCode(pageMetadata.getMeta().getCode());
        page.setPageName(pageMetadata.getMeta().getName());
        page.setPageDesc(pageMetadata.getMeta().getDescribe());
        page.setPageInfo(JSONUtil.toJsonStr(pageMetadata));
        page.setVersion(
                StringUtils.isNotEmpty(pageMetadata.getMeta().getVersion()) ? pageMetadata.getMeta().getVersion()
                        : "1.00");
        page.setPageId(pageMetadata.getMeta().getCode() + "_" + page.getVersion());
        page.setPageStorePath(pageMetadata.getMeta().getCode() + "/" + pageMetadata.getMeta().getCode()
                + FileSuffixEnum.PAGE + FileEndEnum.INFO);
        page.setCreatedBy(pageMetadata.getMeta().getCreator());
        page.setCompPages(pageMetadata.getComponent());
        if (pageMetadata.getMeta().getCreateTime() != 0) {
            page.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(pageMetadata.getMeta().getCreateTime())));
        }
        if (pageMetadata.getMeta().getUpdateTime() != 0) {
            page.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(pageMetadata.getMeta().getUpdateTime())));
        }
        return page;
    }

    public static CompPage describeToCompPage(
            com.sunsheen.mom.base.source.pojo.metadata.PageCompMetadata compMetadata) {
        CompPage compPage = new CompPage();
        compPage.setPageType(compMetadata.getReference().getBelong());
        compPage.setPageCode(compMetadata.getMeta().getCode());
        compPage.setPageName(compMetadata.getMeta().getName());
        compPage.setPageDesc(compMetadata.getMeta().getDescribe());
        compPage.setPageInfo(JSONUtil.toJsonStr(compMetadata));
        compPage.setPageVersion(Double.parseDouble(
                StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion()
                        : "1.00"));
        compPage.setPageId(compMetadata.getMeta().getCode() + "_" + compPage.getPageVersion());
        compPage.setPagePath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode()
                + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
        compPage.setCreatedBy(compMetadata.getMeta().getCreator());
        compPage.setPageView(compMetadata.getMeta().getCompView());
        compPage.setPageDemo(compMetadata.getMeta().getCompDemo());
        if (compMetadata.getMeta().getNpmAddr() != null
                && StringUtils.isNotEmpty(compMetadata.getMeta().getNpmAddr())) {
            compPage.setNpmAddr(compMetadata.getMeta().getNpmAddr());
        }
        if (compMetadata.getMeta().getCreateTime() != 0) {
            compPage.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(compMetadata.getMeta().getCreateTime())));
        }
        if (compMetadata.getMeta().getUpdateTime() != 0) {
            compPage.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(compMetadata.getMeta().getUpdateTime())));
        }
        return compPage;
    }

    public static CompPagelogic describeToCompPageLogic(
            com.sunsheen.mom.base.source.pojo.metadata.PageFlowCompMetadata compMetadata) {
        CompPagelogic compPagelogic = new CompPagelogic();
        compPagelogic.setParentId(compMetadata.getReference().getBelong());
        compPagelogic.setPagelogicName(compMetadata.getMeta().getName());
        compPagelogic.setPagelogicCode(compMetadata.getMeta().getCode());
        compPagelogic.setPagelogicDesc(compMetadata.getMeta().getDescribe());
        compPagelogic.setPagelogicVersion(Double.parseDouble(
                StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion()
                        : "1.00"));
        compPagelogic.setPagelogicId(compMetadata.getMeta().getCode() + "_" + compPagelogic.getPagelogicVersion());
        compPagelogic.setPagelogicPath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode()
                + FileSuffixEnum.COMPONENT_PAGELOGIC + FileEndEnum.INFO);
        compPagelogic.setPagelogicInfo(JSONUtil.toJsonStr(compMetadata));
        compPagelogic.setCreatedBy(compMetadata.getMeta().getCreator());
        if (compMetadata.getMeta().getCreateTime() != 0) {
            compPagelogic.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(compMetadata.getMeta().getCreateTime())));
        }
        if (compMetadata.getMeta().getUpdateTime() != 0) {
            compPagelogic.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(compMetadata.getMeta().getUpdateTime())));
        }
        return compPagelogic;
    }

    public static DataModelMain describeToDataModel(InfoFileMetadata.Describe infoDescribe,
                                                    ImlFileMetadata.Describe imlDescribe) {
        DataModelMain dataModelMain = new DataModelMain();

        dataModelMain.setDtmdName(infoDescribe.getAsName());
        dataModelMain.setDtmdCode(infoDescribe.getName());
        dataModelMain.setDtmdDesc(infoDescribe.getDesc());
        dataModelMain
                .setVersion(StringUtils.isNotEmpty(infoDescribe.getVersion()) ? infoDescribe.getVersion() : "1.00");
        dataModelMain.setDtmdId(dataModelMain.getDtmdId());
        dataModelMain.setDtmdStorPath(
                infoDescribe.getName() + "/" + infoDescribe.getName() + FileSuffixEnum.DATA_MODEL + FileEndEnum.INFO);
        // 设置数据模型是属于什么类型hkdas还是其他
        dataModelMain.setDtmdType("hkdas");
        dataModelMain.setDtmdRet(infoDescribe.getInfo());
        dataModelMain.setCreatedBy(infoDescribe.getCreateUserId());
        if (infoDescribe.getCreateTime() != 0) {
            dataModelMain.setCreationDate(
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(infoDescribe.getCreateTime())));
        }
        if (infoDescribe.getUpdateTime() != 0) {
            dataModelMain.setLastEditDate(
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(infoDescribe.getUpdateTime())));
        }
        return dataModelMain;
    }

    public static FuncServ describeToService(
            com.sunsheen.mom.base.source.pojo.metadata.ServiceMetadata serviceMetadata) {
        FuncServ funcServ = new FuncServ();
        funcServ.setCode(serviceMetadata.getMeta().getCode());
        funcServ.setName(serviceMetadata.getMeta().getName());
        funcServ.setDesc(serviceMetadata.getMeta().getDescribe());
        funcServ.setStorePath(serviceMetadata.getMeta().getCode() + "/" + serviceMetadata.getMeta().getCode()
                + FileSuffixEnum.SERVICE + FileEndEnum.INFO);
        funcServ.setVersion(Double.parseDouble(
                StringUtils.isNotEmpty(serviceMetadata.getMeta().getVersion()) ? serviceMetadata.getMeta().getVersion()
                        : "1.00"));
        funcServ.setId(serviceMetadata.getMeta().getCode() + "_" + funcServ.getVersion());
        funcServ.setUrl(serviceMetadata.getMeta().getAddr());
        funcServ.setArgs(JSONUtil.toJsonStr(serviceMetadata.getMeta().getArgs()));
        funcServ.setRet(serviceMetadata.getMeta().getRet());
        funcServ.setLibType(serviceMetadata.getMeta().getType());
        funcServ.setHkdasInfo(JSONUtil.toJsonStr(serviceMetadata));
        funcServ.setCreatedBy(serviceMetadata.getMeta().getCreator());
        funcServ.setCompServices(serviceMetadata.getComponent());
        if (serviceMetadata.getMeta().getCreateTime() != 0) {
            funcServ.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(serviceMetadata.getMeta().getCreateTime())));
        }
        if (serviceMetadata.getMeta().getUpdateTime() != 0) {
            funcServ.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(serviceMetadata.getMeta().getUpdateTime())));
        }
        return funcServ;
    }

}
