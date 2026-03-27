package com.mdxq.mall.vo;

import lombok.Data;

//商品基本信息vo类，用于商品服务和营销服务之间的传递信息
@Data
public class ProductBaseInfoVo {
    private Long id;
    private String name;
    private String productSn;
    private Float price;
    private Integer stock;
}
