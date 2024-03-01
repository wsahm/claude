package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;
import org.msgpack.annotation.Message;

//import javax.persistence.Entity;
//import javax.persistence.Id;
//import javax.persistence.Table;
//import javax.persistence.Transient;
import java.util.List;

@Data
@Message
//@Entity
//@Table(name = "mom_br_ts_user")
public class User {
//    @Id
    private String userid;
    private String account;
//    @Transient //额外的属性字段 不纳入数据库表中
    private String userRole;
    private String password;
    private String orgpassword;
    private String username;
    private String usericon;
    private String createTime;
    private String email;
//    @Transient //额外的属性字段 不纳入数据库表中
    private List<String> memberOf;
}
