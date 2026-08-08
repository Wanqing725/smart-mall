package com.smartmall;

import com.smartmall.common.utils.BeanCopyUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Bean 拷贝工具单元测试
 */
class BeanCopyUtilsTest {

    @Test
    void copyProperties() {
        Source source = new Source("smart-mall", 1);
        Target target = BeanCopyUtils.copy(source, Target.class);
        Assertions.assertEquals("smart-mall", target.getName());
        Assertions.assertEquals(1, target.getCount());
    }

    @Test
    void copyList() {
        List<Source> sources = List.of(new Source("a", 1), new Source("b", 2));
        List<Target> targets = BeanCopyUtils.copyList(sources, Target.class);
        Assertions.assertEquals(2, targets.size());
        Assertions.assertEquals("b", targets.get(1).getName());
    }

    public static class Source {
        private String name;
        private Integer count;

        public Source() {
        }

        public Source(String name, Integer count) {
            this.name = name;
            this.count = count;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }

    public static class Target {
        private String name;
        private Integer count;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }
}
