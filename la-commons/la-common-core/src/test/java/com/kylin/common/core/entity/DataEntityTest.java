package com.kylin.common.core.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 4.0：DataEntity 是几乎所有实体的公共基类，perInsert() 的默认状态填充逻辑
 * 之前完全没有测试覆盖。
 */
class DataEntityTest {

    /** 测试专用的最小具体子类——DataEntity 本身是抽象类，字段/perInsert 逻辑都在父类里 */
    static class TestEntity extends DataEntity<TestEntity> {
    }

    @Test
    void perInsert_fillsDefaultNormalStatus_whenStatusNotSet() {
        TestEntity entity = new TestEntity();

        entity.perInsert();

        assertThat(entity.getStatus()).isEqualTo(DataEntity.STATUS_NORMAL);
    }

    @Test
    void perInsert_doesNotOverwriteExplicitlySetStatus() {
        TestEntity entity = new TestEntity();
        entity.setStatus(DataEntity.STATUS_DISABLE);

        entity.perInsert();

        // 调用方如果已经显式指定了状态（比如新建就直接禁用），perInsert 不应该覆盖它
        assertThat(entity.getStatus()).isEqualTo(DataEntity.STATUS_DISABLE);
    }

    @Test
    void perUpdate_isANoOpAndDoesNotTouchStatus() {
        TestEntity entity = new TestEntity();
        entity.setStatus(DataEntity.STATUS_DISABLE);

        entity.perUpdate();

        assertThat(entity.getStatus()).isEqualTo(DataEntity.STATUS_DISABLE);
    }
}
