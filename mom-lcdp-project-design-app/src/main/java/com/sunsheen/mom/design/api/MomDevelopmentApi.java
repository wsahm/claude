/**
 * 
 */
package com.sunsheen.mom.design.api;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.MomDevTreeNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@FeignClient(name = "momdev", url = "${momdev.url}")
public interface MomDevelopmentApi {
	@GetMapping(value = "/project-manager-vue/recommend-project/recommend",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<Restful<List<MomDevTreeNode>>> getRecommend(@RequestPart("file") MultipartFile file);
}
