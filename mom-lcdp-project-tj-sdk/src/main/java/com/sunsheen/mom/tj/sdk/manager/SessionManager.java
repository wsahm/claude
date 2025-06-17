package com.sunsheen.mom.tj.sdk.manager;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 会话管理
 * @author ws
 */
public class SessionManager {
    private static String SESSION = "";
    public static void setSession(String sessionId) {
        SESSION = sessionId;
    }
    public static String getSession() {
        return SESSION;
    }

    /**
     * 保存Cookie中的会话ID
     * @param headers
     */
    public static void saveSessionCookie(HttpHeaders headers) {
        List<String> cookies = headers.get(HttpHeaders.SET_COOKIE);
        if (cookies != null) {
            // 提取JSESSIONID（根据实际Cookie名称调整）
            SESSION = cookies.stream()
                    .filter(c -> c.startsWith("JSESSIONID="))
                    .findFirst()
                    .orElse(null);
        }
    }
}
