package com.sunsheen.mom.generate.pojo.dto.view;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 返回实体
 */
@Data
public class TileViewDto extends ViewBaseDto {

    private List<View> scene;

    private List<View> sceneUnit;

    private List<View> page;

    private List<View> pageFlow;

    public TileViewDto() {
        scene = new ArrayList<>();
        sceneUnit = new ArrayList<>();
        page = new ArrayList<>();
        pageFlow = new ArrayList<>();
    }

    public void addScene(View view) {
        this.scene.add(view);
    }

    public void addSceneUnit(View view) {
        this.sceneUnit.add(view);
    }

    public void addPage(View view) {
        this.page.add(view);
    }

    public void addPageFlow(View view) {
        this.pageFlow.add(view);
    }

    @Data
    public static class View {

        private String code;

        private String name;
    }

}
