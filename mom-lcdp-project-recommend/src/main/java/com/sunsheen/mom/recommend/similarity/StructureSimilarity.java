// StructureSimilarity.java
package com.sunsheen.mom.recommend.similarity;


import com.sunsheen.mom.recommend.model.Graph;
import com.sunsheen.mom.recommend.model.GraphNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StructureSimilarity {
    // 计算两个图中对应节点的结构相似度
    public static double calculateStructureSimilarity(Graph graph1, Graph graph2,
                                                      Map<String, String> nodeMapping) {
        double totalSimilarity = 0.0;
        int comparedNodes = 0;

        for (Map.Entry<String, String> entry : nodeMapping.entrySet()) {
            String nodeId1 = entry.getKey();
            String nodeId2 = entry.getValue();

            GraphNode node1 = graph1.getNodes().get(nodeId1);
            GraphNode node2 = graph2.getNodes().get(nodeId2);

            if (node1 != null && node2 != null) {
                // 获取邻居节点
                List<GraphNode> neighbors1 = graph1.getNeighbors(nodeId1);
                List<GraphNode> neighbors2 = graph2.getNeighbors(nodeId2);

                // 计算邻居结构的相似度
                double neighborSimilarity = calculateNeighborSimilarity(
                        neighbors1, neighbors2, nodeMapping, graph1, graph2);

                totalSimilarity += neighborSimilarity;
                comparedNodes++;
            }
        }

        return comparedNodes > 0 ? totalSimilarity / comparedNodes : 0.0;
    }

    private static double calculateNeighborSimilarity(List<GraphNode> neighbors1,
                                                      List<GraphNode> neighbors2,
                                                      Map<String, String> nodeMapping,
                                                      Graph graph1, Graph graph2) {
        if (neighbors1.isEmpty() && neighbors2.isEmpty()) {
            return 1.0;
        }

        if (neighbors1.isEmpty() || neighbors2.isEmpty()) {
            return 0.0;
        }

        // 构建邻居相似度矩阵
        double[][] similarityMatrix = new double[neighbors1.size()][neighbors2.size()];
        for (int i = 0; i < neighbors1.size(); i++) {
            GraphNode neighbor1 = neighbors1.get(i);
            for (int j = 0; j < neighbors2.size(); j++) {
                GraphNode neighbor2 = neighbors2.get(j);

                // 检查是否在映射中
                if (nodeMapping.containsValue(neighbor2.getId()) &&
                        nodeMapping.containsKey(neighbor1.getId()) &&
                        nodeMapping.get(neighbor1.getId()).equals(neighbor2.getId())) {
                    similarityMatrix[i][j] = 1.0;
                } else {
                    // 计算节点相似度
                    similarityMatrix[i][j] = NodeSimilarity.calculateSimilarity(neighbor1, neighbor2);
                }
            }
        }

        // 使用匈牙利算法找到最佳匹配（简化版：取每行的最大值）
        double totalSimilarity = 0.0;
        for (int i = 0; i < neighbors1.size(); i++) {
            double maxSimilarity = 0.0;
            for (int j = 0; j < neighbors2.size(); j++) {
                if (similarityMatrix[i][j] > maxSimilarity) {
                    maxSimilarity = similarityMatrix[i][j];
                }
            }
            totalSimilarity += maxSimilarity;
        }

        return totalSimilarity / Math.max(neighbors1.size(), neighbors2.size());
    }
}