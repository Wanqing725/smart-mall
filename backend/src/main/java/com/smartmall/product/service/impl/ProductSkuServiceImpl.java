package com.smartmall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.product.dto.ProductSkuDTO;
import com.smartmall.product.entity.Product;
import com.smartmall.product.entity.ProductSku;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.product.mapper.ProductSkuMapper;
import com.smartmall.product.service.ProductSkuService;
import com.smartmall.product.vo.ProductSkuVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品SKU服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductSkuServiceImpl extends BaseServiceImpl<ProductSkuMapper, ProductSku>
        implements ProductSkuService {

    private final ProductMapper productMapper;

    @Override
    public void add(Long productId, ProductSkuDTO dto) {
        AssertUtil.notNull(productId, "商品ID不能为空");
        AssertUtil.notNull(productMapper.selectById(productId), "商品不存在");
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getSkuCode, dto.getSkuCode())) == 0, "SKU编码已存在");
        ProductSku sku = BeanCopyUtils.copy(dto, ProductSku.class);
        sku.setId(null);
        sku.setProductId(productId);
        baseMapper.insert(sku);
    }

    @Override
    public void update(ProductSkuDTO dto) {
        AssertUtil.notNull(dto.getId(), "SKU ID不能为空");
        ProductSku exists = baseMapper.selectById(dto.getId());
        AssertUtil.notNull(exists, "SKU不存在");
        ProductSku sku = BeanCopyUtils.copy(dto, ProductSku.class);
        sku.setProductId(exists.getProductId());
        baseMapper.updateById(sku);
    }

    @Override
    public void delete(Long id) {
        AssertUtil.notNull(id, "SKU ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "SKU不存在");
        baseMapper.deleteById(id);
    }

    @Override
    public List<ProductSkuVO> listByProduct(Long productId) {
        List<ProductSku> skus = baseMapper.selectList(new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, productId)
                .orderByAsc(ProductSku::getId));
        return BeanCopyUtils.copyList(skus, ProductSkuVO.class);
    }
}
