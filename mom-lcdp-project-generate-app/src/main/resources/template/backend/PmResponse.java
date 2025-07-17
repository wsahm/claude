package com.sunsheen.mom.${package-name}.pojo.dto;

import lombok.Data;

@Data
public class PmResponse {

	private Integer status;
	private String code;
	private String msg;
	private Long count;
	private Object data;
	private boolean serializeNulls;

	public boolean isSuccess() {
		return 1 == status.intValue();
	}

}