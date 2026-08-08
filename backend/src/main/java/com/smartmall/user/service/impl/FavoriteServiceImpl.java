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
import com.smartmall.user.dto.FavoriteDTO;
import com.smartmall.user.entity.Favorite;
import com.smartmall.user.mapper.FavoriteMapper;
import com.smartmall.user.service.FavoriteService;
import com.smartmall.user.vo.FavoriteVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品收藏服务实现
 */
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl extends BaseServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private final ProductMapper productMapper;

    @Override
    public void add(FavoriteDTO dto) {
        Long userId = currentUserId();
        AssertUtil.notNull(productMapper.selectById(dto.getProductId()), "商品不存在");
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, dto.getProductId())) == 0, "商品已收藏");

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(dto.getProductId());
        baseMapper.insert(favorite);
    }

    @Override
    public void remove(Long id) {
        Favorite favorite = getOwnedFavorite(id);
        baseMapper.deleteById(favorite.getId());
    }

    @Override
    public void removeByProduct(Long productId) {
        Long userId = currentUserId();
        baseMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId));
    }

    @Override
    public PageResult<FavoriteVO> page(PageQuery query) {
        Long userId = currentUserId();
        Page<Favorite> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime));

        List<Long> productIds = result.getRecords().stream().map(Favorite::getProductId).toList();
        Map<Long, Product> productMap = productIds.isEmpty() ? Map.of()
                : productMapper.selectBatchIds(productIds).stream()
                        .collect(Collectors.toMap(Product::getId, p -> p));

        List<FavoriteVO> records = result.getRecords().stream().map(favorite -> {
            Product product = productMap.get(favorite.getProductId());
            return FavoriteVO.builder()
                    .id(favorite.getId())
                    .productId(favorite.getProductId())
                    .productName(product == null ? null : product.getName())
                    .productImage(product == null ? null : product.getMainImage())
                    .productStatus(product == null ? null : product.getStatus())
                    .createTime(favorite.getCreateTime())
                    .build();
        }).toList();
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public boolean isFavorite(Long productId) {
        Long userId = currentUserId();
        return baseMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId)) > 0;
    }

    /**
     * 获取归属当前用户的收藏
     */
    private Favorite getOwnedFavorite(Long id) {
        AssertUtil.notNull(id, "收藏ID不能为空");
        Favorite favorite = baseMapper.selectById(id);
        AssertUtil.notNull(favorite, "收藏记录不存在");
        Long userId = currentUserId();
        AssertUtil.isTrue(userId.equals(favorite.getUserId()), "无权操作该收藏");
        return favorite;
    }

    private Long currentUserId() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        return userId;
    }
}
