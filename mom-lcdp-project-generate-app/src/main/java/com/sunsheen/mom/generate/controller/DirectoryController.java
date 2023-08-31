package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectDirectorDto;
import com.sunsheen.mom.generate.service.DirectorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "工程目录管理")
@RestController
@RequestMapping("directory")
public class DirectoryController {

    private final DirectorService directorService;

    public DirectoryController(DirectorService directorService) {
        this.directorService = directorService;
    }

    @Operation(summary = "添加工程目录结构")
    @PostMapping("create")
    public Restful directory(@RequestBody ProjectDirectorDto projectDirectorDto) {
        return directorService.add(projectDirectorDto);
    }

    @Operation(summary = "删除工程目录指定目录")
    @DeleteMapping("delete")
    public Restful delete(@RequestBody ProjectDirectorDto projectDirectorDto) {
        return directorService.delete(projectDirectorDto);
    }

    @Operation(summary = "修改工程目录的名字")
    @PostMapping("update")
    public Restful update(ProjectDirectorDto projectDirectorDto) {
        return directorService.update(projectDirectorDto);
    }

}
