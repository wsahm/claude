package com.sunsheen.mom.design.pojo.entity.drawio;

import com.sunsheen.mom.design.pojo.entity.SystemUseCaseConfirm;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Actor {
    private String id;
    private String name;
    private int x;
    private int y;
    private int width = 30;
    private int height = 60;
    private String style;
    // 存在角色的用例图列表，用以生成流程总图
    private List<String> diagrams = new ArrayList<>();
    // 确认系统用例
    private List<SystemUseCaseConfirm> systemUseCaseConfirmList = new ArrayList<>();

    public Actor(String id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public void addDiagrams(String name){
        this.diagrams.add(name);
    }
}
