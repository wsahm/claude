package com.sunsheen.mom.generate.pojo.dto.view;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;

/**
 * 返回实体
 */
@Data
public class TileViewDto extends ViewBaseDto {

    private List<ViewDto> scene;

    private List<ViewDto> sceneUnit;

    private List<ViewDto> page;

    private List<ViewDto> pageFlow;
    
    private List<ViewDto> system;

    private List<ViewDto> hearkenServiceFront;

    public TileViewDto() {
        scene = new ArrayList<>();
        sceneUnit = new ArrayList<>();
        page = new ArrayList<>();
        pageFlow = new ArrayList<>();
        system = new ArrayList<>();
    }

    public void addScene(ViewDto view) {
        this.scene.add(view);
    }

    public void addSceneUnit(ViewDto view) {
        this.sceneUnit.add(view);
    }

    public void addPage(ViewDto view) {
        this.page.add(view);
    }

    public void addPageFlow(ViewDto view) {
        this.pageFlow.add(view);
    }
    
    public void addSystemPage(ViewDto view) {
    	this.system.add(view);
    }

}
