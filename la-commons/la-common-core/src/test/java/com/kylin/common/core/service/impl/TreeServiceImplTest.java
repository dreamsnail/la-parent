package com.kylin.common.core.service.impl;

import com.kylin.common.core.entity.DataEntity;
import com.kylin.common.core.entity.TreeEntity;
import com.kylin.common.core.exception.CheckException;
import com.kylin.common.core.mapper.TreeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 4.0：TreeServiceImpl.generateTreeEntity() 这段自动维护 parentIds/treeLabels/treeSorts
 * 的逻辑是私有方法，只能通过 insert()/update()/save() 间接验证；这类"父节点信息拼接错了
 * 但编译期完全看不出来"的 bug 正是 F12 清理时在 SysRegionService 里发现过的那种问题，
 * 之前完全没有测试覆盖。这里用 mock mapper（不需要真实数据库/Spring 容器）验证树形字段
 * 的拼接规则和"停用节点不允许挂子节点"的校验。
 */
class TreeServiceImplTest {

    /** 测试专用最小具体实体 */
    static class TestNode extends TreeEntity<TestNode> {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        @Override
        public String getLabel() {
            return name;
        }
    }

    interface TestNodeMapper extends TreeMapper<TestNode> {
    }

    static class TestNodeService extends TreeServiceImpl<TestNodeMapper, TestNode> {
    }

    private TestNodeMapper mapper;
    private TestNodeService service;

    @BeforeEach
    void setUp() {
        mapper = mock(TestNodeMapper.class);
        service = new TestNodeService();
        service.mapper = mapper;
    }

    @Test
    void save_insertingRootNode_setsParentIdToZeroAndDefaultTreeSort() {
        TestNode node = new TestNode();
        node.setName("根节点");
        when(mapper.insert(any(TestNode.class))).thenReturn(1);

        service.save(node);

        ArgumentCaptor<TestNode> captor = ArgumentCaptor.forClass(TestNode.class);
        verify(mapper).insert(captor.capture());
        TestNode saved = captor.getValue();

        assertThat(saved.getParentId()).isEqualTo(0L);
        assertThat(saved.getParentIds()).isEqualTo("0,");
        assertThat(saved.getTreeLabels()).isEqualTo("/根节点");
        assertThat(saved.getTreeSort()).isEqualTo(TreeEntity.DEFAULT_TREE_SORT);
        assertThat(saved.getTreeSorts()).isEqualTo("00030,");
        // save() 走的是新增分支，应该走 perInsert() 补默认状态
        assertThat(saved.getStatus()).isEqualTo(DataEntity.STATUS_NORMAL);
    }

    @Test
    void save_insertingChildNode_extendsParentsTreeFieldsRatherThanReplacingThem() {
        TestNode parent = new TestNode();
        parent.setName("父节点");
        parent.setParentIds("0,");
        parent.setTreeLabels("/父节点");
        parent.setTreeSorts("00030,");
        parent.setStatus(DataEntity.STATUS_NORMAL);
        when(mapper.selectById(10L)).thenReturn(parent);
        when(mapper.insert(any(TestNode.class))).thenReturn(1);

        TestNode child = new TestNode();
        child.setName("子节点");
        child.setParentId(10L);
        child.setTreeSort(50);

        service.save(child);

        ArgumentCaptor<TestNode> captor = ArgumentCaptor.forClass(TestNode.class);
        verify(mapper).insert(captor.capture());
        TestNode saved = captor.getValue();

        // 子节点的父节点列表/名称路径/排序路径都应该是在父节点已有值的基础上拼接，不是从零开始
        assertThat(saved.getParentIds()).isEqualTo("0,10,");
        assertThat(saved.getTreeLabels()).isEqualTo("/父节点/子节点");
        assertThat(saved.getTreeSorts()).isEqualTo("00030,00050,");
    }

    @Test
    void save_underDisabledParent_throwsCheckException() {
        TestNode disabledParent = new TestNode();
        disabledParent.setName("已停用父节点");
        disabledParent.setStatus(DataEntity.STATUS_DISABLE);
        when(mapper.selectById(10L)).thenReturn(disabledParent);

        TestNode child = new TestNode();
        child.setName("子节点");
        child.setParentId(10L);

        assertThatThrownBy(() -> service.save(child))
                .isInstanceOf(CheckException.class);

        verify(mapper, never()).insert(any(TestNode.class));
    }

    @Test
    void update_movingNodeUnderItsOwnDescendant_throwsCheckException() {
        // 节点 1 试图把自己挪到它自己的子节点 2 下面，形成环——必须拒绝
        TestNode moving = new TestNode();
        moving.setName("被移动节点");
        moving.setParentId(2L);
        // id 是 DataEntity 私有字段，通过 TableId 主键反射不方便在测试里直接 set，
        // 这里改用 spy 让 getId() 返回固定值，避免依赖 MyBatis-Plus 的内部机制
        TestNode movingSpy = spy(moving);
        doReturn(1L).when(movingSpy).getId();

        when(mapper.selectObjs(any())).thenReturn(Collections.singletonList(2L));

        assertThatThrownBy(() -> service.update(movingSpy))
                .isInstanceOf(CheckException.class);

        verify(mapper, never()).updateById(any(TestNode.class));
    }

    @Test
    void convertChildList_assemblesHierarchyOrderedByTreeSort() {
        TestNode root = new TestNode();
        root.setName("root");
        // 用 spy 固定 id，方便手工构造父子关系而不依赖数据库自增
        TestNode rootSpy = spy(root);
        doReturn(1L).when(rootSpy).getId();
        rootSpy.setParentId(0L);

        TestNode childB = childOf(2L, 1L, "B", 20);
        TestNode childA = childOf(3L, 1L, "A", 10);

        List<TestNode> result = service.convertChildList(Arrays.asList(rootSpy, childB, childA), 0L);

        assertThat(result).hasSize(1);
        TestNode assembledRoot = result.get(0);
        assertThat(assembledRoot.getChildren()).extracting(TestNode::getName)
                .containsExactly("A", "B"); // 按 treeSort 升序，不是插入顺序
    }

    private TestNode childOf(long id, long parentId, String name, int treeSort) {
        TestNode node = new TestNode();
        node.setName(name);
        node.setParentId(parentId);
        node.setTreeSort(treeSort);
        TestNode spyNode = spy(node);
        doReturn(id).when(spyNode).getId();
        return spyNode;
    }
}
