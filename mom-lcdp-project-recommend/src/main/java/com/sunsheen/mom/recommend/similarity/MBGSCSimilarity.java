// MBGSCSimilarity.java
package com.sunsheen.mom.recommend.similarity;

import com.sunsheen.mom.recommend.model.Graph;
import com.sunsheen.mom.recommend.model.GraphNode;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MBGSCSimilarity {
    // 计算两个图的整体相似度（基于MB-GSC思想）
    public static double calculateGraphSimilarity(Graph graph1, Graph graph2) {
        // 步骤1: 节点匹配 - 找到两个图中最相似的节点对
        Map<String, String> nodeMapping = findNodeMapping(graph1, graph2);

        // 步骤2: 计算节点相似度
        double nodeSimilarity = calculateNodeSimilarity(graph1, graph2, nodeMapping);

        // 步骤3: 计算结构相似度
        double structureSimilarity = StructureSimilarity.calculateStructureSimilarity(
                graph1, graph2, nodeMapping);

        // 步骤4: 综合相似度（节点权重0.4，结构权重0.6）
        return 0.4 * nodeSimilarity + 0.6 * structureSimilarity;
    }

    // 找到两个图中节点的最佳映射
    private static Map<String, String> findNodeMapping(Graph graph1, Graph graph2) {
        Map<String, String> mapping = new HashMap<>();
        Set<String> matchedNodes2 = new HashSet<>();

        // 首先尝试精确匹配
        for (GraphNode node1 : graph1.getNodes().values()) {
            for (GraphNode node2 : graph2.getNodes().values()) {
                if (!matchedNodes2.contains(node2.getId()) &&
                        node1.getType().equals(node2.getType()) &&
                        node1.getName().equals(node2.getName())) {
                    mapping.put(node1.getId(), node2.getId());
                    matchedNodes2.add(node2.getId());
                    break;
                }
            }
        }

        // 然后尝试相似度匹配
        for (GraphNode node1 : graph1.getNodes().values()) {
            if (mapping.containsKey(node1.getId())) {
                continue; // 已经匹配过了
            }

            double maxSimilarity = 0.0;
            String bestMatch = null;

            for (GraphNode node2 : graph2.getNodes().values()) {
                if (matchedNodes2.contains(node2.getId())) {
                    continue; // 已经匹配过了
                }

                if (!node1.getType().equals(node2.getType())) {
                    continue; // 类型不同不匹配
                }

                double similarity = NodeSimilarity.calculateSimilarity(node1, node2);
                if (similarity > maxSimilarity) {
                    maxSimilarity = similarity;
                    bestMatch = node2.getId();
                }
            }

            if (bestMatch != null && maxSimilarity > 0.5) { // 相似度阈值
                mapping.put(node1.getId(), bestMatch);
                matchedNodes2.add(bestMatch);
            }
        }

        return mapping;
    }

    // 计算节点相似度
    private static double calculateNodeSimilarity(Graph graph1, Graph graph2,
                                                  Map<String, String> nodeMapping) {
        if (nodeMapping.isEmpty()) {
            return 0.0;
        }

        double totalSimilarity = 0.0;
        for (Map.Entry<String, String> entry : nodeMapping.entrySet()) {
            GraphNode node1 = graph1.getNodes().get(entry.getKey());
            GraphNode node2 = graph2.getNodes().get(entry.getValue());

            if (node1 != null && node2 != null) {
                totalSimilarity += NodeSimilarity.calculateSimilarity(node1, node2);
            }
        }

        return totalSimilarity / nodeMapping.size();
    }
}