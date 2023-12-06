/**
 * 
 */
package com.sunsheen.mom.generate.pojo.metadata;

import java.util.List;

import com.sunsheen.mom.generate.pojo.metadata.engine.DependencyMetadata;
import com.sunsheen.mom.generate.pojo.metadata.engine.JavaMetadata;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @Date 2023年6月16日
 * @Type EngineMetadataBo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EngineMetadata {
	/**
	 * java元数据信息
	 */
	private JavaMetadata javaMetadata;
	/**
	 * 业务逻辑流的第三方依赖列表
	 */
	private List<DependencyMetadata> denpendencyMetadatas;
}
