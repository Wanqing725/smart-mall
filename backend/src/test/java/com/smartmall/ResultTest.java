package com.smartmall;

import com.smartmall.common.api.Result;
import com.smartmall.common.enums.ResultCode;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 统一返回结果单元测试
 */
class ResultTest {

    @Test
    void success() {
        Result<String> result = Result.success("ok");
        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals("ok", result.getData());
    }

    @Test
    void fail() {
        Result<Void> result = Result.fail(ResultCode.UNAUTHORIZED);
        Assertions.assertEquals(401, result.getCode());
    }
}
