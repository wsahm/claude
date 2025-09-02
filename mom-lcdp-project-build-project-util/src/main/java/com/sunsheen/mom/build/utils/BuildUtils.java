package com.sunsheen.mom.build.utils;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.system.SystemUtil;
import com.sunsheen.mom.common.exception.DasException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.*;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
public class BuildUtils {
    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(6, 10, 10,
            TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>(1000),
            new ThreadPoolExecutor.DiscardPolicy());

    public static void runCommand(File path, SseEmitter sseEmitter, String command) {
        EXECUTOR.execute(() -> {
            // 创建 ProcessBuilder
            ProcessBuilder builder = new ProcessBuilder();
            builder.directory(path);
            // 判断运行环境
            String charsetName;
            if (SystemUtil.getOsInfo().isWindows()) {
                builder.command("cmd.exe", "/c", command);
                charsetName = CharsetUtil.GBK;
            } else {
                builder.command("/bin/bash", "-c", command);
                charsetName = CharsetUtil.UTF_8;
            }
            try {
                // 开始执行
                Process process = builder.start();
                EXECUTOR.execute(() -> {
                    try {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), charsetName));
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sseEmitter.send(line);
                        }
                    }catch (Exception e) {
                        log.error("获取[{}]INFO日志失败", command, e);
                        process.destroy();
                    }
                });
                EXECUTOR.execute(() -> {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                    try {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sseEmitter.send(line);
                        }
                    }catch (Exception e) {
                        log.error("获取[{}]ERROR日志失败", command, e);
                        process.destroy();
                    }
                });

                // 等待执行完成
                int result = process.waitFor();
                if (result != 0) {
                    throw new DasException("执行命令[" + command + "],程序退出码为：" + result);
                }
            }catch (Exception e) {
                log.error("执行命令[{}]失败", command);
            }finally {
                sseEmitter.complete();
            }
        });
    }
}
