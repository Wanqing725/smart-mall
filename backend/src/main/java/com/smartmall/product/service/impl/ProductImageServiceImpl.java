package com.smartmall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.product.dto.ProductImageDTO;
import com.smartmall.product.entity.Product;
import com.smartmall.product.entity.ProductImage;
import com.smartmall.product.mapper.ProductImageMapper;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.product.service.ProductImageService;
import com.smartmall.product.vo.ProductImageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品图片服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl extends BaseServiceImpl<ProductImageMapper, ProductImage>
        implements ProductImageService {

    private final ProductMapper productMapper;

    @Override
    public void add(Long productId, ProductImageDTO dto) {
        AssertUtil.notNull(productId, "商品ID不能为空");
        AssertUtil.notNull(productMapper.selectById(productId), "商品不存在");
        ProductImage image = BeanCopyUtils.copy(dto, ProductImage.class);
        image.setId(null);
        image.setProductId(productId);
        baseMapper.insert(image);
    }

    @Override
    public void delete(Long id) {
        AssertUtil.notNull(id, "图片ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "图片不存在");
        baseMapper.deleteById(id);
    }

    @Override
    public List<ProductImageVO> listByProduct(Long productId) {
        List<ProductImage> images = baseMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, productId)
                .orderByAsc(ProductImage::getSortOrder)
                .orderByAsc(ProductImage::getId));
        return BeanCopyUtils.copyList(images, ProductImageVO.class);
    }
}
