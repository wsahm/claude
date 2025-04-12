/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.output;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.pojo.dto.project.web.MenuConfigDto;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2024年4月18日
 */
@Service(WebConstants.MENU_CONFIG)
public class MenuConfigStrategyImpl implements OutputCodeStrategy {

	@Override
	public void recompile(String projectName, File file, MultiValueMap<String, String> pagePathMap) {
		FileUtil.writeUtf8String(assembleMenuConfigJson(projectName, pagePathMap), file);
	}
	
	private String assembleMenuConfigJson(String projectName, MultiValueMap<String, String> pagePathMap) {
		if (pagePathMap == null) {
			String content = ResourceUtil.readUtf8Str(ProjectConstants.WEB_CLASSPATH + ProjectConstants.MENU_CONFIG_JS);
			content = content.replace("${asideMenuConfig}", "[]").replace("${name}", projectName);
			return content;
		}
		List<MenuConfigDto> menuConfigDtoList = new ArrayList<>();
		Map<String, MenuConfigDto> map = new HashMap<>();
		for (Map.Entry<String, List<String>> entry : pagePathMap.entrySet()) {
			String pageCode = entry.getKey();
			List<String> values = entry.getValue();
			String pagePath = values.get(0);
			String pageName = values.get(1);

			String sceneCode = values.get(2);
			String sceneName = values.get(3);

			MenuConfigDto child = new MenuConfigDto();
			child.setKey(pageCode);
			child.setLink(pagePath);
			child.setName(pageName);

			if (!map.containsKey(sceneCode)) {
				MenuConfigDto menuConfigDto = new MenuConfigDto();
				menuConfigDto.setKey(sceneCode);
				menuConfigDto.setLink(sceneCode);
				menuConfigDto.setName(sceneName);
				map.put(sceneCode, menuConfigDto);
				menuConfigDtoList.add(menuConfigDto);
			}
			MenuConfigDto menuConfigDto = map.getOrDefault(sceneCode, new MenuConfigDto());
			List<MenuConfigDto> children = Optional.ofNullable(menuConfigDto.getChildren()).orElse(new ArrayList<>());
			children.add(child);
			menuConfigDto.setChildren(children);
		}
		String content = ResourceUtil.readUtf8Str(ProjectConstants.WEB_CLASSPATH + ProjectConstants.MENU_CONFIG_JS);
		content = content.replace("${asideMenuConfig}", JSONUtil.toJsonStr(menuConfigDtoList)).replace("${name}",
				projectName);
		return content;
	}

}
