package com.mdxq.mall.product.controller;

import com.github.xiaoymin.knife4j.core.util.StrUtil;
import com.mdxq.mall.product.dto.ProductSearchDTO;
import com.mdxq.mall.response.R;
import com.mdxq.mall.vo.ProductBaseInfoVo;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateWrapper;
import com.mybatisflex.core.util.UpdateEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.mdxq.mall.product.entity.Product;
import com.mdxq.mall.product.service.ProductService;

import java.util.Arrays;
import java.util.List;

/**
 *  控制层。
 *
 * @author zyy
 * @since 2025-01-12
 */
@RestController
@RequestMapping("/api/v1/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 添加。
     *
     * @param product 
     * @return {@code true} 添加成功，{@code false} 添加失败
     */
    @PostMapping("save")
    public R save(@RequestBody Product product) {
        return R.ok(productService.save(product));
    }

    /**
     * 根据主键删除。
     *
     * @param id 主键
     * @return {@code true} 删除成功，{@code false} 删除失败
     */
    @DeleteMapping("remove/{id}")
    public boolean remove(@PathVariable Long id) {
        return productService.removeById(id);
    }

    /**
     *
     * @param ids
     * @param publishStatus
     * @return
     */
    @PostMapping("update/publishStatus")
    public R updatePublishStatus(@RequestParam Long ids, @RequestParam int publishStatus) {
        Product product = productService.getById(ids);
        if (product != null){
            product.setPublishStatus(publishStatus);
            productService.updateById(product);
            return R.ok(true);
        }
        return R.error();
    }

    @PostMapping("update/newStatus")
    public R updateNewStatus(@RequestParam Long ids, @RequestParam int newStatus) {
        Product product = productService.getById(ids);
        if (product != null){
            product.setPublishStatus(newStatus);
            productService.updateById(product);
            return R.ok(true);
        }
        return R.error();
    }
    @PostMapping("update/recommendStatus")
    public R updateRecommendStatus(@RequestParam Long ids, @RequestParam int recommendStatus) {
        Product product = productService.getById(ids);
        if (product != null){
            product.setPublishStatus(recommendStatus);
            productService.updateById(product);
            return R.ok(true);
        }
        return R.error();
    }

    /**
     *
     * @param product
     * @return
     */
    @PostMapping("update")
    public R update(@RequestBody Product product){
        return R.ok(productService.updateById(product));
    }
    /**
     * 查询所有。
     *
     * @return 所有数据
     */
    @GetMapping("list")
    public R list() {
        return R.ok(productService.list());
    }

    /**
     * 根据主键获取详细信息。
     *
     * @param id 主键
     * @return 详情
     */
    @GetMapping("getInfo/{id}")
    public R getInfo(@PathVariable Long id) {
        return R.ok(productService.getById(id));
    }
    /**
     * 根据主键获取基本信息。
     *
     * @param id 主键
     * @return 详情
     */
    @GetMapping("getBaseInfo/{id}")
    public R getBaseInfo(@PathVariable Long id) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id",id);
        queryWrapper.select("id","name","product_sn","price","stock");
        return R.ok(productService.getOneAs(queryWrapper, ProductBaseInfoVo.class));
    }

    /**
     * 分页查询。
     *
     * @param page 分页对象
     * @return 分页对象
     */
    @GetMapping("page")
    public R page(Page<Product> page, ProductSearchDTO dto) {
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StrUtil.isNotBlank(dto.getProductSn())){
            queryWrapper.eq("product_sn",dto.getProductSn());
        }
        if (StrUtil.isNotBlank(dto.getKeyword())){
            queryWrapper.like("keywords",dto.getKeyword());
        }
        if (dto.getVerifyStatus()!=null){
            queryWrapper.eq("verify_status",dto.getVerifyStatus());
        }
        if (dto.getPublishStatus()!=null){
            queryWrapper.eq("publish_status",dto.getPublishStatus());
        }
        if (dto.getProductCategoryId()!=null){
            queryWrapper.eq("product_category_id",dto.getProductCategoryId());
        }
        if (dto.getBrandId()!=null){
            queryWrapper.eq("brand_id",dto.getBrandId());
        }
        return R.ok(productService.page(page,queryWrapper));
    }

    @PostMapping("update/deleteStatus")
    public R updateDeleteStatus(@RequestParam String ids,@RequestParam Integer deleteStatus){

            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.in("id",ids.split(","));
            queryWrapper.select("id","delete_status");
            List<Product> productList = productService.list(queryWrapper);
            for (Product product : productList){
                product.setDeleteStatus(deleteStatus);
            }
            return R.ok(productService.updateBatch(productList,true));
    }
    /**
     * 买家退货后恢复商品的库存（退货的商品重新入库）
     * @return
     */
    @PostMapping("restocking")
    public R restocking(@RequestParam Long pid,@RequestParam Integer num){
        return R.ok(productService.updateStock(pid,num));
    }

}
