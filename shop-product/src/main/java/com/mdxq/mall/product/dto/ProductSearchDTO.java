package com.mdxq.mall.product.dto;

import lombok.Data;

@Data
public class ProductSearchDTO {
    private String keyword;//商品名称
    private Integer publishStatus;//上架状态
    private Integer verifyStatus;//审核状态
    private String productSn;//货号
    private Long productCategoryId;//分类Id
    private String brandId;//品牌Id
}
