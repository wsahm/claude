package com.sunsheen.mom.task.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.List;

/**
 * @author xiangwei
 * @date 2021-05-15 17:27
 */
@Data
public class TreeData {
    private String id;
    private String code;
    private String belongto;
    private Integer grade;
    private String iconcls;
    private String memo;
    private Integer sequence;
    private String text;
    private String checkbox;
    private String checkbox1;
    private String checkbox2;
    @TableField(exist = false)
    private List<TreeData> children;
}



