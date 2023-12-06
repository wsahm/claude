package com.sunsheen.mom.generate.pojo.dto.source;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DocuDto {

    private String docuCode;

    private String docuDesc;

    private String docuName;

    private String docu_id;

    private List<Item> docuItems;

    @Data
    public static class Item {
        private String item_code;
        private Integer item_leng;
        private String item_desc;
        private String item_id;
        private String item_type;
        private String item_name;
        private String item_deci;
    }
}
