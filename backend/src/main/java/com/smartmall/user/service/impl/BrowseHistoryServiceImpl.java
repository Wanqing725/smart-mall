package com.smartmall.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.security.SecurityUtils;
import com.smartmall.product.entity.Product;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.user.dto.BrowseRecordDTO;
import com.smartmall.user.entity.BrowseHistory;
import com.smartmall.user.mapper.BrowseHistoryMapper;
import com.smartmall.user.service.BrowseHistoryService;
import com.smartmall.user.vo.BrowseHistoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 浏览记录服务实现
 */
@Service
@RequiredArgsConstructor
public class BrowseHistoryServiceImpl extends BaseServiceImpl<BrowseHistoryMapper, BrowseHistory>
        implements BrowseHistoryService {

    private final ProductMapper productMapper;

    @Override
    public void record(BrowseRecordDTO dto) {
        Long userId = currentUserId();
        AssertUtil.notNull(productMapper.selectById(dto.getProductId()), "商品不存在");

        BrowseHistory history = baseMapper.selectOne(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getProductId, dto.getProductId()));
        LocalDateTime now = LocalDateTime.now();
        if (history == null) {
            history = new BrowseHistory();
            history.setUserId(userId);
            history.setProductId(dto.getProductId());
            history.setBrowseTime(now);
            baseMapper.insert(history);
        } else {
            BrowseHistory update = new BrowseHistory();
            update.setId(history.getId());
            update.setBrowseTime(now);
            baseMapper.updateById(update);
        }
    }

    @Override
    public PageResult<BrowseHistoryVO> page(PageQuery query) {
        Long userId = currentUserId();
        Page<BrowseHistory> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<BrowseHistory>()
                        .eq(BrowseHistory::getUserId, userId)
                        .orderByDesc(BrowseHistory::getBrowseTime));

        List<Long> productIds = result.getRecords().stream().map(BrowseHistory::getProductId).toList();
        Map<Long, Product> productMap = productIds.isEmpty() ? Map.of()
                : productMapper.selectBatchIds(productIds).stream()
                        .collect(Collectors.toMap(Product::getId, p -> p));

        List<BrowseHistoryVO> records = result.getRecords().stream().map(history -> {
            Product product = productMap.get(history.getProductId());
            return BrowseHistoryVO.builder()
                    .id(history.getId())
                    .productId(history.getProductId())
                    .productName(product == null ? null : product.getName())
                    .productImage(product == null ? null : product.getMainImage())
                    .browseTime(history.getBrowseTime())
                    .build();
        }).toList();
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    private Long currentUserId() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        return userId;
    }
}
