package com.mdxq.mall.product.controller;

import com.mdxq.mall.response.R;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import com.mdxq.mall.product.entity.SkuStock;
import com.mdxq.mall.product.service.SkuStockService;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 *  控制层。
 *
 * @author zyy
 * @since 2025-01-12
 */
@RestController
@RequestMapping("/api/v1/sku")
public class SkuStockController {

    @Autowired
    private SkuStockService skuStockService;

    /**
     * 添加。
     *
     * @param skuStock 
     * @return {@code true} 添加成功，{@code false} 添加失败
     */
    @PostMapping("save")
    public boolean save(@RequestBody SkuStock skuStock) {
        return skuStockService.save(skuStock);
    }

    /**
     * 根据主键删除。
     *
     * @param id 主键
     * @return {@code true} 删除成功，{@code false} 删除失败
     */
    @DeleteMapping("remove/{id}")
    public boolean remove(@PathVariable Long id) {
        return skuStockService.removeById(id);
    }

    /**
     * 根据主键更新。
     *
     * @param skuStock 
     * @return {@code true} 更新成功，{@code false} 更新失败
     */
    @PutMapping("update")
    public boolean update(@RequestBody SkuStock skuStock) {
        return skuStockService.updateById(skuStock);
    }

    /**
     * 查询所有。
     *
     * @return 所有数据
     */
    @GetMapping("list/{pid}")
    public R list(@PathVariable Long pid,String keyword) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("product_id",pid);
        queryWrapper.eq("sku_code",keyword);
        queryWrapper.select("sku_code","price","stock","low_stock");
        return R.ok(skuStockService.list(queryWrapper));
    }

    /**
     * 根据主键获取详细信息。
     *
     * @param id 主键
     * @return 详情
     */
    @GetMapping("getInfo/{id}")
    public R getInfo(@PathVariable Long id) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id",id);
        queryWrapper.select("sku_code","price","stock","low_stock");
        return R.ok(skuStockService.getOneAs(queryWrapper,SkuStock.class));
    }

    /**
     * 分页查询。
     *
     * @param page 分页对象
     * @return 分页对象
     */
    @GetMapping("page/{pid}")
    public R page(Page<SkuStock> page,@PathVariable Long id) {
        return R.ok(skuStockService.page(page));
    }

}
