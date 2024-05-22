package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.task.service.MessageService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/notifications")
public class MessageController {
    @Resource
    private MessageService messageService;

    @MessageMapping("/notifications")
    @SendToUser("/queue/notifications")
    public String sendNotification(String message) {
        return message;
    }

    @MessageMapping("/broadcast")
    @SendTo("/topic/notifications")
    public String broadcastNotification(String message) {
        return message;
    }

    @GetMapping("/unread")
    public Result getUnreadNotifications(@RequestParam("receiverAccount") String receiverAccount) {
        return new Result(200, "查询成功", messageService.getUnreadMessage(receiverAccount));
    }

    @GetMapping("/all")
    public Result getAllNotifications(@RequestParam("receiverAccount") String receiverAccount) {
        return new Result(200, "查询成功", messageService.getAllMessage(receiverAccount));
    }

    @GetMapping("/findById")
    public Result getNotificationById(@RequestParam("messageId") String messageId) {
        return new Result(200, "查询成功", messageService.getMessageById(messageId));
    }

    @PostMapping("/send")
    public Result sendNotification(@RequestBody Map<String, String> request) {
        String receiverAccount = request.get("receiverAccount");
        String messageContent = request.get("messageContent");
        messageService.sendMessage(receiverAccount, messageContent);
        return new Result(200, "发送成功", null);
    }

    @PutMapping("/markAsRead")
    public Result markAsRead(@RequestParam("messageId") String messageId) {
        messageService.markAsRead(messageId);
        return new Result(200, "标记成功", null);
    }

    @PutMapping("/markAllAsRead")
    public Result markAllAsRead(@RequestParam("receiverAccount") String receiverAccount) {
        messageService.markAllAsRead(receiverAccount);
        return new Result(200, "标记成功", null);
    }
}
