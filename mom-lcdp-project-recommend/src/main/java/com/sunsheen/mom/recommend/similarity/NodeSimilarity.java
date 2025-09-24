// NodeSimilarity.java
package com.sunsheen.mom.recommend.similarity;

import com.sunsheen.mom.recommend.model.GraphNode;
import org.apache.commons.text.similarity.LevenshteinDistance;

import java.util.Map;

public class NodeSimilarity {
    // 计算两个节点的相似度（0-1之间）
    public static double calculateSimilarity(GraphNode node1, GraphNode node2) {
        // 如果类型不同，相似度直接为0
        if (!node1.getType().equals(node2.getType())) {
            return 0.0;
        }

        // 计算名称相似度（使用编辑距离）
        double nameSimilarity = calculateNameSimilarity(node1.getName(), node2.getName());

        // 计算属性相似度
        double attributeSimilarity = calculateAttributeSimilarity(node1, node2);

        // 综合相似度（名称权重0.7，属性权重0.3）
        return 0.7 * nameSimilarity + 0.3 * attributeSimilarity;
    }

    private static double calculateNameSimilarity(String name1, String name2) {
        if (name1.equals(name2)) {
            return 1.0;
        }

        // 使用编辑距离
        LevenshteinDistance levenshtein = new LevenshteinDistance();
        int maxLength = Math.max(name1.length(), name2.length());
        if (maxLength == 0) {
            return 1.0; // 两个空字符串
        }

        double editDistanceSimilarity = 1.0 - (double) levenshtein.apply(name1, name2) / maxLength;

        return editDistanceSimilarity;
    }

    private static double calculateAttributeSimilarity(GraphNode node1, GraphNode node2) {
        Map<String, Object> attributes1 = node1.getAttributes();
        Map<String, Object> attributes2 = node2.getAttributes();

        if (attributes1.isEmpty() && attributes2.isEmpty()) {
            return 1.0;
        }

        if (attributes1.isEmpty() || attributes2.isEmpty()) {
            return 0.0;
        }

        // 计算共同属性的相似度
        int commonCount = 0;
        double totalSimilarity = 0.0;

        for (String key : attributes1.keySet()) {
            if (attributes2.containsKey(key)) {
                Object value1 = attributes1.get(key);
                Object value2 = attributes2.get(key);

                if (value1.equals(value2)) {
                    totalSimilarity += 1.0;
                } else if (value1 instanceof String && value2 instanceof String) {
                    totalSimilarity += calculateNameSimilarity((String) value1, (String) value2);
                } else {
                    totalSimilarity += 0.5; // 不同类型或不可比较的值
                }

                commonCount++;
            }
        }

        if (commonCount == 0) {
            return 0.0;
        }

        return totalSimilarity / commonCount;
    }
}