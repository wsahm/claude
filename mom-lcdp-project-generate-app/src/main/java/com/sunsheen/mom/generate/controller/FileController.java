package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.service.FileServerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

@Tag(name = "文件管理服务")
@RestController
@RequestMapping("file")
@CheckHealth
public class FileController {

    private FileServerService fileServerService;

    private HttpServletResponse httpServletResponse;

    public FileController(FileServerService fileServerService, HttpServletResponse httpServletResponse) {
        this.fileServerService = fileServerService;
        this.httpServletResponse = httpServletResponse;
    }

    @Operation(summary = "图片上传接口,传入一个文件得到一个“filekey”用于下载")
    @PostMapping("/upload/{bucket}")
    public Restful upload(@PathVariable("bucket") String bucket, @RequestParam("file") MultipartFile file) {
        return fileServerService.upload(bucket, file);
    }

    @Operation(summary = "项目内的图片上传接口,传入一个文件得到一个“filekey”用于下载")
    @PostMapping("/upload/{projectName}/{bucket}")
    public Restful upload(@PathVariable("projectName") String projectName, @PathVariable("bucket") String bucket,
                          @RequestParam("file") MultipartFile file) {
        return fileServerService.upload(projectName, bucket, file);
    }

    @Operation(summary = "根据fileKey获取文件url,通过上面的方法得到的filekey访问得到一个fileUrl，通过这个url下载(访问)文件")
    @GetMapping("/url/{bucket}/{fileKey}")
    public Restful getFileByFileKey(@PathVariable("bucket") String bucket, @PathVariable("fileKey") String fileKey) {
        return fileServerService.getFileByFileKey(bucket, fileKey);
    }

    @Operation(summary = "项目内的图片管理根据fileKey获取文件url,通过上面的方法得到的filekey访问得到一个filerl，通过这个url下载(访问)文件")
    @GetMapping("/url/{projectName}/{bucket}/{fileKey}")
    public Restful getFileByFileKey(@PathVariable("projectName") String projectName, @PathVariable("bucket") String bucket,
                                    @PathVariable("fileKey") String fileKey) {
        return fileServerService.getFileByFileKey(projectName, bucket, fileKey);
    }

    @Operation(summary = "查询项目内指定文件桶内的数据列表")
    @GetMapping("/find/{projectName}/{bucket}")
    public Restful findBucketFileInfo(@PathVariable("projectName") String projectName, @PathVariable("bucket") String bucket) {
        return fileServerService.findBucketFileInfo(projectName, bucket);
    }

    @Operation(summary = "获取项目内文件内容")
    @GetMapping("/{projectName}/{bucket}/{fileKey}")
    public void getProjectFileContent(@PathVariable("projectName") String projectName, @PathVariable("bucket") String bucket,
                                      @PathVariable("fileKey") String fileKey) {
        Restful<File> file = fileServerService.getProjectFileContent(projectName, bucket, fileKey);
        // 创建文件资源
        Resource resource = new FileSystemResource(file.getData());
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileKey);
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);

        try {
            InputStream inputStream = new FileInputStream(file.getData());
            OutputStream outputStream = httpServletResponse.getOutputStream();
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes);
            outputStream.write(bytes);
            outputStream.flush();
            outputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "删除项目内的文件")
    @DeleteMapping("/{projectName}/{bucket}/{fileKey}")
    public Restful delProjectFileContent(@PathVariable("projectName") String projectName, @PathVariable("bucket") String bucket,
                                         @PathVariable("fileKey") String fileKey) {
        return fileServerService.delProjectFileContent(projectName, bucket, fileKey);
    }

    @Operation(summary = "获取默认图标库")
    @GetMapping("/url/default")
    public Restful getDefaultFile() {
        return fileServerService.getDefaultFiles();
    }
}
