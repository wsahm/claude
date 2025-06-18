package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.entity.Maven;
import com.sunsheen.mom.base.source.service.MavenService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("maven")
public class MavenController {

	@Autowired
	private MavenService mavenService;

	/**
	 * 添加maven坐标
	 *
	 * @return
	 */
	@PostMapping("add")
	public Restful add(@RequestBody Maven mavenDto) {
		return mavenService.add(mavenDto);
	}

	/**
	 * 获取所有构件
	 *
	 * @return
	 */
	@GetMapping("all")
	public Restful all() {
		return mavenService.all();
	}

	@GetMapping("find")
	public Restful<List<Maven>> findAll(BaseLimitDto limitDto) {
		return mavenService.find(limitDto);
	}

	/**
	 * 修改Maven坐标信息
	 *
	 * @param maven
	 * @return
	 */
	@PutMapping("modify")
	public Restful modify(@RequestBody Maven maven) {
		return mavenService.modify(maven);
	}


	@DeleteMapping("delete")
	public Restful delete(@RequestBody String[] ids) {
		return mavenService.delete(ids);
	}
}
