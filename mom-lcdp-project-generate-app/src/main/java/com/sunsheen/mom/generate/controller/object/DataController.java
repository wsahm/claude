
package com.sunsheen.mom.generate.controller.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataCreateDto;
import com.sunsheen.mom.generate.service.object.DataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据对象")
@RestController
@RequestMapping("object/data")
public class DataController {

    private final DataService dataService;

    public DataController(DataService dataService) {
        this.dataService = dataService;
    }

    @Operation(summary = "获取所有数据对象")
    @GetMapping("all")
    public Restful getInService(@RequestParam String projectName, @RequestParam String fullPath) {
        return dataService.getAll(projectName, fullPath);
    }

    @Operation(summary = "创建数据对象")
    @PostMapping("create")
    public Restful createInService(@RequestBody DataCreateDto dataCreateDto) {
        return dataService.create(dataCreateDto);
    }

    @Operation(summary = "修改数据对象")
    @PutMapping("update")
    public Restful updateInService(@RequestBody DataCreateDto dataCreateDto) {
        return dataService.update(dataCreateDto);
    }
}
