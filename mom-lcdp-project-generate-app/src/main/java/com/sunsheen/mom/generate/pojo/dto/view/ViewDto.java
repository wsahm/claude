package com.sunsheen.mom.generate.pojo.dto.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewDto {

    private String code;

    private String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ViewDto)) return false;
        ViewDto viewDto = (ViewDto) o;
        return Objects.equals(code, viewDto.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
