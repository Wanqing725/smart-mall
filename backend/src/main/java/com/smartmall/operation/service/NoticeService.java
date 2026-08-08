package com.smartmall.operation.service;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.BaseService;
import com.smartmall.operation.dto.NoticeDTO;
import com.smartmall.operation.entity.Notice;
import com.smartmall.operation.vo.NoticeVO;

import java.util.List;

/**
 * 公告服务
 */
public interface NoticeService extends BaseService<Notice> {

    /**
     * 分页查询公告（后台）
     */
    PageResult<NoticeVO> page(PageQuery query);

    /**
     * 已发布公告列表（前台）
     */
    List<NoticeVO> listEnabled();

    /**
     * 新增公告
     */
    void add(NoticeDTO dto);

    /**
     * 修改公告
     */
    void update(NoticeDTO dto);

    /**
     * 删除公告
     */
    void delete(Long id);
}
