package com.sunsheen.mom.base.source.pojo.entity;
import lombok.Data;

import java.util.Objects;

@Data
public class Domain {

  private String domnId;
  private String parDomnId;
  private String domnName;
  private String domnCode;
  private String domnTypeCode;
  private String domnCplx;
  private String domnStyp;
  private String domnDesc;
  private String domnStorPath;
  private String version;
  private String createdBy;
  private String creationDate;
  private String creationIp;
  private String lastEditBy;
  private String lastEditDate;
  private String lastEditIp;

  @Override
  public boolean equals(Object obj) {
    //比对类型是否一致
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    //比对必要的属性值是否一致
    Domain domain = (Domain) obj;
    return  Objects.equals(domnName, domain.domnName)
            && Objects.equals(domnCode, domain.domnCode)
            && Objects.equals(domnDesc, domain.domnDesc)
            && Objects.equals(version, domain.version);
  }

}
