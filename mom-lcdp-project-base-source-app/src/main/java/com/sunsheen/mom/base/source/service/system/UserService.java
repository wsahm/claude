package com.sunsheen.mom.base.source.service.system;

import cn.hutool.core.util.IdUtil;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.system.UserMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.utils.MD5;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import io.micrometer.common.util.StringUtils;
import io.minio.MinioClient;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLConnection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;
    @Resource
    private MinIoClientConfig clientConfig;
    private MinIOUtils minIOUtils;
    private static MinioClient minioClient;

    @PostConstruct
    public void init() {
        minIOUtils = new MinIOUtils(this.clientConfig.getEndpoint(), this.clientConfig.getAccessKey(), this.clientConfig.getSecretKey());
    }

    private static final Logger log= LoggerFactory.getLogger (UserService.class);

    public User findByUserID(String userid){
        return userMapper.findByUserID(userid);
    }

    public User findByAccount(User user){
        return userMapper.findByAccount(user.getAccount());
    }

    public List<User>  getUserList(Map map){
        if(StringUtils.isNotEmpty(TokenUtil.getTokenUserId ())){
            User user = findByUserID (TokenUtil.getTokenUserId ());
            map.put ("userid",user.getUserid ());
        }
        return userMapper.getUserList (map);
    }
    /**
    * @Author: LQ
    * @Description: 根据项目ID获取项目组成员列表
    * @DateTime: 2022/7/28 10:21
    * @Params: [param：{
     *     "project_id":项目ID
     * }]
    * @return: java.util.List<java.util.Map>
    *
    **/
    public List<Map> getMembersByProjService(Map param) throws TransactionalException {
        try {
            return userMapper.getMembersByProj (param);
        }catch (Exception e){
            log.error ("获取项目组成员失败",e);
            throw new TransactionalException ("获取项目组成员失败");
        }
    }

    /**
    * @author WZY
    * @describe 判断账号是否已存在
    * @params account
    * @return result || created at 2023/10/27 14:53
    */
    public Result isAccountExist(String account) {
        Result result = new Result(500, "查询失败", null);
        try {
            if (userMapper.findByAccount(account) != null) {
                result.setCode(200);
                result.setMsg("账号名已被使用");
                result.setData(true);
            } else {
                result.setCode(200);
                result.setMsg("账号名尚未使用");
                result.setData(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 新增用户
    * @params user
    * @return result || created at 2023/10/26 17:17
    */
    public Result addUser(User user) {
        Result result = new Result(500, "新增失败", null);
        String account = user.getAccount();
        if (userMapper.findByAccount(account) != null) {
            result.setCode(200);
            result.setMsg("账号名已被使用");
            return result;
        }
        user.setUserid(IdUtil.getSnowflakeNextIdStr());
        MD5 md5 = new MD5();
        user.setPassword(md5.getMD5ofStr(user.getPassword()));
        try {
            if (userMapper.addUser(user) > 0) {
                result.setCode(200);
                result.setMsg("新增成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("新增失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 上传用户头像
    * @params userid, usericon
    * @return result || created at 2023/10/27 15:55
    */
    public Result uploadUsericon(String userid, MultipartFile usericon) {
        Result result = new Result(500, "上传失败", null);
        User user = TokenUtil.getTokenUser();
        String fileName = usericon.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            result.setMsg("图片名不能为空");
            return result;
        }
        // 修改文件名，在文件名后面加上上传者的账号
        String account = user != null ? user.getAccount() : "developer";
        String fileExtension = fileName.substring(fileName.lastIndexOf("."));
        String modifiedFilename = fileName.replace(fileExtension, account + fileExtension);
        User iconuser = userMapper.findByUserID(userid);
        try {
            minIOUtils.uploadFile(BucketLibType.USER_ICON_BUCKET.toString(), iconuser.getAccount() + "/" + modifiedFilename, usericon.getInputStream());
            String usericonUrl = BucketLibType.USER_ICON_BUCKET + "/" + iconuser.getAccount() + "/" + modifiedFilename;
            if (userMapper.updateUsericon(userid, usericonUrl) > 0) {
                result.setCode(200);
                result.setMsg("上传成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("上传失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 获取用户头像
    * @params usericon, resp
    * @return void || created at 2023/12/22 14:20
    */
    public void getUsericon(String usericon, HttpServletResponse resp) throws IOException {
        int splitIndex = usericon.indexOf("/");
        if (splitIndex != -1) {
            String bucketName = usericon.substring(0, splitIndex);
            String objectName = usericon.substring(splitIndex + 1);
            try {
                InputStream inputStream = minIOUtils.getObject(bucketName, objectName);
                String contentType = URLConnection.getFileNameMap().getContentTypeFor(objectName); // 获取图片类型
                if (contentType == null) {
                    contentType = "application/octet-stream"; // 设置默认的内容类型
                }
                resp.setContentType(contentType); // 设置响应内容类型
                OutputStream outputStream = resp.getOutputStream();
                byte[] buffer = new byte[4096];
                int bytesRead;
                try {
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                } catch (IOException e) {
                    resp.setCharacterEncoding("UTF-8");
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    String errorMessage = "读写过程中发生异常: " + e.getMessage();
                    resp.getWriter().write(errorMessage); // 将自定义错误信息写入响应
                    e.printStackTrace();
                } finally {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    try {
                        outputStream.flush();
                        outputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                resp.setCharacterEncoding("UTF-8");
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                String errorMessage = "发生异常: " + e.getMessage();
                resp.getWriter().write(errorMessage); // 将自定义错误信息写入响应
                e.printStackTrace();
            }
        } else {
            resp.setCharacterEncoding("UTF-8");
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            String errorMessage = "发生异常: 用户头像地址格式无效";
            resp.getWriter().write(errorMessage); // 将自定义错误信息写入响应
        }
    }

    /**
    * @author WZY
    * @describe 删除用户
    * @params idList
    * @return result || created at 2023/10/26 17:31
    */
    public Result deleteUserByUserid(List<String> idList) {
        Result result = new Result(500, "删除失败", null);
        try {
            if (userMapper.deleteUserByUserid(idList) > 0 && userMapper.deleteUserRoleByUserid(idList) >= 0) {
                result.setCode(200);
                result.setMsg("删除成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("删除失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 更新用户
    * @params user
    * @return result || created at 2023/10/26 17:32
    */
    public Result updateUser(User user) {
        Result result = new Result(500, "更新失败", null);
        try {
            if (userMapper.updateUserByUserid(user) > 0) {
                result.setCode(200);
                result.setMsg("更新成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("更新失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 重置用户密码
    * @params userid
    * @return result || created at 2023/10/27 15:38
    */
    public Result resetUserPassword(String userid) {
        Result result = new Result(500, "重置失败", null);
        try {
            if (userMapper.resetUserPassword(userid, "E1843E00896") > 0) {
                result.setCode(200);
                result.setMsg("重置成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("重置失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 给用户添加角色
    * @params paramMap
    * @return result || created at 2023/10/26 17:35
    */
    public Result addUserRole(Map<String, Object> paramMap) {
        Result result = new Result(500, "添加失败", null);
        try {
            Integer userRoleCount = userMapper.getUserRoleByUserRole(paramMap);
            if (userRoleCount > 0) {
                result.setCode(200);
                result.setMsg("该用户已拥有该角色");
                return result;
            }
            paramMap.put("id", IdUtil.getSnowflakeNextIdStr());
            if (userMapper.addUserRole(paramMap) > 0) {
                result.setCode(200);
                result.setMsg("添加成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("添加失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 给用户删除角色
    * @params paramMap
    * @return result || created at 2023/10/26 17:36
    */
    public Result deleteUserRole(Map<String, Object> paramMap) {
        Result result = new Result(500, "删除失败", null);
        try {
            if (userMapper.deleteUserRole(paramMap) > 0) {
                result.setCode(200);
                result.setMsg("删除成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("删除失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 根据条件查询用户
    * @params paramMap
    * @return result || created at 2023/10/31 10:20
    */
    public Result findByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int)paramMap.get("pageSize") * ((int)paramMap.get("pageIndex") - 1));
        try {
            List<User> userList = userMapper.findByCondition(paramMap);
            if (userList != null && !userList.isEmpty()) {
                paramMap.remove("pageIndex");
                paramMap.remove("pageSize");
                List<User> userListNoPage = userMapper.findByCondition(paramMap);
                int count = userListNoPage.size();
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("count", count);
                resultMap.put("userList", userList);
                result.setCode(200);
                result.setMsg("查询成功");
                result.setData(resultMap);
            } else {
                result.setCode(200);
                result.setMsg("查询为空");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }
}
