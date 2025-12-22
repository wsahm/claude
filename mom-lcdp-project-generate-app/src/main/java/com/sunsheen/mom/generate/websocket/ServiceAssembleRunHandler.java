package com.sunsheen.mom.generate.websocket;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.system.SystemUtil;
import com.sunsheen.jfids.das.spring.common.Const;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.ProcessUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.api.DasGatewayApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.gateway.AddRouteDto;
import com.sunsheen.mom.generate.pojo.dto.gateway.DeleteRouteDto;
import com.sunsheen.mom.generate.pojo.dto.gateway.GateResourceDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.tj.client.utils.SpringContextUtils;
import jakarta.annotation.Resource;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 服务装配运行处理类
 * @author ws
 */
@Slf4j
@Component
@ServerEndpoint(value = "/service-assemble/run-logs/{projectName}")
public class ServiceAssembleRunHandler{
    // 存储所有会话的进程（会话ID -> 进程）
    private static final Map<String, Process> SESSION_PROCESS_MAP = new ConcurrentHashMap<>();
    // 标记日志读取线程是否应继续运行
    private static final Map<String, AtomicBoolean> SESSION_RUNNING_FLAG = new ConcurrentHashMap<>();
    // 存储所有会话的端口号（会话ID -> 端口号）
    private static final Map<String, Map<String, String>> SESSION_PARAMS_MAP = new ConcurrentHashMap<>();

    private static final ExecutorService executorService = new ThreadPoolExecutor(5,
            20,
            5L, TimeUnit.MINUTES,
            new ArrayBlockingQueue<>(100),
            new ThreadPoolExecutor.CallerRunsPolicy());

    private static final Pattern PORT_PATTERN = Pattern.compile("(Tomcat|Netty) started on port (\\d+)");
    private static final Pattern CONTEXT_PATTERN = Pattern.compile("with context path '([^']*)'");

    @OnOpen
    public void onOpen(Session session, @PathParam("projectName") String projectName) {
        log.info("WebSocket连接已建立: sessionId={}, projectName={}", session.getId(), projectName);
        try {
            // 启动JAR进程
            startJarProcess(session, projectName);
        } catch (Exception e) {
            log.error("启动JAR进程失败", e);
            sendErrorMessage(session, "启动JAR进程失败: " + e.getMessage());
            closeSession(session, CloseReason.CloseCodes.CANNOT_ACCEPT, e.getMessage());
        }
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        log.debug("收到客户端消息: {}", message);
        // 如果需要处理客户端发来的命令，可以在这里添加处理逻辑
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        log.info("WebSocket连接关闭: sessionId={}, reason={}", session.getId(), reason);
        stopJarProcess(session.getId());
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("WebSocket错误: sessionId={}", session.getId(), throwable);
        stopJarProcess(session.getId());
        closeSession(session, CloseReason.CloseCodes.UNEXPECTED_CONDITION, throwable.getMessage());
    }

    private void startJarProcess(Session session, String projectName) {
        String rootPath = SpringContextUtils.getBean(ProjectConstants.ROOT_PATH, String.class);
        try {
            // 指定工作目录
            String targetPath = PathFactory.getProjectBackendWorkTargetPath(rootPath, projectName);
            File workDir = new File(targetPath);

            // 检查目录是否存在
            if (!workDir.exists() || !workDir.isDirectory()) {
                String errorMsg = "打包后的target目录不存在: " + targetPath;
                log.error(errorMsg);
                sendErrorMessage(session, errorMsg);
                closeSession(session, CloseReason.CloseCodes.CANNOT_ACCEPT, errorMsg);
                return;
            }
            // 找到jar包名称
            File jarFile = new File("");
            for (File file : FileUtil.ls(workDir)) {
                if (file.isFile() && file.getName().endsWith("-exec.jar")) {
                    jarFile = file;
                    break;
                }
            }
            if (!jarFile.exists()) {
                String errorMsg = "打包后的target目录下不存在可执行包: " + targetPath;
                log.error(errorMsg);
                sendErrorMessage(session, errorMsg);
                closeSession(session, CloseReason.CloseCodes.CANNOT_ACCEPT, errorMsg);
                return;
            }
            DasGatewayApi dasGatewayApi = SpringContextUtils.getBean(DasGatewayApi.class);
            DasResponse<List<GateResourceDto>> resp = dasGatewayApi.gatewayList("", "");
            if (!resp.getStatus()) {
                String errorMsg = "获取网关列表失败，原因：" + resp.getMsg();
                log.error(errorMsg);
                sendErrorMessage(session, errorMsg);
                closeSession(session, CloseReason.CloseCodes.CANNOT_ACCEPT, errorMsg);
                return;
            }
            String gatewayId = resp.getData().getFirst().getAppId();

            log.info("启动JAR进程: project={}, path={}", projectName, jarFile.getAbsolutePath());
            sendMessage(session, "[INFO] 正在启动服务: " + projectName);

            // 创建ProcessBuilder
            ProcessBuilder builder = new ProcessBuilder();
            if (SystemUtil.getOsInfo().isWindows()) {
                builder.command("cmd.exe", "/c", "java -Ddas.application.registry.client.enabled=false -jar " + jarFile.getName());
            }else {
                builder.command("/bin/bash", "-c", "java -Ddas.application.registry.client.enabled=false -jar " + jarFile.getName());
            }
            builder.directory(workDir);
            builder.redirectErrorStream(true);
            Process process = builder.start();
            SESSION_PROCESS_MAP.put(session.getId(), process);
            SESSION_RUNNING_FLAG.put(session.getId(), new AtomicBoolean(true));
            // 异步读取日志
            executorService.execute(() -> {
                AtomicBoolean running = SESSION_RUNNING_FLAG.get(session.getId());
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    String line;
                    String port = "未知端口";
                    String contextPath = "";
                    boolean addressInfoSent = false;
                    while (running.get() && (line = reader.readLine()) != null) {
                        sendMessage(session, line);
                        // 匹配端口和上下文路径
                        // 提取端口
                        Matcher portMatcher = PORT_PATTERN.matcher(line);
                        if (portMatcher.find()) {
                            port = portMatcher.group(2);
                        }

                        // 提取上下文路径
                        Matcher contextMatcher = CONTEXT_PATTERN.matcher(line);
                        if (contextMatcher.find()) {
                            contextPath = contextMatcher.group(1);
                        }
                        if ("未知端口".equals(port) || "".equals(contextPath) || addressInfoSent) {
                            continue;
                        }
                        // 获取本机ip
                        String address = Const.PROVIDER_ADDRESS;
                        String appCode = StrUtil.getPrimaryKey();
                        String restPrefix = contextPath + "-" + RandomUtil.randomString(6);
                        // 记录服务的信息
                        SESSION_PARAMS_MAP.put(session.getId(), Map.of("address", address, "port", port,
                                "contextPath", contextPath, "gatewayId", gatewayId,
                                "appCode", appCode));
                        // 向网关中添加映射
                        AddRouteDto addRouteDto = new AddRouteDto();
                        addRouteDto.setAppCode(appCode);
                        addRouteDto.setGatewayAppId(gatewayId);
                        addRouteDto.setDestination("http://" + address + ":" + port + contextPath);
                        addRouteDto.setRestPrefix(restPrefix);
                        DasResponse<String> response = dasGatewayApi.addRoute(addRouteDto, "", "");

                        String gatewayUrl = SpringContextUtils.getBean(GlobalProperties.class).getGateway().getUrl();
                        sendMessage(session, "[INFO] 服务访问地址: #{" + gatewayUrl + restPrefix + "}");
                        addressInfoSent = true;
                    }
                    // 进程正常结束
                    int exitCode = process.waitFor();
                    if (exitCode != 0) {
                        sendErrorMessage(session, "进程异常退出，退出码: " + exitCode);
                    }
                    sendMessage(session, "[INFO] 服务已停止");
                } catch (IOException | InterruptedException e) {
                    log.error("读取进程输出时出错", e);
                    sendErrorMessage(session, "读取日志失败: " + e.getMessage());
                } finally {
                    closeSession(session, CloseReason.CloseCodes.NORMAL_CLOSURE, "进程结束");
                    SESSION_RUNNING_FLAG.remove(session.getId());
                    SESSION_PARAMS_MAP.remove(session.getId());
                    SESSION_PROCESS_MAP.remove(session.getId());
                }
            });
        } catch (Exception e) {
            log.error("启动JAR进程失败", e);
            sendErrorMessage(session, "启动JAR进程失败: " + e.getMessage());
            closeSession(session, CloseReason.CloseCodes.CANNOT_ACCEPT, e.getMessage());
        }
    }

    private void stopJarProcess(String sessionId) {
        // 设置停止标志
        AtomicBoolean running = SESSION_RUNNING_FLAG.get(sessionId);
        if (running != null) {
            running.set(false);
        }
        Process process = SESSION_PROCESS_MAP.remove(sessionId);
        SESSION_RUNNING_FLAG.remove(sessionId);
        Map<String, String> params = SESSION_PARAMS_MAP.remove(sessionId);
        if (Objects.isNull(process)) {
            return;
        }
        try {
            process.destroy();
            log.info("JAR进程已终止: sessionId={}", sessionId);
            // 等待进程终止
            if (process.isAlive()) {
                boolean terminated = process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
                if (!terminated) {
                    log.warn("进程未能及时终止，强制结束: sessionId={}", sessionId);
                    process.destroyForcibly();
                }
            }
            if (Objects.nonNull(params)) {
                String address = params.get("address");
                String port = params.get("port");
                String contextPath = params.get("contextPath");
                String gatewayId = params.get("gatewayId");
                String appCode = params.get("appCode");
                DeleteRouteDto dto = new DeleteRouteDto("GW001" + appCode+ "@http@" + address + "@" + port, gatewayId);
                DasGatewayApi dasGatewayApi = SpringContextUtils.getBean(DasGatewayApi.class);
                DasResponse<String> response = dasGatewayApi.deleteRoute(dto.getRouteId(), dto.getGatewayId(), "", "");
            }
        }catch (Exception e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
            log.warn("等待进程终止时被中断，强制结束: sessionId={}", sessionId);
            process.destroyForcibly();
            try {
                process.getOutputStream().close();
                process.getErrorStream().close();
                process.getInputStream().close();
            }catch (IOException ioException) {
                log.error("关闭进程流时出错", ioException);
            }
        }
    }

    private static void sendMessage(Session session, String message) {
        if (session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.error("发送WebSocket消息失败", e);
            }
        }
    }

    private static void sendErrorMessage(Session session, String error) {
        String message = "[ERROR] " + error;
        log.error(message);
        sendMessage(session, message);
    }

    private static void closeSession(Session session, CloseReason.CloseCode closeCode, String reason) {
        if (session != null && session.isOpen()) {
            try {
                session.close(new CloseReason(closeCode, reason));
            } catch (IOException e) {
                log.error("关闭WebSocket会话失败", e);
            }
        }
    }

    /**
     * 应用关闭时终止所有进程
     */
    public void terminateAllProcesses() {
        log.info("应用正在关闭，终止所有JAR进程...");

        // 首先关闭所有WebSocket会话
        SESSION_PROCESS_MAP.keySet().forEach(this::stopJarProcess);
    }
}
