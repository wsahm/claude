package com.sunsheen.mom.design.util;

import java.security.SecureRandom;

public class DesignUtils {
    private static final String ALLOWED_CHARACTERS = "0123456789_ABCDEFGHIJKLMNOPQRSTUVWXYZ-abcdefghijklmnopqrstuvwxyz";
    private static final int ID_LENGTH = 8; // 可根据需要调整ID长度
    private static final SecureRandom random = new SecureRandom();
    public static String generateId() {
        StringBuilder idBuilder = new StringBuilder(ID_LENGTH);
        for (int i = 0; i < ID_LENGTH; i++) {
            int randomIndex = random.nextInt(ALLOWED_CHARACTERS.length());
            idBuilder.append(ALLOWED_CHARACTERS.charAt(randomIndex));
        }
        return idBuilder.toString();
        /// todo id:MVSHMnPnXgHZaGsHVAMP-1 id:v5I96XxRX_NAjrIZPnwR-0
        /// drawio的图元 应该参考以上id的格式生成
    }
}
