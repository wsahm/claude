package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseMetaMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对象->角色的数据实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleMetadata extends BaseMetaMetadata {

    private String id;

    private String name;

    private String type;
}
