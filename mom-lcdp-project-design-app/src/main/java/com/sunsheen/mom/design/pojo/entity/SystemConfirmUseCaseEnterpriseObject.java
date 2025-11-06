package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

@Data
@Entity
@Table(name = "system_use_case_confirm_enterprise_object")
@AllArgsConstructor
@NoArgsConstructor
public class SystemConfirmUseCaseEnterpriseObject {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    @Column(name = "object")
    private String object;

    @Column(name = "system_use_case_confirm_enterprise_id")
    private String systemUseCaseConfirmEnterpriseId;
}
