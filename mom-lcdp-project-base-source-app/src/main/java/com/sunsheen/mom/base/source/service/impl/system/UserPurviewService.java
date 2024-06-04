package com.sunsheen.mom.base.source.service.impl.system;

import com.sunsheen.mom.base.source.dao.system.RoleMapper;
import com.sunsheen.mom.base.source.pojo.enums.TsRoleType;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;


@Service
public class UserPurviewService {
    @Resource
    private RoleMapper roleMapper;



    /**
     * @return java.lang.String || created at 2023/8/3 17:28
     * @author LQ
     * @Describe 根据用户ID获取其所有的角色
     * @params [userId]
     */
    public String getRoleStrByUserId(String userId) {
        StringBuilder sb = new StringBuilder();
        try {
            roleMapper.getRolesByUser(userId).forEach(role -> {
                sb.append(role.getCode());
            });
            return sb.toString();
        } catch (Exception e) {
            throw e;
        }
    }

    /**
     * 初始化待办事项的权限查询的条件
     *
     * @return java.lang.String || created at 2023/8/3 18:18
     * @author LQ
     * @Describe
     * @params [role,userIdField]角色（多个以逗号隔开）、传递到sql中的字段名称
     */
    public String initToDoWhereCond(String role, String userIdField) {
        StringBuilder sb = new StringBuilder();
        //角色为空或为开发者
        if ((null != role && role.isEmpty()) || role.contains(TsRoleType.DEVELOPER.toString())) {
        	sb.append(" 1=1 and (");
            sb.append(TsRoleType.CREATED_BY.toString()+"=#{"+userIdField+"}"  + " or created_by = 'developer')");
            return sb.toString();
        }
        //域库管理员
        if (role.contains(TsRoleType.SYSADMIN.toString())) {
            sb.append("1=1");
        } else {
            //多角色拼接权限
            for (String r : role.split(",")) {
                sb.append("(or "+TsRoleType.FIELD.toString()+"='" + r + "bucket') ");
            }
            sb.replace(0,4,"(");
        }
        return sb.toString();
    }
}
