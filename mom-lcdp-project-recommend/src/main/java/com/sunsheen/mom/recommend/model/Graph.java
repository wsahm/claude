// Graph.java
package com.sunsheen.mom.recommend.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Graph {
    private String name;
    private Map<String, GraphNode> nodes;
    private List<GraphEdge> edges;
    private Map<String, List<GraphEdge>> adjacencyList;

    public Graph(String name) {
        this.name = name;
        this.nodes = new HashMap<>();
        this.edges = new ArrayList<>();
        this.adjacencyList = new HashMap<>();
    }

    // 添加节点
    public void addNode(GraphNode node) {
        nodes.put(node.getId(), node);
        adjacencyList.put(node.getId(), new ArrayList<GraphEdge>());
    }

    // 添加边
    public void addEdge(GraphEdge edge) {
        edges.add(edge);

        // 更新邻接表
        if (adjacencyList.containsKey(edge.getSourceId())) {
            adjacencyList.get(edge.getSourceId()).add(edge);
        }
    }

    // 获取节点的邻居
    public List<GraphNode> getNeighbors(String nodeId) {
        List<GraphNode> neighbors = new ArrayList<>();
        if (adjacencyList.containsKey(nodeId)) {
            for (GraphEdge edge : adjacencyList.get(nodeId)) {
                if (nodes.containsKey(edge.getTargetId())) {
                    neighbors.add(nodes.get(edge.getTargetId()));
                }
            }
        }
        return neighbors;
    }

    // 获取节点的出边
    public List<GraphEdge> getOutEdges(String nodeId) {
        if (adjacencyList.containsKey(nodeId)) {
            return adjacencyList.get(nodeId);
        }
        return new ArrayList<GraphEdge>();
    }

    // Getters
    public String getName() { return name; }
    public Map<String, GraphNode> getNodes() { return nodes; }
    public List<GraphEdge> getEdges() { return edges; }
    public Map<String, List<GraphEdge>> getAdjacencyList() { return adjacencyList; }

    @Override
    public String toString() {
        return "Graph{" +
                "name='" + name + '\'' +
                ", nodes=" + nodes.size() +
                ", edges=" + edges.size() +
                '}';
    }
}