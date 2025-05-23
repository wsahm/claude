/**
 * 
 */
package com.sunsheen.mom.generate.api;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcSceneDto;

/**
 * @author wensong
 */
@FeignClient(name = "momrc", url = "${mom.momrc.url}")
public interface MomrcApi {
	@GetMapping(value = "/version/api/v1/web/mrcScene/tree/{id}")
	ResponseEntity<Restful<List<MrcSceneDto>>> getMrcSceneTree(@PathVariable("id") String id);
}
