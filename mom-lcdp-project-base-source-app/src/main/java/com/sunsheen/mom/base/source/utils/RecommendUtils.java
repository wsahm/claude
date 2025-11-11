package com.sunsheen.mom.base.source.utils;

import org.apache.commons.text.similarity.FuzzyScore;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.apache.commons.text.similarity.LevenshteinDistance;

public class RecommendUtils {
    /**
     * 计算相似度
     * @param input
     * @param keyword
     * @param fuzzyScore
     * @return
     */
    public static double calculateSimilarity(String input, String keyword, FuzzyScore fuzzyScore) {
        LevenshteinDistance levenshtein = LevenshteinDistance.getDefaultInstance();
        int distance = levenshtein.apply(input, keyword);
        double editSimilarity = 1.0 - (double) distance / Math.max(input.length(), keyword.length());

        double fuzzyMatchScore = fuzzyScore.fuzzyScore(input, keyword);

        JaroWinklerSimilarity jw = new JaroWinklerSimilarity();
        double jaroWinkler = jw.apply(input, keyword);

        return (editSimilarity * 0.4) + (fuzzyMatchScore * 0.3) + (jaroWinkler * 0.3);
    }

    /**
     * 计算相似度并将分数归一化
     */
    public static double normalizeSimilarity(String input, String keyword, FuzzyScore fuzzyScore) {
        double maxPossibleScore = RecommendUtils.calculateSimilarity(input, input, fuzzyScore);
        double rawScore = RecommendUtils.calculateSimilarity(input, keyword, fuzzyScore);
        double score = rawScore / maxPossibleScore;
        return Math.round(score * 100.0) / 100.0;
    }
}
