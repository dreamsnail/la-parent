package com.kylin.common.core.config;

import com.alibaba.fastjson2.JSON;
import com.kylin.common.core.entity.DataEntity;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.web.bind.WebDataBinder;

import static org.assertj.core.api.Assertions.assertThat;

class DataBinderSecurityAdviceTest {

    @Getter
    @Setter
    static class TestEntity extends DataEntity<TestEntity> {
        private String name;
    }

    private TestEntity bind(MutablePropertyValues values) {
        TestEntity target = new TestEntity();
        WebDataBinder binder = new WebDataBinder(target);
        new DataBinderSecurityAdvice().disallowServerOnlyFields(binder);
        binder.bind(values);
        return target;
    }

    @Test
    void queryParamCannotSetSqlFilter() {
        MutablePropertyValues values = new MutablePropertyValues();
        values.add("name", "abc");
        values.add("sqlFilter", "1=1) or (1=1");

        TestEntity entity = bind(values);

        assertThat(entity.getName()).isEqualTo("abc");
        assertThat(entity.getSqlFilter()).isNull();
    }

    @Test
    void disallowedFieldMatchingIsCaseInsensitive() {
        MutablePropertyValues values = new MutablePropertyValues();
        values.add("SQLFILTER", "1=0");

        assertThat(bind(values).getSqlFilter()).isNull();
    }

    @Test
    void queryParamCannotReachQueryWrapper() {
        MutablePropertyValues values = new MutablePropertyValues();
        values.add("queryWrapper.entity.name", "x");

        TestEntity entity = bind(values);

        assertThat(entity.getQueryWrapper().getEntity()).isNull();
    }

    @Test
    void jsonBodyCannotSetSqlFilter() {
        TestEntity entity = JSON.parseObject("{\"name\":\"abc\",\"sqlFilter\":\"1=0\"}", TestEntity.class);

        assertThat(entity.getName()).isEqualTo("abc");
        assertThat(entity.getSqlFilter()).isNull();
    }

    @Test
    void serverSideCodeCanStillSetSqlFilter() {
        TestEntity entity = new TestEntity();
        entity.setSqlFilter("status = '0'");

        assertThat(entity.getSqlFilter()).isEqualTo("status = '0'");
    }
}
