package com.smartmall.admin.service;

import com.smartmall.admin.vo.StatsOverviewVO;
import com.smartmall.admin.vo.StatsDashboardVO;

import java.util.List;
import java.util.Map;

/**
 * 数据统计服务
 */
public interface AdminStatsService {

    /**
     * 统计概览
     */
    StatsOverviewVO overview();

    /**
     * 近 N 天订单趋势
     *
     * @param days 天数
     * @return 趋势数据
     */
    List<Map<String, Object>> trend(int days);

    /**
     * Dashboard 统计
     */
    StatsDashboardVO dashboard();
}
