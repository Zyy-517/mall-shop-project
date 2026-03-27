package com.mdxq.mall.product.controller;

import com.mdxq.mall.product.service.ProductAttributeService;
import com.mdxq.mall.response.R;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.mdxq.mall.product.entity.ProductAttributeCategory;
import com.mdxq.mall.product.service.ProductAttributeCategoryService;

import java.util.List;

/**
 *  控制层。
 *
 * @author zyy
 * @since 2025-01-12
 */
@RestController
@RequestMapping("/api/v1/productAttribute/category")
public class ProductAttributeCategoryController {

    @Autowired
    private ProductAttributeCategoryService productAttributeCategoryService;

    /**
     * 添加。
     *
     * @param name
     * @return {@code true} 添加成功，{@code false} 添加失败
     */
    @PostMapping("save")
    public R save(@RequestParam String name) {
        ProductAttributeCategory productAttributeCategory = new ProductAttributeCategory();
        productAttributeCategory.setName(name);
        return R.ok(productAttributeCategoryService.save(productAttributeCategory));
    }

    /**
     * 根据主键删除。
     *
     * @param id 主键
     * @return {@code true} 删除成功，{@code false} 删除失败
     */
    @GetMapping("remove/{id}")
    public R remove(@PathVariable Long id) {
        return R.ok(productAttributeCategoryService.removeById(id));
    }

    /**
     * 根据主键更新。
     *
     * @param productAttributeCategory 
     * @return {@code true} 更新成功，{@code false} 更新失败
     */
    @PutMapping("update")
    public R update(@RequestBody ProductAttributeCategory productAttributeCategory) {
        return R.ok(productAttributeCategoryService.updateById(productAttributeCategory));
    }

    /**
     * 查询所有。
     *
     * @return 所有数据
     */
    @GetMapping("list")
    public R list() {
        return R.ok(productAttributeCategoryService.list());
    }

    @Autowired
    private ProductAttributeService productAttributeService;
    /**
     * 查询所有。
     *
     * @return 所有数据
     */
    @GetMapping("list/withAttr")
    public R listWithAttr() {
        List<ProductAttributeCategory> list = productAttributeCategoryService.list();
        QueryWrapper queryWrapper = new QueryWrapper();
        list.forEach(attrCate ->{
            queryWrapper.clear();
            queryWrapper.eq("product_attribute_category_id",attrCate.getId());
            attrCate.setProductAttributeList(productAttributeService.list(queryWrapper));
        });
        return R.ok(list);
    }
    /**
     * 根据主键获取详细信息。
     *
     * @param id 主键
     * @return 详情
     */
    @PostMapping("getInfo/{id}")
    public R getInfo(@PathVariable Long id,String name) {
        ProductAttributeCategory productAttributeCategory = productAttributeCategoryService.getById(id);
        productAttributeCategory.setName(name);
        return R.ok(productAttributeCategoryService.updateById(productAttributeCategory));
    }

    /**
     * 分页查询。
     *
     * @param page 分页对象
     * @return 分页对象
     */
    @GetMapping("page")
    public R page(Page<ProductAttributeCategory> page) {
        return R.ok(productAttributeCategoryService.page(page));
    }

}
