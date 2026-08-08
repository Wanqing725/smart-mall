package com.smartmall.user.service;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.BaseService;
import com.smartmall.user.dto.BrowseRecordDTO;
import com.smartmall.user.entity.BrowseHistory;
import com.smartmall.user.vo.BrowseHistoryVO;

/**
 * 浏览记录服务
 */
public interface BrowseHistoryService extends BaseService<BrowseHistory> {

    /**
     * 记录浏览（同一商品重复浏览时更新时间）
     *
     * @param dto 浏览参数
     */
    void record(BrowseRecordDTO dto);

    /**
     * 分页查询浏览记录
     *
     * @param query 分页参数
     * @return 分页结果
     */
    PageResult<BrowseHistoryVO> page(PageQuery query);
}
