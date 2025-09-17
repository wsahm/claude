package com.sunsheen.mom.design.pojo.entity.drawio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用例图中的用例
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Text {
    private String id;
    private String value;
    private String parent;
}
