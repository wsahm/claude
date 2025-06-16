package com.sunsheen.mom.system.pojo;
import lombok.Data;

import javax.management.relation.Role;
import java.security.Permission;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@Data
public class Account implements java.io.Serializable {
    /**
     *
     */
    private static final long serialVersionUID = -2693035739963358493L;
    /**
     * 唯一标识
     */
    private String id;
    /**
     * 账号
     */
    private String account = "";
    /**
     * 用户名
     */
    private String name = "";
    /**
     * 密码
     */
    private String password;
    /**
     * 用户头像
     */
    private String avatar;
    /**
     * 邮箱
     */
    private String email = "";
    /**
     * 手机号
     */
    private String phone = "";

    private String type = "";

    private String lastLogin = "";

    /**
     * 注册时间
     */
    private String register = "";

    private String totalTime = "";
    /**
     * 性别
     */
    private String sex = "";

    private String birth = "";
    /**
     * 年龄
     */
    private String age = "";

    private String descrip = "";

    /**
     * LDAP时使用，值为LDAP条目的DN值
     */
    private String currentId;

    /**
     * 其值为account+分隔符+数据源id
     */
    @Deprecated
    private String accountDataSource;

    private Set<Role> roles = new HashSet<>();

    /**
     * 数据源id
     */
    private String sourceId;

    public Account() {
        super();
    }

    public Account(String account, String name, String password) {
        super();
        this.account = account;
        this.name = name;
        this.password = password;
    }

    public Account(String id, String account, String name, String password, String type) {
        super();
        this.id = id;
        this.account = account;
        this.name = name;
        this.password = password;
        this.type = type;
    }

    public Account(String id, String account, String name, String password, String type, String sourceId) {
        super();
        this.id = id;
        this.account = account;
        this.name = name;
        this.password = password;
        this.type = type;
        this.sourceId = sourceId;
    }

    public Account(String id, String account, String name, String password, String type, String descrip, String birth, String email, String phone, String sex, String register, String lastLogin, String totalTime) {
        super();
        this.id = id;
        this.account = account;
        this.name = name;
        this.password = password;
        this.type = type;
        this.descrip = descrip;
        this.birth = birth;
        this.email = email;
        this.phone = phone;
        this.sex = sex;
        this.register = register;
        this.lastLogin = lastLogin;
        this.totalTime = totalTime;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((account == null) ? 0 : account.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Account other = (Account) obj;
        if (account == null) {
            if (other.account != null) {
                return false;
            }
        } else if (!account.equals(other.account)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "User [id=" + id + ", account=" + account + ", name=" + name + ", password=" + password + ", email=" + email + ", phone=" + phone + ", type=" + type + ", lastLogin=" + lastLogin + ", register=" + register + ", totalTime=" + totalTime + ", sex=" + sex + ", birth=" + birth + ", age=" + age + ", descrip=" + descrip + ", roles=" + roles + ",currentId=" + currentId + ", accountDataSource=" + accountDataSource + ", sourceId=" + sourceId + "]";
    }

}

