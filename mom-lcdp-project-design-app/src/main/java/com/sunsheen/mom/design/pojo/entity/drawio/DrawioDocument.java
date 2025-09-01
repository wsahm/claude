package com.sunsheen.mom.design.pojo.entity.drawio;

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

    public void addActor(Actor actor) {
        this.actors.add(actor);
    }

    public List<UseCase> getUseCases() {
        return useCases;
    }

    public void addUseCase(UseCase useCase) {
        this.useCases.add(useCase);
    }

    public List<Connection> getConnections() {
        return connections;
    }

    public void addConnection(Connection connection) {
        this.connections.add(connection);
    }

}
