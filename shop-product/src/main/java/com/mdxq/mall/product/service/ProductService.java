package com.mdxq.mall.product.service;

import com.mybatisflex.core.service.IService;
import com.mdxq.mall.product.entity.Product;

/**
 *  服务层。
 *
 * @author zyy
 * @since 2025-01-12
 */
public interface ProductService extends IService<Product> {
    boolean updateStock(Long id,Integer num);

}
