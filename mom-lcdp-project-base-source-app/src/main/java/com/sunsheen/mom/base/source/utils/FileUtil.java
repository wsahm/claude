package com.sunsheen.mom.base.source.utils;


import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileUtil {
    private static final Logger log = LoggerFactory.getLogger(FileUtil.class);

    /**
     * 往json文件中写入数据
     *
     * @param jsonPath json文件路径
     * @param inMap    Map类型数据
     * @param flag     写入状态，true表示在文件中追加数据，false表示覆盖文件数据
     * @return 写入文件状态  成功或失败
     */
    public static boolean writeJson(String jsonPath, Map<String, Object> inMap, boolean flag) {
        // Map数据转化为Json，再转换为String
//        String data = net.sf.json.JSONObject.fromObject (inMap).toString();
        String data = JSON.toJSONString(inMap).toString();
        File jsonFile = new File(jsonPath);
        try {
            // 文件不存在就创建文件
            if (!jsonFile.exists()) {
                jsonFile.createNewFile();
            }
            FileWriter fileWriter = new FileWriter(jsonFile.getAbsoluteFile(), flag);
            BufferedWriter bw = new BufferedWriter(fileWriter);
            bw.write(data);
            bw.close();
            return true;
        } catch (IOException e) {
            log.error("文件写入JSON失败", e);
            return false;
        }
    }

    //读取文件夹内文件获取文件名
    public static List<Map> getFiles(String path) {
        List<Map> filesName = new ArrayList<>();
        File file = new File(path);
        File[] tempList = file.listFiles();

        if (tempList != null) {
            for (int i = 0; i < tempList.length; i++) {
                Map jsonObject = new HashMap();
                jsonObject.put("path", tempList[i]);
                jsonObject.put("name", tempList[i].getName());
                jsonObject.put("isfile", tempList[i].isFile());
//                if (tempList[i].isFile()){
//                    filesName.add(tempList[i].toString());
//                    //只有文件名
////                    String fileName = tempList[i].getName();
//                }
                filesName.add(jsonObject);
            }
        } else {
            return null;
        }

        return filesName;
    }

    //根据文件的路径和文件名称创建文件夹
    public static boolean createFolder(String path) throws IOException {
        File file = new File(path);
        try {
            if (file.mkdirs()) {
                return true;
            }
        } catch (Exception e) {
            log.error("文件夹创建失败", e);
            throw new IOException("文件夹创建失败！");
        }
        return false;

    }

    //删除文件夹
    //param folderPath 文件夹完整绝对路径
    public static boolean delFolder(String folderPath) throws IOException {
        try {
            File myFilePath = new File(folderPath);
            if (myFilePath.exists()) {
                File[] files = myFilePath.listFiles();
                for (File file : files) {
                    if (file.isFile()) {
                        //是文件则删除
                        file.delete();
                    } else {
                        //递归删除本文件夹下的文件夹
                        delFolder(file.getPath());
                    }
                }
                //文件夹删除
                myFilePath.delete();
            }
            log.info("删除的目录为", myFilePath.getName());
        } catch (Exception e) {
            log.error("文件夹删除失败", e);
            throw new IOException("文件夹删除失败！");
        }
        return true;
    }

    //根据文件的路径和文件名称创建文件夹
    public static boolean renameFolder(String path, String folename) throws IOException {
        File file = new File(path);
        try {
            if (file.renameTo(new File(folename))) {
                return true;
            }
        } catch (Exception e) {
            log.error("文件夹名称修改失败", e);
            throw new IOException("文件夹名称修改失败！");
        }
        return false;

    }

    //根据文件的路径复制文件夹和文件夹下的文件
    public static boolean copyFolder(String sourceFolderPath, String targetFolderPath, String exceptFold) throws IOException, TransactionalException {
        File sourceFolder = new File(sourceFolderPath);
        if (!sourceFolder.exists()) {
            throw new TransactionalException("目标工程的工作空间不存在");
        }
        String[] sourceFilePathList = sourceFolder.list();
        File targetFolder = new File(targetFolderPath);
        log.info("复制的路径为：{}", targetFolder);
        //判断目标文件夹是否存在,没有则创建
        if (!targetFolder.exists()) {
            targetFolder.mkdirs();
        }
        log.info("文件夹的文件个数为：{}", sourceFilePathList.length);
        try {
            for (String filePath : sourceFilePathList) {
                File tfile = new File(sourceFolderPath + File.separator + filePath);
                //如果为排除的文件则直接跳过
                if (tfile.getName().equals(exceptFold)) {
                    continue;
                }
                if (tfile.isDirectory()) {
                    copyFolder(sourceFolderPath + File.separator + filePath, targetFolderPath + File.separator + filePath, exceptFold);
                }
                if (tfile.isFile()) {
                    log.info("复制的文件名称：{}", tfile.getName());
//                    copyFile(sourceFolderPath , filePath, targetFolderPath , filePath);
                    cn.hutool.core.io.FileUtil.copyFile(sourceFolderPath + File.separator + filePath, targetFolderPath + File.separator + filePath, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            return true;
        } catch (IOException e) {
            log.error("复制文件夹信息出错", e);
            throw new TransactionalException("复制文件夹信息出错");
        }
    }

    //根据文件的路径和文件名称创建文件
    public static boolean createFile(String path, String name) throws IOException {
        File file = new File(path + File.separator + name);
        try {
            if (!file.exists()) {
                //判断是否存在，如果不存在则创建
                File fileParent = file.getParentFile();
                if (!fileParent.exists()) {
                    fileParent.mkdirs();
                }
                file.createNewFile();
                return true;
            }
        } catch (Exception e) {
            throw new IOException("文件创建失败！");
        }
        return false;

    }

    //根据文件的路径和文件名称删除文件
    public static boolean delFile(String path, String name) throws IOException {
        File file = new File(path + File.separator + name);
        try {
            if (file.exists()) {
                return file.delete();
            }
        } catch (Exception e) {
            throw new IOException("文件删除失败！");
        }
        return false;

    }

    /*
     * 方法说明：根据文件的路径和文件名称复制文件
     * @orgpath 源文件的路径
     * @orgname 源文件的名称
     * @tarpath 目标存储的路径
     * @tarname 目标存储的名称
     * */
    public static boolean copyFile(String orgpath, String orgname, String tarpath, String tarname) throws IOException {
        File orgfile = new File(orgpath + File.separator + orgname);
        File tarfile = new File(tarpath + File.separator + tarname);
        InputStream is = null;
        OutputStream os = null;
        try {
            if (orgfile.exists()) {
                //创建目标文件目录
                tarfile.getParentFile().mkdir();
                //创建目标文件
                tarfile.createNewFile();
                is = new FileInputStream(orgfile);
                os = new FileOutputStream(tarfile);
                byte[] bytes = new byte[4096];
                int n;
                while ((n = is.read(bytes)) > 0) {
                    os.write(bytes);
                }
                os.flush();
            }
        } catch (Exception e) {
            throw new IOException("文件复制失败！");
        } finally {
            if (os != null) {
                os.close();
            }
            if (is != null) {
                is.close();
            }
        }
        return true;

    }

    /*
     * 方法说明：根据文件的路径和文件名称编辑文件
     * @orgcontex 源文件的内容
     * @tarcontext 文件的目标内容
     * @tarpath 目标存储的路径
     * @tarname 目标存储的名称
     * */
    public static boolean saveFile(String tarpath, String tarname, String orgcontext, String tarcontext) throws IOException {
        File tarfile = new File(tarpath + File.separator + tarname);
        OutputStream os = null;
        InputStreamReader is = null;
        OutputStreamWriter out = null;
        try {
            if (!tarfile.exists()) {
                //创建目标文件目录
                tarfile.getParentFile().mkdirs();
                //创建目标文件
                tarfile.createNewFile();
            }
            is = new InputStreamReader(new FileInputStream(tarfile));
            int c;
            StringBuilder string = new StringBuilder();
            while ((c = is.read()) != -1) {
                string.append((char) c);
            }
//            System.out.println(string);
            String _string = string.toString();
            if (orgcontext != null) {
                _string = _string.replaceAll(orgcontext, tarcontext);  //替换相应的字符
            } else {
                _string += tarcontext;
            }
//            System.out.println(_string);
            is.close();
            os = new FileOutputStream(tarfile);
            out = new OutputStreamWriter(os);
            out.write(_string);//写⼊原⽂件
            out.flush();
        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("文件编辑失败！");
        } finally {
            if (is != null) {
                is.close();
            }
            if (os != null) {
                os.flush();
                os.close();
            }
            if (out != null) {
                out.close();
            }
        }
        return true;

    }

    //根据文件的路径和文件名称读取文件内容
    public static String readFile(String path, String name) throws IOException {
        File file = new File(path + File.separator + name);
        StringBuffer stringBuffer = new StringBuffer();
        BufferedReader reader = null;
        FileReader fileReader = null;
        try {
            //如果文件存在则读取文件的内容
            if (file.exists()) {
                //初始化读取文件
                fileReader = new FileReader(file);
                reader = new BufferedReader(fileReader);
                String line;
                //按行读取
                while ((line = reader.readLine()) != null) {
                    stringBuffer.append(line + "</br>");
                }
            }
        } catch (Exception e) {
            throw new IOException("文件读取失败！");
        } finally {
            if (fileReader != null) {
                fileReader.close();
            }
            if (reader != null) {
                reader.close();
            }
            return stringBuffer.toString();
        }
    }
}
