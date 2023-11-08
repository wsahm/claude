/**
 *
 */
package com.sunsheen.mom.generate.test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.sunsheen.mom.generate.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata.Meta;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata.Reference;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2023年11月8日
 */
public class GenerateDomainInfoTest {
	@Test
	public void generateDomainDomnInfoTest() {
		HttpResponse response = HttpRequest.get("http://sslq.gnway.cc:8000/api/tree/from/domn?condition=&fromScene=Y&domainType=normal_iso").execute();
		Map<String,Object> map = JSONUtil.toBean(response.body(), Map.class);
		JSONArray jsonArray = (JSONArray) map.get("data");
		List<Map> domainList = JSONUtil.toList(jsonArray, Map.class);
		List<DomainMetadata> resultList = new ArrayList<>();
		
		for (Map<String, Object> domain:domainList) {
			// 设置域
//			DomainMetadata domainMetadata = new DomainMetadata();
//			Meta meta = new Meta();
//			domainMetadata.setMeta(meta);
//			
//			meta.setCode(domain.get("code").toString());
//			meta.setName(domain.get("name").toString());
//			meta.setVersion(domain.get("version").toString());
//			meta.setDescribe(domain.get("desc").toString());
//			resultList.add(domainMetadata);
		    JSONArray childrenArray = (JSONArray) domain.get("children");
		    if (childrenArray == null) {
		    	continue;
		    }
		    List<Map> subDomainList = JSONUtil.toList(childrenArray, Map.class);
		    for (Map<String, Object> subDomain: subDomainList) {
		    	DomainMetadata subDomainMetadata = new DomainMetadata();
				Meta subMeta = new Meta();
				Reference subReference = new Reference();
				subDomainMetadata.setMeta(subMeta);
				subDomainMetadata.setReference(subReference);
				// 设置reference
				subReference.setBelong(domain.get("code").toString());
				// 设置meta
				subMeta.setCode(subDomain.get("code").toString());
				subMeta.setName(subDomain.get("name").toString());
				subMeta.setVersion(subDomain.get("version").toString());
				subMeta.setDescribe(subDomain.get("desc").toString());
				resultList.add(subDomainMetadata);
		    }	
		}
		String jsonResult = JSONUtil.toJsonStr(resultList);
		
		FileUtil.writeUtf8String(jsonResult, FileUtil.touch("E:\\hearken-workspace\\mom-lcdp\\mom-lcdp-front\\domain.info.json"));
		
		
	}

}
