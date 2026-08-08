package com.smartmall.operation.service;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.BaseService;
import com.smartmall.operation.dto.BannerDTO;
import com.smartmall.operation.entity.Banner;
import com.smartmall.operation.vo.BannerVO;

import java.util.List;

/**
 * 轮播图服务
 */
public interface BannerService extends BaseService<Banner> {

    PageResult<BannerVO> page(PageQuery query);

    List<BannerVO> listEnabled();

    void add(BannerDTO dto);

    void update(BannerDTO dto);

    void delete(Long id);
}
