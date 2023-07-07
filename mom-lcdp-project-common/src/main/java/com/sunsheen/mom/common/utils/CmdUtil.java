package com.sunsheen.mom.common.utils;

import java.io.*;
import java.nio.charset.StandardCharsets;
/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type CmdUtil
 */
public class CmdUtil {

    public static String cmdByFolder(String[] cmdArray, String folderPath) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(cmdArray);
            processBuilder.directory(new File(folderPath));
            Process process = processBuilder.start();

            // 获取命令执行结果
            InputStream inputStream = process.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

            String line;
            StringBuilder result = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                result.append(line).append(System.lineSeparator());
            }
            return result.toString();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
