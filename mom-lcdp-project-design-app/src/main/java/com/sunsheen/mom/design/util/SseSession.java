package com.sunsheen.mom.design.util;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SseSession {
    /**
     *维护map
     */
    private static final Map<String, SseEmitter> sceneMap = new HashMap<String, SseEmitter>();

    public static SseEmitter AddSse(String taskId){
        SseEmitter sseEmitter = new SseEmitter(300_000L);
        sseEmitter.onCompletion(() -> {
            // 已完成
            System.out.println(taskId + "：已完成，推送服务！");
        });
        sseEmitter.onTimeout(() -> {
            // 超时
            System.out.println(taskId + "：推送服务超时！");
        });
        sseEmitter.onError((t) ->{
            // 错误
            System.out.println(taskId + "：推送服务发生错误！");
        });
        sceneMap.put(taskId, sseEmitter);
        return sseEmitter;
    }

    public static void RemoveSse(String taskId){
        SseEmitter sseEmitter = sceneMap.get(taskId);
        if(sseEmitter != null){
            sceneMap.remove(taskId);
        }
    }

    public static boolean SendSse(String taskId, Object data) {
        SseEmitter sseEmitter = sceneMap.get(taskId);
        if (sseEmitter != null) {
            try {
                sseEmitter.send(SseEmitter.event().data(data));
                return true;
            } catch (IOException e) {
                return false;
            }
        }
        return false;
    }

    public static void completeSse(String taskId){
        SseEmitter sseEmitter = sceneMap.get(taskId);
        if(sseEmitter != null){
            sseEmitter.complete();
        }
    }
}
