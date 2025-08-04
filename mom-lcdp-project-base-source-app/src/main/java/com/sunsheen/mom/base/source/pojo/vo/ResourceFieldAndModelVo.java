package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.FieldAndModel;
import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResourceFieldAndModelVo {

	@Id
	private String id;

	// 物质编码
	private String code;

	// 名称
	private String name;

	// 描述
	private String description;

	// 存储路径
	private String bucket;

	// 文件名
	private String fileName;

	// mrc的json
	private String mrcJson;

	private List<FieldAndModel> fieldAndModelVos;

	// 类型
	@ManyToOne
	private ResourceType resourceType;

	// 版本
	private String version;

	// 图标
	private String icon;

	// 所有者的id
	private String creator;

	private Long updateTime;

	private Long createTime;

	@ManyToOne
	private Industry industry;

	@Comment("是否启用，Y启用，N停用")
	private String enabled;

	@Comment("扩展字段")
	private String attachmentsValue;

	@Comment("资源来源")
	private String origin = ResourceOriginEnums.WEB.getValue();

	// 此字段不会加入数据库,此字段算是临时使用
	// 表示父级的物质编码
	@Transient
	private String belong;

	@Transient
	private Map<String, Object> attachments;

	@Transient
	private ObjectDataMetadata objectDataMetadata;





//	@Comment("构件类型")
//	@Column(name = "type_component")
//	private String typeComponent;

//	@Comment("参数及返回值")
//	@Column(name = "parameter_and_return")
//	private String parameterAndReturn;

//	@Comment("仅构件使用的双亲id")
//	@Column(name = "component_parent_id")
//	private String componentParentId;

//	@Comment("仅页面构件使用的<何时使用>")
//	@Column(name = "when_to_use")
//	private String whenToUse;

//	@Comment("服务装配树")
//	@Column(name = "service_tree")
//	private String ServiceTree;
}
