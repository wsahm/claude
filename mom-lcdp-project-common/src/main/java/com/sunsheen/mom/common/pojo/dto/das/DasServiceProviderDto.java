package com.sunsheen.mom.common.pojo.dto.das;

import java.util.List;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DasServiceProviderDto {

	private String appId;

	private String appName;

	private String appCode;

	private String ip;

	private Integer port;

	private List<DasServiceProviderDto.ApiInfo> rest;

	private List<DasServiceProviderDto.ApiInfo> websocket;

	private List<DasServiceProviderDto.ApiInfo> rpc;
	
	private List<DasServiceProviderDto.ApiInfo> component;

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class ApiInfo {
		private String id;

		private String name;

		private String interfaceName;

		private String descrip;

		private String version;
		
		private String status;
		
		private String show;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof DasServiceProviderDto that))
			return false;
		return Objects.equals(appCode, that.appCode);
	}

	@Override
	public int hashCode() {
		return Objects.hash(appCode);
	}
}
