package com.sunsheen.mom.devops.utils;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class CreateItemRequest {

    public static void main(String[] args) throws Exception {

        // 设置请求 URL 和用户名/密码
        String requestUrl = "http://ci.das.sunsheen.cn/createItem?name=test_demo";
        String username = "hearken";
        String password = "hearken";

        // 设置请求头
        String contentType = "text/xml";

        // 读取配置文件
        File configFile = new File("E:\\jenkins\\config.xml");
        FileInputStream fileInputStream = new FileInputStream(configFile);
        byte[] configFileBytes = new byte[(int) configFile.length()];
        fileInputStream.read(configFileBytes);
        fileInputStream.close();

        // 创建连接
        URL url = new URL(requestUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // 设置基本认证头
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
        String authHeaderValue = "Basic " + new String(encodedAuth);
        connection.setRequestProperty("Authorization", authHeaderValue);

        // 设置请求头和请求体
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", contentType);
        connection.setDoOutput(true);
        DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
        outputStream.write(configFileBytes);
        outputStream.flush();
        outputStream.close();

        // 获取响应
        int responseCode = connection.getResponseCode();
        BufferedReader responseReader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuffer response = new StringBuffer();
        String line;
        while ((line = responseReader.readLine()) != null) {
            response.append(line);
        }
        responseReader.close();

        // 打印响应
        System.out.println("Response Code: " + responseCode);
        System.out.println("Response Body: " + response.toString());
    }
}

