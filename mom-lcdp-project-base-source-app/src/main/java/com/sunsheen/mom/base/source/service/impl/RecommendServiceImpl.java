package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.IdUtil;
import com.hankcs.hanlp.HanLP;
import com.sunsheen.mom.base.source.pojo.dto.ResourceKeywordDto;
import com.sunsheen.mom.base.source.pojo.entity.ResourceKeyword;
import com.sunsheen.mom.base.source.pojo.vo.RecommendVo;
import com.sunsheen.mom.base.source.repository.ResourceKeywordRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.RecommendService;
import com.sunsheen.mom.common.exception.DasException;
import jakarta.annotation.Resource;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.apache.commons.text.similarity.FuzzyScore;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    @Resource
    private ResourceKeywordRepository repository;
    @Resource
    private ResourceRepository resourceRepository;

    private static final int BATCH_SIZE = 5000;

    @Override
    public List<RecommendVo> find(String type, String inputKeywords) {
        // 拆分输入关键词（如果是逗号分隔的多个关键词）
        List<String> inputWords = HanLP.extractKeyword(inputKeywords, 10);

        // 如果没有有效输入关键词，直接返回空列表
        if (inputWords.isEmpty()) {
            return Collections.emptyList();
        }

        long total = repository.count();
        Map<String, Double> scores = new ConcurrentHashMap<>();
        FuzzyScore fuzzyScore = new FuzzyScore(Locale.getDefault());

        Specification<ResourceKeyword> specification = (root, criteriaQuery, criteriaBuilder) -> {
            return criteriaBuilder.equal(root.get("resourceType").get("code"), type);
        };

        for (int offset = 0; offset < total; offset += BATCH_SIZE) {
            Pageable pageable = PageRequest.of(offset / BATCH_SIZE, BATCH_SIZE);
            Page<ResourceKeyword> page = repository.findAll(specification, pageable);
            page.getContent().parallelStream().forEach(resourceKeyword -> {
                String sceneId = resourceKeyword.getResource().getId();
                String resourceKeywords = resourceKeyword.getKeyword();

                // 拆分资源关键词
                List<String> resourceWords = Arrays.stream(resourceKeywords.split(","))
                        .map(String::trim)
                        .filter(word -> !word.isEmpty())
                        .toList();

                // 对于多个输入关键词和多个资源关键词，计算最佳匹配分数
                double maxScore = calculateBestMatchScore(inputWords, resourceWords, fuzzyScore);

                // 保留每个资源的最高分
                scores.merge(sceneId, maxScore, Math::max);
            });
        }

        // 返回Top10结果
        List<MatchResult> list = scores.entrySet().parallelStream()
                .map(e -> new MatchResult(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingDouble(MatchResult::getScore).reversed())
                .limit(10)
                .toList();
        List<String> resourceIds = list.stream().map(MatchResult::getSceneId).toList();
        Map<String, Double> scoreMap = list.stream().collect(Collectors.toMap(MatchResult::getSceneId, MatchResult::getScore));
        // 查询出这些的信息
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources = resourceRepository.findAllById(resourceIds);
        return resources.stream().sorted((o1, o2) -> {
            Double o1Score = scoreMap.get(o1.getId());
            Double o2Score = scoreMap.get(o2.getId());
            if (o1Score.equals(o2Score)) {
                return 0;
            }
            return o1Score - o2Score > 0 ? -1 : 1;
        }).map(resource -> {
            RecommendVo recommendVo = new RecommendVo();
            recommendVo.setResource(resource);
            recommendVo.setScore(scoreMap.get(resource.getId()));
            return recommendVo;
        }).toList();
    }

    @Override
    public void save(ResourceKeywordDto resourceKeyword) {
        com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceRepository.findById(resourceKeyword.getResourceId()).orElseThrow(() -> new DasException("构件[" + resourceKeyword.getResourceId() + "]不存在"));
        ResourceKeyword save = repository.findOne((Specification<ResourceKeyword>) (root, query, criteriaBuilder) -> {
            return criteriaBuilder.equal(root.get("resource"), resource);
        }).orElseGet(() -> {
            ResourceKeyword keyword = new ResourceKeyword();
            keyword.setId(IdUtil.getSnowflakeNextIdStr());
            keyword.setResource(resource);
            keyword.setKeyword(resourceKeyword.getKeyword());
            keyword.setResourceType(resource.getResourceType());
            return keyword;
        });
        save.setKeyword(resourceKeyword.getKeyword());
        repository.save(save);
    }

    @Override
    public void deleteByResourceId(String resourceId) {
        repository.delete((Specification<ResourceKeyword>) (root, query, criteriaBuilder) -> {
            return criteriaBuilder.equal(root.get("resource").get("id"), resourceId);
        });
    }

    @Override
    public void deleteByResourceIds(List<String> resourceIds) {
        repository.delete((Specification<ResourceKeyword>) (root, query, criteriaBuilder) -> {
            return root.get("resource").get("id").in(resourceIds);
        });
    }

    @Override
    public void saveKeyword(String description, String resourceId) {
        List<String> keywords = HanLP.extractKeyword(description, 10);
        // 将list， 按照,分割为一个字符串
        String keyword = String.join(",", keywords);
        save(ResourceKeywordDto.builder().keyword(keyword).resourceId(resourceId).build());
    }

    // 计算最佳匹配分数策略
    private double calculateBestMatchScore(List<String> inputWords, List<String> resourceWords, FuzzyScore fuzzyScore) {
        // 如果没有资源关键词，返回0分
        if (resourceWords.isEmpty()) return 0.0;

        // 为每个输入单词找最佳匹配的资源关键词
        double totalScore = 0.0;
        Set<String> usedResourceWords = new HashSet<>();

        for (String inputWord : inputWords) {
            // 对于当前输入单词，找出最匹配的资源关键词
            double bestScoreForInput = 0.0;
            String bestMatch = null;

            for (String resourceWord : resourceWords) {
                // 如果这个资源词已经被使用过，跳过
                if (usedResourceWords.contains(resourceWord)) continue;

                double score = calculateSimilarity(inputWord, resourceWord, fuzzyScore);
                if (score > bestScoreForInput) {
                    bestScoreForInput = score;
                    bestMatch = resourceWord;
                }
            }

            // 如果找到了匹配的资源词，标记为已使用
            if (bestMatch != null) {
                usedResourceWords.add(bestMatch);
                totalScore += bestScoreForInput;
            }
        }

        // 计算平均分数
        return totalScore / resourceWords.size();
    }

    private double calculateSimilarity(String input, String keyword, FuzzyScore fuzzyScore) {
        LevenshteinDistance levenshtein = LevenshteinDistance.getDefaultInstance();
        int distance = levenshtein.apply(input, keyword);
        double editSimilarity = 1.0 - (double) distance / Math.max(input.length(), keyword.length());

        double fuzzyMatchScore = fuzzyScore.fuzzyScore(input, keyword);

        JaroWinklerSimilarity jw = new JaroWinklerSimilarity();
        double jaroWinkler = jw.apply(input, keyword);

        return (editSimilarity * 0.4) + (fuzzyMatchScore * 0.3) + (jaroWinkler * 0.3);
    }

    record MatchResult(String sceneId, double score) {
        public double getScore() {
            return Math.round(score * 100.0) / 100.0;
        }
        public String getSceneId() {
            return sceneId;
        }
    }
}