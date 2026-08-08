package com.smartmall.product.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.category.entity.Category;
import com.smartmall.category.mapper.CategoryMapper;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.product.dto.ProductDTO;
import com.smartmall.product.dto.AdminProductQuery;
import com.smartmall.product.dto.ProductImageDTO;
import com.smartmall.product.dto.ProductSkuDTO;
import com.smartmall.product.dto.ProductStatusDTO;
import com.smartmall.product.dto.SearchQuery;
import com.smartmall.product.entity.Brand;
import com.smartmall.product.entity.Product;
import com.smartmall.product.entity.ProductImage;
import com.smartmall.product.entity.ProductSku;
import com.smartmall.product.mapper.BrandMapper;
import com.smartmall.product.mapper.ProductImageMapper;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.product.mapper.ProductSkuMapper;
import com.smartmall.product.service.ProductImageService;
import com.smartmall.product.service.ProductService;
import com.smartmall.product.service.ProductSkuService;
import com.smartmall.product.vo.ProductDetailVO;
import com.smartmall.product.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 商品服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends BaseServiceImpl<ProductMapper, Product> implements ProductService {

    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;
    private final ProductSkuMapper productSkuMapper;
    private final ProductImageMapper productImageMapper;
    private final ProductSkuService skuService;
    private final ProductImageService imageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ProductDTO dto) {
        AssertUtil.isTrue(CollUtil.isNotEmpty(dto.getSkus()), "至少需要一个SKU");
        Product product = BeanCopyUtils.copy(dto, Product.class);
        product.setId(null);
        baseMapper.insert(product);
        for (ProductSkuDTO skuDto : dto.getSkus()) {
            skuService.add(product.getId(), skuDto);
        }
        for (ProductImageDTO imageDto : dto.getImages()) {
            imageService.add(product.getId(), imageDto);
        }
    }

    @Override
    @CacheEvict(cacheNames = "productDetail", allEntries = true)
    public void update(ProductDTO dto) {
        AssertUtil.notNull(dto.getId(), "商品ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(dto.getId()), "商品不存在");
        Product product = BeanCopyUtils.copy(dto, Product.class);
        baseMapper.updateById(product);
    }

    @Override
    @CacheEvict(cacheNames = "productDetail", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        AssertUtil.notNull(id, "商品ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "商品不存在");
        baseMapper.deleteById(id);
        productSkuMapper.delete(new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, id));
        productImageMapper.delete(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, id));
    }

    @Override
    @CacheEvict(cacheNames = "productDetail", allEntries = true)
    public void updateStatus(Long id, ProductStatusDTO dto) {
        AssertUtil.notNull(id, "商品ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "商品不存在");
        Product update = new Product();
        update.setId(id);
        update.setStatus(dto.getStatus());
        baseMapper.updateById(update);
    }

    @Override
    public PageResult<ProductVO> adminPage(AdminProductQuery query) {
        Page<Product> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<Product>()
                        .like(StrUtil.isNotBlank(query.getKeyword()), Product::getName, query.getKeyword())
                        .eq(query.getStatus() != null, Product::getStatus, query.getStatus())
                        .orderByDesc(Product::getCreateTime));
        return buildPageResult(result);
    }

    @Override
    public PageResult<ProductVO> search(SearchQuery query) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.and(w -> w.like("name", query.getKeyword())
                    .or().like("subtitle", query.getKeyword()));
        }
        wrapper.eq(query.getCategoryId() != null, "category_id", query.getCategoryId());
        wrapper.eq(query.getBrandId() != null, "brand_id", query.getBrandId());
        wrapper.eq(query.getIsHot() != null && query.getIsHot() == 1, "is_hot", 1);
        wrapper.eq(query.getIsNew() != null && query.getIsNew() == 1, "is_new", 1);
        wrapper.eq(query.getIsRecommend() != null && query.getIsRecommend() == 1, "is_recommend", 1);
        if (query.getMinPrice() != null || query.getMaxPrice() != null) {
            StringBuilder priceSql = new StringBuilder("SELECT product_id FROM product_sku WHERE deleted = 0");
            if (query.getMinPrice() != null) {
                priceSql.append(" AND price >= ").append(query.getMinPrice().toPlainString());
            }
            if (query.getMaxPrice() != null) {
                priceSql.append(" AND price <= ").append(query.getMaxPrice().toPlainString());
            }
            wrapper.inSql("id", priceSql.toString());
        }
        Page<Product> result = baseMapper.selectPage(query.toPage(), applySort(wrapper, query.getSort()));
        return buildPageResult(result);
    }

    @Override
    @Cacheable(cacheNames = "productDetail", key = "#id")
    public ProductDetailVO detail(Long id) {
        AssertUtil.notNull(id, "商品ID不能为空");
        Product product = baseMapper.selectById(id);
        AssertUtil.notNull(product, "商品不存在");
        AssertUtil.isTrue(product.getStatus() != null && product.getStatus() == 1, "商品已下架");

        ProductDetailVO vo = BeanCopyUtils.copy(product, ProductDetailVO.class);
        Category category = categoryMapper.selectById(product.getCategoryId());
        vo.setCategoryName(category == null ? null : category.getName());
        if (product.getBrandId() != null) {
            Brand brand = brandMapper.selectById(product.getBrandId());
            vo.setBrandName(brand == null ? null : brand.getName());
        }
        vo.setSkus(skuService.listByProduct(product.getId()).stream()
                .filter(sku -> sku.getStatus() != null && sku.getStatus() == 1)
                .toList());
        vo.setImages(imageService.listByProduct(product.getId()));
        return vo;
    }

    /**
     * 组装商品列表（含分类/品牌名称与最低售价）
     */
    private PageResult<ProductVO> buildPageResult(Page<Product> page) {
        List<ProductVO> records = new ArrayList<>();
        if (!page.getRecords().isEmpty()) {
            List<Long> productIds = page.getRecords().stream().map(Product::getId).toList();
            Map<Long, BigDecimal> minPriceMap = productSkuMapper.selectMaps(new QueryWrapper<ProductSku>()
                            .select("product_id", "MIN(price) AS min_price")
                            .in("product_id", productIds)
                            .groupBy("product_id"))
                    .stream()
                    .collect(Collectors.toMap(
                            map -> ((Number) map.get("product_id")).longValue(),
                            map -> new BigDecimal(map.get("min_price").toString())));

            List<Long> categoryIds = page.getRecords().stream().map(Product::getCategoryId).distinct().toList();
            Map<Long, String> categoryNames = categoryIds.isEmpty() ? Map.of()
                    : categoryMapper.selectBatchIds(categoryIds).stream()
                            .collect(Collectors.toMap(Category::getId, Category::getName));
            List<Long> brandIds = page.getRecords().stream().map(Product::getBrandId)
                    .filter(Objects::nonNull).distinct().toList();
            Map<Long, String> brandNames = brandIds.isEmpty() ? Map.of()
                    : brandMapper.selectBatchIds(brandIds).stream()
                            .collect(Collectors.toMap(Brand::getId, Brand::getName));

            records = page.getRecords().stream().map(product -> ProductVO.builder()
                    .id(product.getId())
                    .categoryId(product.getCategoryId())
                    .categoryName(categoryNames.get(product.getCategoryId()))
                    .brandId(product.getBrandId())
                    .brandName(product.getBrandId() == null ? null : brandNames.get(product.getBrandId()))
                    .name(product.getName())
                    .subtitle(product.getSubtitle())
                    .mainImage(product.getMainImage())
                    .status(product.getStatus())
                    .isHot(product.getIsHot())
                    .isNew(product.getIsNew())
                    .isRecommend(product.getIsRecommend())
                    .sales(product.getSales())
                    .minPrice(minPriceMap.get(product.getId()))
                    .createTime(product.getCreateTime())
                    .build()).toList();
        }
        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 应用排序：newest / price_asc / price_desc
     */
    private QueryWrapper<Product> applySort(QueryWrapper<Product> wrapper, String sort) {
        String priceOrder = "(SELECT MIN(price) FROM product_sku WHERE product_id = product.id AND deleted = 0)";
        if ("sales_desc".equals(sort)) {
            wrapper.orderByDesc("sales");
        } else if ("recommend".equals(sort)) {
            wrapper.orderByDesc("is_recommend").orderByDesc("is_hot").orderByDesc("create_time");
        } else if ("price_asc".equals(sort)) {
            wrapper.orderByAsc(true, priceOrder);
        } else if ("price_desc".equals(sort)) {
            wrapper.orderByDesc(true, priceOrder);
        } else {
            wrapper.orderByDesc("create_time");
        }
        return wrapper;
    }
}
