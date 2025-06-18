package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ObjectData {
	List<RoleMetadata> role;
	List<DataMetadata> data;
	List<ServiceMetadata> service;
}