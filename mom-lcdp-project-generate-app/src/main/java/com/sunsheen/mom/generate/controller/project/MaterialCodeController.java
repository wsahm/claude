package com.sunsheen.mom.generate.controller.project;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.service.MaterialCodeService;
import com.sunsheen.mom.generate.strategy.impl.code.BizFlowCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.ComponentCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.DataModelCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.DomainCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.FactoryCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.FactoryProcessCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.ObjectCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.PageCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.PageFlowCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.SceneCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.SceneUnitCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.ServiceAssembleCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.SubDomainCodeStrategy;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "物质编码")
@RestController
@RequestMapping("material/code")
@CheckHealth
public class MaterialCodeController {

	private final MaterialCodeService materialCodeService;

	public MaterialCodeController(MaterialCodeService materialCodeService) {
		this.materialCodeService = materialCodeService;
	}
	
	@Operation(summary = "获取工厂的物质编码")
	@GetMapping("factory")
	public Restful<String> factory() {
		return materialCodeService.getCode(FactoryCodeStrategy.class.getAnnotation(Service.class).value());
	}

	@Operation(summary = "获取域的物质编码")
	@GetMapping("domain")
	public Restful<String> domain(@RequestParam("type") String type, @RequestParam("name") String name) {
		return materialCodeService.getCode(DomainCodeStrategy.class.getAnnotation(Service.class).value(), type, name);
	}

	@Operation(summary = "获取子域的物质编码")
	@GetMapping("sub-domain")
	public Restful<String> subDomain(@RequestParam("parentCode") String parentCode, @RequestParam("name") String name,
			@RequestParam("isPlaceholder") String isPlaceholder) {
		return materialCodeService.getCode(SubDomainCodeStrategy.class.getAnnotation(Service.class).value(), parentCode,
				name, isPlaceholder);
	}

	@Operation(summary = "获取场景的物质编码")
	@GetMapping("scene")
	public Restful<String> scene(@RequestParam(name = "parentCode", required = false) String parentCode,
			@RequestParam(name = "bizCode", required = false) String bizCode) {
		return materialCodeService.getCode(SceneCodeStrategy.class.getAnnotation(Service.class).value(), parentCode,
				bizCode);
	}

	@Operation(summary = "获取场景单元的物质编码")
	@GetMapping("scene-unit")
	public Restful<String> sceneUnit(@RequestParam("parentCode") String parentCode,
			@RequestParam(value = "bizCode", required = false) String bizCode) {
		return materialCodeService.getCode(SceneUnitCodeStrategy.class.getAnnotation(Service.class).value(), parentCode,
				bizCode);
	}

	@Operation(summary = "获取页面的物质编码")
	@GetMapping("page")
	public Restful<String> page() {
		return materialCodeService.getCode(PageCodeStrategy.class.getAnnotation(Service.class).value());
	}

	@Operation(summary = "获取页面逻辑流的物质编码")
	@GetMapping("page-flow")
	public Restful<String> pageFlow() {
		return materialCodeService.getCode(PageFlowCodeStrategy.class.getAnnotation(Service.class).value());
	}

	@Operation(summary = "获取数据模型的物质编码")
	@GetMapping("data-model")
	public Restful<String> dataModel() {
		return materialCodeService.getCode(DataModelCodeStrategy.class.getAnnotation(Service.class).value());
	}
	
	@Operation(summary = "获取服务装配的物质编码")
	@GetMapping("service-assemble")
	public Restful<String> serviceAssemble() {
		return materialCodeService.getCode(ServiceAssembleCodeStrategy.class.getAnnotation(Service.class).value());
	}
	
	@Operation(summary = "获取工厂业务流程的物质编码")
	@GetMapping("factory-process")
	public Restful<String> factoryProcess() {
		return materialCodeService.getCode(FactoryProcessCodeStrategy.class.getAnnotation(Service.class).value());
	}

	@Operation(summary = "获取对象(人,机,料,法,环,外部服务,内部服务,数据对象)的物质编码")
	@GetMapping("object")
	public Restful<String> object(@RequestParam("type") String type) {
		return materialCodeService.getCode(ObjectCodeStrategy.class.getAnnotation(Service.class).value(), type);
	}

	@Operation(summary = "获取业务逻辑流的物质编码")
	@GetMapping("biz-flow")
	public Restful<String> bizFlow() {
		return materialCodeService.getCode(BizFlowCodeStrategy.class.getAnnotation(Service.class).value());
	}

	@Operation(summary = "获取构件的物资编码")
	@GetMapping("component")
	public Restful<String> component(@RequestParam("type") String type, @RequestParam("isAlone") String isAlone) {
		return materialCodeService.getCode(ComponentCodeStrategy.class.getAnnotation(Service.class).value(), type,
				isAlone);
	}
}
