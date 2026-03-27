package com.mdxq.mall.product.service.impl;

import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mdxq.mall.product.entity.ProductAttributeValue;
import com.mdxq.mall.product.mapper.ProductAttributeValueMapper;
import com.mdxq.mall.product.service.ProductAttributeValueService;
import org.springframework.stereotype.Service;

/**
 *  服务层实现。
 *
 * @author zyy
 * @since 2025-01-12
 */
@Service
public class ProductAttributeValueServiceImpl extends ServiceImpl<ProductAttributeValueMapper, ProductAttributeValue>  implements ProductAttributeValueService{

}
