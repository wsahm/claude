/**
 * 
 */
package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcSceneDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author wensong
 */
@FeignClient(name = "momrc", url = "${mom.momrc.url}")
public interface MomrcApi {
	@GetMapping(value = "/interface/api/v1/web/mrcScene/tree/{id}")
	ResponseEntity<Restful<List<MrcSceneDto>>> getMrcSceneTree(@PathVariable("id") String id);
}
