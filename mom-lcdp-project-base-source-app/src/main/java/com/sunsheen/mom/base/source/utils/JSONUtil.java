package com.sunsheen.mom.base.source.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class JSONUtil {

    private static String getLevelStr(int level) {
        StringBuffer levelStr = new StringBuffer();
        for (int levelI = 0; levelI < level; levelI++) {
            levelStr.append("\t");
        }
        return levelStr.toString();
    }

    public static boolean jsonWrite(String filePath, String jsonStr, boolean isAppend) {
        //文件不存在则级联创建
        File targetFile = new File(filePath);
        if (!targetFile.exists()) {
            targetFile.getParentFile().mkdirs();
        }
        int level = 0;
        //存放格式化的json字符串
        StringBuffer jsonForMatStr = new StringBuffer();
        for (int index = 0; index < jsonStr.length(); index++)//将字符串中的字符逐个按行输出
        {
            //获取s中的每个字符
            char c = jsonStr.charAt(index);
            //level大于0并且jsonForMatStr中的最后一个字符为\n,jsonForMatStr加入\t
            if (level > 0 && '\n' == jsonForMatStr.charAt(jsonForMatStr.length() - 1)) {
                jsonForMatStr.append(getLevelStr(level));
//                System.out.println("123"+jsonForMatStr);
            }
            //遇到"{"和"["要增加空格和换行，遇到"}"和"]"要减少空格，以对应，遇到","要换行
            switch (c) {
                case '{':
                case '[':
                    jsonForMatStr.append(c + "\n");
                    level++;
                    break;
                case ',':
                    jsonForMatStr.append(c + "\n");
                    break;
                case '}':
                case ']':
                    jsonForMatStr.append("\n");
                    level--;
                    jsonForMatStr.append(getLevelStr(level));
                    jsonForMatStr.append(c);
                    break;
                default:
                    jsonForMatStr.append(c);
                    break;
            }
        }
        return write(filePath, jsonForMatStr, isAppend);
    }

    /**
     * 写入文件
     */
    private static boolean write(String filePath, StringBuffer val, boolean isAppend) {
        FileOutputStream stream = null;
        OutputStreamWriter os = null;
        try {

            File file = new File(filePath);
            if (!file.exists()) {

                file.createNewFile();
            }
            stream = new FileOutputStream(file, isAppend);
            os = new OutputStreamWriter(stream);
            os.write((val + (System.getProperty("line.separator"))));
            os.flush();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
            // TODO: handle exception
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    return false;
                }
            }
            if (os != null) {
                try {
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    return false;
                }
            }
        }
    }
//    public static JSONObject dealJson(String jsonStr){
//        //json字符串处理
//        jsonStr=jsonStr.replaceAll ("\\\n","").replaceAll ("\\\t","");
//        jsonStr=jsonStr.replaceAll ("\\\\n","").replaceAll ("\\\\t","");
//        jsonStr=jsonStr.replaceAll ("\"\\{","{").replaceAll ("}\\\"","}");
//        jsonStr=jsonStr.trim ().replaceAll (";}",";}\"");
//        jsonStr=jsonStr.replaceAll (";\\\\\n}",";\\\\\n}\"");
//        jsonStr=jsonStr.replaceAll ("\\\\\"","'");
//        jsonStr=jsonStr.replaceAll ("\\\\","");
//        jsonStr=jsonStr.replaceAll ("null","\"null\"");
//        return JSONObject.fromObject (jsonStr);
//    }
}