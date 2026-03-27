import cn.hutool.core.collection.CollUtil;
import com.mdxq.mall.product.ProductApp;
import com.mdxq.mall.product.entity.Brand;
import com.mdxq.mall.product.mapper.BrandMapper;
import com.mdxq.mall.product.mapper.ProductMapper;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@SpringBootTest(classes = ProductApp.class)
public class RedisTemplateDemo {
    @Autowired
    RedisTemplate redisTemplate;

    @Autowired
    BrandMapper brandMapper;
    //
    @Test
    public void t1(){
        Brand brand = brandMapper.selectOneById(3);
        ValueOperations<String,Brand> operations = redisTemplate.opsForValue();
        operations.set("brand:3",brand);
        //15分钟后过期
        redisTemplate.expire("brand:3",15, TimeUnit.MINUTES);
        log.info("操作成功！");
    }
    //查询上一步缓存的Redis中的华为品牌信息
    @Test
    public void t2(){
        //返回的
        ValueOperations<String,Brand> operations = redisTemplate.opsForValue();
        Brand brand = operations.get("brand:3");
        log.info("查询到品牌信息：{}",brand);
    }
    // 使用redisTemplate操作List数据类型
    @Test
    public void t3(){
        // 从数据库中查询全部的品牌列表，然后保存到Redis中
        List<Brand> brandList = brandMapper.selectAll();
        //返回一个可以操作 Redis的List类型数据
        ListOperations<String,Brand> listOperations = redisTemplate.opsForList();
        String key = "allBrandList";
        if (redisTemplate.hasKey(key)){
            redisTemplate.delete(key);//如果key已经存在，先删除
        }
        //将整个品牌列表全部push到Redis的列表里，返回push成功后列表的最终长度
        long llen = listOperations.rightPushAll(key,brandList);
        if (llen>0){
            log.info("品牌列表已缓存到Redis~");
        }
    }
    //
    @Test
    public void t4(){
        //先到缓存中查找数据，如果找到了直接输出，如果没找到去数据库里查到
        ListOperations<String,Brand> listOperations = redisTemplate.opsForList();
        List<Brand> brandList = null;
        String key = "allBrandList";
        if (redisTemplate.hasKey(key)){
            brandList = listOperations.range(key,0,-1);//从缓存中获取到结果
            log.info("从Redis缓存中查到品牌列表：");
        }else {
            brandList = brandMapper.selectAll();
            log.info("从MySQL中查到品牌列表并加入Redis缓存：");
            listOperations.rightPushAll(key,brandList);
        }
        if (CollUtil.isNotEmpty(brandList)){
            brandList.forEach(System.out::println);
        }
    }
    //操作Set
    @Test
    public void t5(){
        SetOperations<String,String> setOperations = redisTemplate.opsForSet();
        String k1 = "1",k2 = "2";
        setOperations.add(k1,"pg","jz","yl");
        setOperations.add(k2,"jz","xj","pt","hlg");
        //交集(inter)，并集(union)，差集(different)
        log.info("交集");
        setOperations.intersect(k1,k2).forEach(System.out::println);
        log.info("并集");
        setOperations.union(k1,k2).forEach(System.out::println);
        log.info("差集");
        setOperations.difference(k1,k2).forEach(System.out::println);
    }
    //ZSet
    @Test
    public void t6(){
        ZSetOperations<String, String> zSetOperations = redisTemplate.opsForZSet();
        String key = "sgjg_ZSet";
        zSetOperations.add(key,"pg",5.99);
        zSetOperations.add(key,"xj",4.99);
        zSetOperations.add(key,"pt",10.69);
        zSetOperations.add(key,"gj",3.99);
        zSetOperations.add(key,"99cm",15.99);
        zSetOperations.add(key,"yl",3.89);
        Set<String> members = zSetOperations.range(key,0,-1);
        Set<ZSetOperations.TypedTuple<String>> tupleSet = zSetOperations.rangeWithScores(key,0,-1);
        tupleSet.forEach(tuple ->{
            log.info("sg:{},jg:{}",tuple.getValue(),tuple.getScore());
        });
    }
    @Autowired
    private ProductMapper productMapper;
    //Hash
    @Test
    public void t7(){
        //如果想要保存一个对象的部分数据，或者保存跨多张表
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.select("id","name","product_sn","price","brand_name");
        queryWrapper.eq("id",38);
        //将部分数据存到HashMap对象中
        Map<String,Object> productInfo = productMapper.selectOneByQueryAs(queryWrapper, HashMap.class);
        BigDecimal priceDecimal = (BigDecimal) productInfo.get("price");
        productInfo.remove("price");
        productInfo.put("price",priceDecimal.floatValue());//保存之前修改float类型
        //三个泛型：Redis的key类型，Field,Value
        HashOperations<String,String,Object> hashOperations = redisTemplate.opsForHash();
        String key = "product:38";
        redisTemplate.delete(key);
        hashOperations.putAll(key,productInfo);
        log.info("操作成功，用Hash类型保存了部分数据到Redis~");
    }
    @Test
    public void t8(){
        HashOperations<String,String,Object> hashOperations = redisTemplate.opsForHash();
        String key = "product:38";
        float oldPrice = (float) hashOperations.get(key,"price");
        float newPrice = oldPrice + 100f;
        log.info("加价之前的价格:{}",hashOperations.get(key,"price"));
        hashOperations.put(key,"price",newPrice);
        //hashOperations.increment(key,"price",100f);
        log.info("加价之后的价格:{}",hashOperations.get(key,"price"));
        log.info("一共查询到{}个键值对!",hashOperations.size(key));
        Map<String,Object> productInfo = hashOperations.entries(key);
        productInfo.forEach((k,v) ->{
            log.info("Filed:{},Value:{}",k,v);
        });

    }
}
