package com.sunsheen.mom.generate.pojo.dto.source;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DomainTreeDto {

    private String id;

    private String pid;

    private String name;

    private String version;

    private String cplx;

    private String enname;

    private String ptype;

    private String pname;

    private String preId;

    private String code;

    private String desc;

    private String storePath;

    private String type;

    private String stype;

    private String sequence;

    private String count;

    private List<DomainTreeDto> children;
}
