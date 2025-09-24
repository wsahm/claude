// GraphNode.java
package com.sunsheen.mom.recommend.model;

import java.util.HashMap;
import java.util.Map;

public class GraphNode {
    private String id;
    private String name;
    private String type;
    private Map<String, Object> attributes;

    public GraphNode(String id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.attributes = new HashMap<>();
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Map<String, Object> getAttributes() { return attributes; }
    public void setAttributes(Map<String, Object> attributes) { this.attributes = attributes; }

    public void addAttribute(String key, Object value) {
        attributes.put(key, value);
    }

    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    @Override
    public String toString() {
        return "GraphNode{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}