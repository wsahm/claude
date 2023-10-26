package com.sunsheen.mom.generate.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对象->角色的数据实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleMetadata extends BaseMetadata {

    private String id;

    private String name;

    private String type;
}
