/**
 *
 */
package com.sunsheen.mom.task.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;

/**
 * @author zhengfan
 * @date 2024年3月11日
 */
@RestController
@RequestMapping("/")
public class SystemController {
	
	@GetMapping("/health")
	public Entity health() {
		return Entity.ok();
	}

}
