package com.sunsheen.mom.generate.utils;

/**
 * 处理包名
 */
public class PackageUtil {
    /**
     * 加工包名
     * @param projectName
     * @return
     */
    public static String sanitizePackageName(String projectName) {
        projectName = projectName.replaceAll("\\.", "");
        String sanitized = projectName.replaceAll("[^a-zA-Z0-9_.]", "");
        if (sanitized.matches("^[0-9].*")) {
            sanitized = sanitized.replaceFirst("^[0-9]+", "");
        }
        return sanitized.isEmpty() ? "unnamed" : sanitized;
    }
}
