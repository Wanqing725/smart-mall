package com.smartmall.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.admin.dto.LogQuery;
import com.smartmall.admin.service.AdminLogService;
import com.smartmall.admin.vo.LoginLogVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.user.entity.LoginLog;
import com.smartmall.user.mapper.LoginLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后台日志服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminLogServiceImpl implements AdminLogService {

    private final LoginLogMapper loginLogMapper;

    @Override
    public PageResult<LoginLogVO> page(LogQuery query) {
        Page<LoginLog> result = loginLogMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<LoginLog>()
                        .like(StrUtil.isNotBlank(query.getUsername()), LoginLog::getUsername, query.getUsername())
                        .eq(query.getStatus() != null, LoginLog::getStatus, query.getStatus())
                        .orderByDesc(LoginLog::getLoginTime));
        List<LoginLogVO> records = BeanCopyUtils.copyList(result.getRecords(), LoginLogVO.class);
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }
}
