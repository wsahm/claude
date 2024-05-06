package com.sunsheen.mom.base.source.pojo.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConflictTypeTest {
    @Test
    void test_1() {
        // 确保重构前后行为一致
        assertEquals(ConflictType.NORMAL.toString(), ConflictType.NORMAL.getCode());
        assertEquals(ConflictType.NOT_FOUND.toString(), ConflictType.NOT_FOUND.getCode());
        assertEquals(ConflictType.VERSION_INCONSISTENCY.toString(), ConflictType.VERSION_INCONSISTENCY.getCode());

        assertEquals(ConflictType.NORMAL_TEXT.toString(), ConflictType.NORMAL.getValue());
        assertEquals(ConflictType.NOT_FOUND_TEXT.toString(), ConflictType.NOT_FOUND.getValue());
        assertEquals(ConflictType.VERSION_INCONSISTENCY_TEXT.toString(), ConflictType.VERSION_INCONSISTENCY.getValue());
    }
}
