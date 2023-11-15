/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.project;

import java.io.File;
import java.nio.file.Paths;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;

/**
 * @author zhengfan
 * @date 2023年11月14日
 */
public class CreateProjectUtil {
	
	/**
     * 写入工程描述信息
     */
    public static void writeDotProject(String rootPath, ProjectCreateDto projectCreateDto) {
        File file = Paths.get(rootPath, projectCreateDto.getProjectName(), ProjectConstants.DOT_BUSINESS,
                ProjectConstants.DOT_PROJECT).toFile();
        FileUtil.writeString(JSON.toJSONString(projectCreateDto), file, CharsetUtil.CHARSET_UTF_8);
    }
}
