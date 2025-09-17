package com.sunsheen.mom.design.pojo.entity.drawio;

import com.sunsheen.mom.design.constants.DrawioConstants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DrawioDocument {
    private String host = "Electron";
    private String agent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) draw.io/24.6.4 Chrome/124.0.6367.207 Electron/30.0.6 Safari/537.36";
    private String modified;
    private String etag;
    private String version = "24.6.4";
    private String type = "device";
    private String diagramName = "第 1 页";
    private String diagramId;

    // 文档中的所有元素
    private List<Actor> actors = new ArrayList<>();
    private List<UseCase> useCases = new ArrayList<>();
    private List<Connection> connections = new ArrayList<>();
    private List<SwimmingLane> swimmingLanes = new ArrayList<>();
    private List<SwimmingLaneElement> swimmingLaneElements = new ArrayList<>();
    private List<SwimmingLaneTitle> swimmingLaneTitles = new ArrayList<>();
    private List<Rectangle> rectangles = new ArrayList<>();
    private List<Text> texts = new ArrayList<>();

    public void addActor(Actor actor) {
        this.actors.add(actor);
        this.type = DrawioConstants.ACTOR_TYPE;
    }

    public void addUseCase(UseCase useCase) {
        this.useCases.add(useCase);
    }

    public void addConnection(Connection connection) {
        this.connections.add(connection);
    }

    public void addSwimmingLane(SwimmingLane swimmingLane){this.swimmingLanes.add(swimmingLane);}

    public void addSwimmingLaneElement(SwimmingLaneElement swimmingLaneElement){this.swimmingLaneElements.add(swimmingLaneElement);}

    public void addSwimmingLaneTitle(SwimmingLaneTitle swimmingLaneTitle){this.swimmingLaneTitles.add(swimmingLaneTitle);}

    public void addRectangle(Rectangle rectangle){
        this.rectangles.add(rectangle);
    }
    public void addText(Text text){this.texts.add(text);}

}
