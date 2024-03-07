package com.sunsheen.mom.base.source.service;


import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.pojo.entity.NotificationMessage;
import jakarta.annotation.Resource;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

@ServerEndpoint(value = "/ws/notification/{openId}")
@Component
public class WebSocketServer {
    private static RedisTemplate<String, LinkedBlockingQueue<NotificationMessage>> redisTemplate;
    private static CommonParameterCfg commonParameterCfg;
//    private static NotificationRepository notificationRepository;

    private final static String WEBSOCKET_PREFIX = "websocket-openId-";


    private static Logger log = LoggerFactory.getLogger(WebSocketServer.class);
    private static final AtomicInteger OnlineCount = new AtomicInteger(0);
    // concurrent包的线程安全Set，用来存放每个客户端对应的Session对象。
    private static CopyOnWriteArraySet<Session> SessionSet = new CopyOnWriteArraySet<Session>();
    public static Map<String, Session> currSessionMap = new ConcurrentHashMap<>();

    @Resource
    public void setRedisTemplate(RedisTemplate<String, LinkedBlockingQueue<NotificationMessage>> redisTemplate) {
        WebSocketServer.redisTemplate = redisTemplate;
    }

    @Resource
    public void setCommonParameterCfg(CommonParameterCfg commonParameterCfg) {
        WebSocketServer.commonParameterCfg = commonParameterCfg;
    }

//    @Resource
//    public void setNotificationRepository(NotificationRepository notificationRepository) {
////        WebSocketServer.notificationRepository = notificationRepository;
//    }

    /**
     * @return void || created at 2023/7/11 9:21
     * @author LQ
     * @Describe 连接建立成功调用的方法
     * @params [openId, session] openId基本为用户的账号，可以此来关联存储桶的名称，以
     */
    @OnOpen
    public void onOpen(@PathParam(value = "openId") String openId, Session session) throws IOException {
        SessionSet.add(session);
        currSessionMap.put(commonParameterCfg.getWebsocketPrefix() + openId, session);
        int cnt = OnlineCount.incrementAndGet(); // 在线数加1
        log.info("有连接加入，当前连接数为：{}", cnt);
        LinkedBlockingQueue<NotificationMessage> messageQueue = redisTemplate.opsForValue().get(commonParameterCfg.getWebsocketBackMessage() + openId);
        while (!messageQueue.isEmpty()) {
            //取出队列中的数据
            NotificationMessage message = messageQueue.poll();
            sendMessage(session, "Event " + message.getEvent() + " occurred at " + message.getHappenTime() + " for " + message.getBucketName() + " user:" + message.getOperateUser() + " operated /" + message.getObjectName());
//            notificationRepository.save(message);
        }
        //队列读完之后再重写入redis中
        redisTemplate.opsForValue().set(commonParameterCfg.getWebsocketBackMessage() + openId, messageQueue);
//        System.out.println(messageQueue.isEmpty());

    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(Session session) {
        SessionSet.remove(session);
        int cnt = OnlineCount.decrementAndGet();
        log.info("有连接关闭，当前连接数为：{}", cnt);
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("来自客户端的消息：{}", message);
        // SendMessage(session, "收到消息，消息内容："+message);

    }

    /**
     * 出现错误
     *
     * @param session
     * @param error
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("发生错误：{}，Session ID： {}", error.getMessage(), session.getId());
        error.printStackTrace();
    }

    /**
     * 发送消息，实践表明，每次浏览器刷新，session会发生变化。
     *
     * @param session
     * @param message
     */
    public static void sendMessage(Session session, String message) {
        try {
            synchronized (session) {

                session.getBasicRemote().sendText(message);

            }

        } catch (IOException e) {
            log.error("发送消息出错：{}", e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 群发消息
     *
     * @param message
     * @throws IOException
     */
    public static void broadCastInfo(String message) throws IOException {
        for (Session session : SessionSet) {
            if (session.isOpen()) {
                sendMessage(session, message);
            }
        }
    }

    /**
     * 指定Session发送消息
     *
     * @param sessionId
     * @param message
     * @throws IOException
     */
    public static void SendMessage(String message, String sessionId) throws IOException {
        Session session = null;
        for (Session s : SessionSet) {
            if (s.getId().equals(sessionId)) {
                session = s;
                break;
            }
        }
        if (session != null) {
            sendMessage(session, message);
        } else {
            log.warn("没有找到你指定ID的会话：{}", sessionId);
        }
    }

}