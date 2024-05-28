/**
 *
 */
package com.sunsheen.mom.base.source.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocument;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.CompPagelogic;
import com.sunsheen.mom.base.source.pojo.entity.CompServ;
import com.sunsheen.mom.base.source.pojo.entity.CompType;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.DataModelMain;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.ObjRole;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author zhengfan
 * @date 2024年4月26日
 */
@Component
@RequiredArgsConstructor
public class ComponentStrategyFactory {
	private final Map<String,ComponentStrategy<?>> strategyMap;

	public ComponentStrategy<?> getStrategy(String strategy){
		return strategyMap.get(strategy);
	}


	public void inputLib(Conflict conflict, List<Domain> domains, List<Scene> scenes, List<SceneUnit> sceneunits,
			List<CompType> compTypes, List<CompPagelogic> pagelogiccomps, List<PageLogic> pagelogics,
			List<DataModelMain> dataModels, List<ObjRole> roles, List<BusiDocument> datas, List<FuncServ> servs,
			List<CompServ> compServs, List<Page> pages, List<CompPage> compPages, List<RelEntity> unitAndLibRels,
			List<RelEntity> flowAndCompRels, List<RelEntity> flowCompInnerRels, List<RelEntity> compServAndFlowRels,
			List<RelEntity> servAndCompRels, List<RelEntity> servCompInnerRels, List<RelEntity> pageAndCompRels,
			List<RelEntity> pageCompInnerRels, List<RelEntity> compPageAndFlowRels, String compImg,
			Map<String, String> versionMap) throws Exception {

		// 以字节流的方式保存到正式库中去
		String resType = conflict.getResType().contains("_")
				? conflict.getResType().substring(conflict.getResType().lastIndexOf("_"))
				: conflict.getResType();
		ResLibType resLibType = ResLibType.getByValue(conflict.getResType());
		// 比对的文件则是一级目录/文件
		String minioStorPath = conflict.getResFilepath()
				.substring(StrUtil.lastIndexOf(conflict.getResFilepath(), "/", 2, false) + 1);
		ComponentStrategy componentStrategy;
		switch (resLibType) {
		case DOAMIN:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.DOMAIN, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, domains, versionMap, compImg);
			break;
		case SCENE:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.SCENE, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, scenes, versionMap, compImg);
			break;
		case SCENE_UNIT:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.SCENE_UNIT, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, sceneunits, versionMap, compImg,
					unitAndLibRels);
			break;
		case OBEJCT_DATA:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.DATA, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, datas, versionMap, compImg, unitAndLibRels);
			break;
		case OBJECT_ROLE:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.ROLE, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, roles, versionMap, compImg);
			break;
		case SERVICE:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.SERVICE, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, servs, versionMap, compImg, servAndCompRels);
			break;
		case PAGE:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.PAGE, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, pages, versionMap, compImg, pageAndCompRels,
					unitAndLibRels);
			break;
		case PAGE_COMP:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.PAGE_COMP, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, compPages, versionMap, compImg,
					pageCompInnerRels, compPageAndFlowRels);
			break;
		case PAGE_LOGIC:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.PAGE_LOGIC, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, pagelogics, versionMap, compImg,
					unitAndLibRels, flowAndCompRels);
			break;
		case DATA_MODEL:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.DATA_MODEL, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, dataModels, versionMap, compImg);
			break;
		case SERV_COMP:
			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.SERVICE_COMP, ComponentStrategy.class);
			componentStrategy.inputLib(conflict, resType, minioStorPath, compServs, versionMap, compImg,
					servCompInnerRels, compServAndFlowRels);
			break;
//		case PAGE_LOGIC_COMP:
//			componentStrategy = SpringContextUtil.getBean(BaseSourceConstants.PAGE_LOGIC_COMP, ComponentStrategy.class);
//			componentStrategy.inputLib(conflict, resType, minioStorPath, compServs, versionMap, compImg,
//					pagelogiccomps, flowCompInnerRels);
//			break;
//		case COMP_TYPE:
//			inputCompTypeLib(conflict, resType, minioStorPath, compTypes, transactionStatus);
//			break;
		default:
			break;
		}
	}

}
