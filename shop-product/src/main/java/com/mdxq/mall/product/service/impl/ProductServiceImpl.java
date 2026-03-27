package com.mdxq.mall.product.service.impl;

import com.mdxq.mall.product.entity.*;
import com.mdxq.mall.product.mapper.*;
import com.mdxq.mall.response.R;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateWrapper;
import com.mybatisflex.core.util.UpdateEntity;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mdxq.mall.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;

import static cn.hutool.json.XMLTokener.entity;
import static com.mdxq.mall.product.entity.table.ProductTableDef.PRODUCT;

/**
 *  服务层实现。
 *
 * @author zyy
 * @since 2025-01-12
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product>  implements ProductService{
    @Autowired
    private AlbumMapper albumMapper;//商品图册
    @Autowired
    private AlbumPicMapper albumPicMapper;//商品图册图片
    @Autowired
    private ProductAttributeValueMapper attrValueMapper;//属性值
    @Autowired
    private SkuStockMapper skuStockMapper;//sku库存 Mapper
    @Override
    @Transactional
    public boolean save(Product product) {
        //1.保存商品相册及图片
        //先保存商品的图册
        Album album = new Album();
        album.setName(product.getName());//相册名称与商品名称一致
        album.setCoverPic(product.getPic());//相册封面和商品封面一致
        String[] albumPics = product.getAlbumPics().split(",");
        album.setPicCount(albumPics.length);
        albumMapper.insert(album);//保存商品图册
        //再保存商品图册中的图片
        for (String url : albumPics){
            AlbumPic albumPic = new AlbumPic(null,album.getId(),url);
            albumPicMapper.insert(albumPic);//保存图册中的图片
        }
        //2. 保存商品信息，数据库将生成的商品ID返回到实例中
        mapper.insert(product);
        //3. 保存商品的属性值
        for (ProductAttributeValue attrValue : product.getProductAttributeValueList()){
            attrValue.setProductId(product.getId());
            attrValueMapper.insert(attrValue);
        }
        //4. 保存sku库存
        for (SkuStock skuStock : product.getSkuStockList()){
            skuStock.setProductId(product.getId());
        }
        skuStockMapper.insertBatch(product.getSkuStockList());//批量保存多条库存记录
        return true;
    }

    @Override
    public Product getById(Serializable id) {
        Product product = super.getById(id);
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("product_id",id);//使用商品ID作为条件
        //查询商品的属性值列表
        product.setProductAttributeValueList(attrValueMapper.selectListByQuery(queryWrapper));
        queryWrapper.clear();
        queryWrapper.eq("product_id",id);
        //查询商品的sku库存列表
        product.setSkuStockList(skuStockMapper.selectListByQuery(queryWrapper));
        return product;
    }

    @Override
    public boolean updateById(Product product) {
        //1.保存商品相册及图片
        //先保存商品的图册
        Album album = new Album();
        album.setName(product.getName());//相册名称与商品名称一致
        album.setCoverPic(product.getPic());//相册封面和商品封面一致
        String[] albumPics = product.getAlbumPics().split(",");
        album.setPicCount(albumPics.length);
        albumMapper.insert(album);//保存商品图册
        //再保存商品图册中的图片
        for (String url : albumPics){
            AlbumPic albumPic = new AlbumPic(null,album.getId(),url);
            albumPicMapper.insert(albumPic);//保存图册中的图片
        }
        //2. 保存商品信息，数据库将生成的商品ID返回到实例中
        mapper.update(product);
        //3. 保存商品的属性值
        //先把当前商品关联是数据给清空
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("product_id",product.getId());
        attrValueMapper.deleteByQuery(queryWrapper);
        for (ProductAttributeValue attrValue : product.getProductAttributeValueList()){
            attrValue.setProductId(product.getId());
            attrValueMapper.insert(attrValue);
        }
        queryWrapper.clear();
        queryWrapper.eq("product_id",product.getId());
        attrValueMapper.deleteByQuery(queryWrapper);
        //4. 保存sku库存
        for (SkuStock skuStock : product.getSkuStockList()){
            skuStock.setProductId(product.getId());
        }
        skuStockMapper.insertBatch(product.getSkuStockList());//批量保存多条库存记录
        return true;
    }

    @Override
    public boolean updateStock(Long id, Integer num) {
        // 利用   创建一个商品实例，并指定id
        Product product = UpdateEntity.of(Product.class,id);
        UpdateWrapper<Product> updateWrapper = UpdateWrapper.of(product);
        //方法2选1
        //updateWrapper.setRaw("stock",String.format("stock+%d",num));
        updateWrapper.set(PRODUCT.STOCK, PRODUCT.STOCK.add(num));
        return mapper.update(product)>0;
    }
}
