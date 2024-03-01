package com.sunsheen.mom.base.source.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.annotation.Nonnull;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Email implements Serializable {

    /**
     * 邮件接收方，可多人
     */
    @Nonnull
    private String[] tos;
    /**
     * 邮件主题
     */
    @Nonnull
    private String subject;
    /**
     * 邮件内容
     */
    @Nonnull
    private String content;
}
