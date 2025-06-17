package com.sunsheen.mom.generate.controller.project.factory;

import com.sunsheen.mom.generate.annotation.CheckHealth;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ws
 */
@CheckHealth
@Tag(name = "工厂视图管理")
@RestController
@RequestMapping("factory-view")
public class FactoryViewController {

}
