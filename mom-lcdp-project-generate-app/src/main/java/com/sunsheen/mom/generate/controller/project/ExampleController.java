//package com.sunsheen.mom.generate.controller.project;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.annotation.CheckHealth;
//import com.sunsheen.mom.generate.service.ExampleService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.web.bind.annotation.*;
//
//
//@Tag(name = "示例工程")
//@RestController
//@RequestMapping("/example")
//@CheckHealth
//public class ExampleController {
//
//    private final ExampleService exampleService;
//
//    public ExampleController(ExampleService exampleService) {
//        this.exampleService = exampleService;
//    }
//
//    @Operation(summary = "获取示例工程")
//    @GetMapping("view")
//    public Restful getExampleAndView(HttpServletRequest request, @RequestParam("type") String type,
//                                     @RequestParam(name = "nodeCode", required = false) String nodeCode) {
//        return exampleService.getExampleAndView(request.getRemoteAddr(), type, nodeCode);
//    }
//
//    @Operation(summary = "项目还原")
//    @PostMapping("reset")
//    public Restful reset(HttpServletRequest request) {
//        return exampleService.reset(request.getRemoteAddr());
//    }
//
//    @Operation(summary = "读取示例工程的页面")
//    @GetMapping("page")
//    public Restful getPage(HttpServletRequest request, @RequestParam("code") String code) {
//        return exampleService.getPage(request.getRemoteAddr(), code);
//    }
//
//    @Operation(summary = "读取示例工程的页面逻辑流")
//    @GetMapping("page-flow")
//    public Restful getPageFlow(HttpServletRequest request, @RequestParam("code") String code) {
//        return exampleService.getPageFlow(request.getRemoteAddr(), code);
//    }
//}
