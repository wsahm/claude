// GraphEdge.java
package com.sunsheen.mom.recommend.model;

public class GraphEdge {
    private String sourceId;
    private String targetId;
    private String type;
    private double weight;

    public GraphEdge(String sourceId, String targetId, String type) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.type = type;
        this.weight = 1.0; // 默认权重
    }

    // Getters and setters
    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }

    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    @Override
    public String toString() {
        return "GraphEdge{" +
                "sourceId='" + sourceId + '\'' +
                ", targetId='" + targetId + '\'' +
                ", type='" + type + '\'' +
                ", weight=" + weight +
                '}';
    }
}