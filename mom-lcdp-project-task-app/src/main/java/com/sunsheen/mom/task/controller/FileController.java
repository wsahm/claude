package com.sunsheen.mom.task.controller;

import java.io.File;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.Map;

import com.sunsheen.mom.task.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.task.utils.Result;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpStatus;
/**
 * 
 * @author xiangwei，zhegnfan
 * @Date 2023年4月13日
 * @Type FileController
 */
@RestController
@CrossOrigin
@RequestMapping("/file")
public class FileController {
    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

	private static final String WINDOWS="windows";
    /**
     * 项目端口
     */
    @Value("${server.port}")
    public String port;

    /**
     * 项目路径
     */
    @Value("${server.servlet.context-path}")
    public String contextPath;
    /**
     * 上传路径
     */
    @Value("${file.uploadFolder:\"\"}")
    private String uploadFolder;

    @PostMapping("upload")
    public Result upload(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return new Result(HttpStatus.HTTP_NO_CONTENT, "未接收到文件", null);
        }
        String originalFilename = file.getOriginalFilename();
        // 文件后缀 例如：.png
        assert originalFilename != null;
        String fileSuffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        // uuid 生成文件名
        String uuid = String.valueOf(IdUtil.getSnowflakeNextIdStr());
        // 新的文件名，使用uuid生成文件名
        String fileName = uuid + fileSuffix;
        // 创建新的文件
        File fileExist = new File(uploadFolder);
        // 文件夹不存在，则新建
        if (!fileExist.exists()) {
            fileExist.mkdirs();
        }
        // 获取文件对象
        File file1 = new File(uploadFolder, fileName);
        // 完成文件的上传
        file.transferTo(file1);
        //可访问url
        String url = "http://" + getLocalIp() + ":" + port + contextPath + "/upload/" + fileName;
        return new Result(HttpStatus.HTTP_OK, "上传成功", url);
    }
    /**
     * 获取ip值
     * @return
     */
    private static String getLocalIp()   {
        String ip = "";
        try {
        	if (isWindows()) {
        		//ip和电脑名
                InetAddress inetAddress = Inet4Address.getLocalHost();
                ip = inetAddress.getHostAddress();
                return ip;
            } 
        	
            for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces(); en.hasMoreElements(); ) {
                NetworkInterface intf = en.nextElement();
                String name = intf.getName();
                if (!name.contains("docker") && !name.contains("lo")) {
                    for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses(); enumIpAddr.hasMoreElements(); ) {
                        InetAddress inetAddress = enumIpAddr.nextElement();
                        if (!inetAddress.isLoopbackAddress()) {
                            String ipaddress = inetAddress.getHostAddress().toString();
                            if (!ipaddress.contains("::") && !ipaddress.contains("0:0:") && !ipaddress.contains("fe80")) {
                                ip = ipaddress;
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return ip;
    }
    
    private static boolean isWindows() {
        boolean isWindows = false;
        String osName = System.getProperty("os.name");
        if (osName.toLowerCase().indexOf(WINDOWS) > -1) {
            isWindows = true;
        }
        return isWindows;
    }

    @PostMapping("/addFile")
    public Result addFile(@RequestParam("file") MultipartFile file, @RequestParam("fileDesc") String fileDesc,
                          @RequestParam("fileType") String fileType, @RequestParam("uploadAccount") String uploadAccount,
                          @RequestParam("relateTableName") String relateTableName, @RequestParam("relateId") String relateId,
                          @RequestParam("projectId") String projectId) throws Exception {
        return fileService.addFile(file, fileDesc, fileType, uploadAccount, relateTableName, relateId, projectId);
    }

    @PostMapping("/updateFile")
    public Result updateFile(@RequestParam("uploadAccount") String uploadAccount, @RequestParam("fileId") String fileId,
                            @RequestParam("file") MultipartFile file, @RequestParam("fileDesc") String fileDesc) throws IOException {
        return fileService.updateFile(uploadAccount, fileId, file, fileDesc);
    }

    @PostMapping("/getFileByRelateId")
    public Result getFileByRelateId(@RequestBody Map<String, Object> param) {
        return fileService.getFileByRelateId(param);
    }

    @PostMapping("/getFileByCondition")
    public Result getFileByCondition(@RequestBody Map<String, Object> param) {
        return fileService.getFileByCondition(param);
    }

    @GetMapping("/getFileByFileCode")
    public Result getFileByFileCode(@RequestParam("fileCode") String fileCode) {
        return fileService.getFileByFileCode(fileCode);
    }

    @DeleteMapping("/deleteFileById")
    public Result deleteFileById(@RequestParam("fileId") String fileId) {
        return fileService.deleteFileById(fileId);
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam("fileId") String fileId, HttpServletRequest request) {
        return fileService.downloadFile(fileId, request);
    }
}
