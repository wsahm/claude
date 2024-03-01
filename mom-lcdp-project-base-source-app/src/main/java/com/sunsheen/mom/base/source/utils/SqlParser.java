package com.sunsheen.mom.base.source.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * @author xiangwei
 */
public class SqlParser {

    /**
     * 关键词列表，可以根据自己的业务场景添加所需判断的关键词
     * 为了减少不必要的操作，关键词应当越少越好，但也不能过少从而影响判断
     */
    private final List<String> keywordList = new ArrayList<>();

    {
        keywordList.add("select");
        keywordList.add("case");
        keywordList.add("when");
        keywordList.add("then");
        keywordList.add("else");
        keywordList.add("end");
        keywordList.add("join");
        keywordList.add("on");
        keywordList.add("where");
    }

    /*-------------------------------解析出sql中的表名--------------------------------------------*/

    private static List<String> getSqlLines(String originSql) {
        String[] lines = originSql.split("\\v");
        List<String> newLines = new ArrayList<>();
        for (String line : lines) {
            String trimLine = line.trim();
            if ("".equals(trimLine) || trimLine.startsWith("--") || trimLine.startsWith("#")) {
                continue;
            }
            newLines.add(trimLine);
        }
        return newLines;
    }

    private static  String getInlineSql(String originSql) {
        List<String> newLines = getSqlLines(originSql);
        StringBuilder sql = new StringBuilder();
        newLines.forEach(str -> sql.append(str).append(" "));
        return sql.toString();
    }

    public static Set<String> getTablesFromSql(String originSql) {
        Set<String> tableSet = new TreeSet<>();
        String sql = getInlineSql(originSql);
        // 首先，表名肯定是跟在这些关键词后面的
        String[] sqlFrag = sql.split("from|join|FROM|JOIN");
        for (int i = 1; i < sqlFrag.length; i++) {
            String trimFrag = sqlFrag[i].trim();
            // 如果有子查询的话，那么from后面就是跟着 '(' 但这不是我们想要的，因此pass
            if (!trimFrag.startsWith("(")) {
                String tableName = trimFrag.split(" ")[0];
                if (tableName.contains("`")) {
                    tableName = tableName.replace("`", "");
                }
                // 这里是将表名前面的限定名去掉了，可以根据自己的需求来
                if (tableName.contains(".")) {
                    tableName = tableName.substring(tableName.indexOf('.') + 1);
                }
                tableSet.add(tableName);
            }
        }
        return tableSet;
    }
}
