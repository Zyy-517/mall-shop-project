import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;
import redis.clients.jedis.Tuple;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
public class JedisDemo {
    static Jedis jedis;
    @BeforeAll
    public static void init(){
        jedis = new Jedis("192.168.202.77",6379);
    }
    @Test
    void t0(){
        String ret = jedis.ping("Hello redis!");
        log.info("Redis返回数据 {}",ret);
    }

    //使用String类型
    @Test
    void t1()throws Exception{
        jedis.set("info","祝亚冬会");
        jedis.append("info","圆满成功");
        jedis.expire("info",3);
        TimeUnit.SECONDS.sleep(5);
        String info = jedis.get("info");
        log.info("获取到Redis缓存数据：{}",info);
    }

    //使用List类型
    @Test
    void t2()throws Exception{
        jedis.del("fruitList");
        jedis.rpush("fruitList","苹果","柿子","橘子","香蕉","橘子");
        jedis.rpush("fruitList","葡萄","晴王");
        long n = jedis.lrem("fruitList",2,"柿子");
        List<String> fruitList = jedis.lrange("fruitList",0,-1);
        System.out.println(fruitList);
        log.info("fruitList中元素的个数:{}",jedis.llen("fruitList"));
    }

    //Set
    @Test
    void t3()throws Exception{
        jedis.del("citySet");
        jedis.sadd("citySet","哈尔滨","北京","大连","云南","西双版纳","哈尔滨","布达拉宫");
        log.info("集合citySet中的成员个数:{}",jedis.scard("citySet"));
        Set<String> members = jedis.smembers("citySet");
        members.forEach(System.out::println);
        //判断集合中是否崔仔某个成员
        boolean exists = jedis.sismember("citySet","伦敦");
        log.info("集合citySet当中{}伦敦",exists ? "有":"没有");
    }
    //使用ZSet 类型
    @Test
    void t4()throws Exception{
        jedis.zadd("movieZSet",9.5,"1");
        jedis.zadd("movieZSet",8.5,"2");
        jedis.zadd("movieZSet",8.0,"3");
        jedis.zadd("movieZSet",1.0,"4");
        jedis.zadd("movieZSet",5.0,"5");
        jedis.zadd("movieZSet",3.0,"6");
        //Set<String> movies = jedis.zrange("movieZSet",0,-1);//返回ZSet中全部成员，按照score由低到高
        Set<String> movies = jedis.zrevrange("movieZSet",0,-1);//返回ZSet中全部成员，按照score由高到低
        movies.forEach(System.out::println);
        //Tuple元组，包含两个信息（Element和score）
        Set<Tuple> tupleSet = jedis.zrevrangeWithScores("movieZSet",0,-1);
        tupleSet.forEach(tuple -> {
            log.info("电影：{}，评分：{}",tuple.getElement(),tuple.getScore());
        });
    }
    //Hash
    @Test
    void t5() throws Exception{
        jedis.hset("student1","name","neza");
        jedis.hset("student1","teacher","太乙真人");
        jedis.hset("student1","weapon","枪");
        jedis.hset("student1","home","陈塘关");
        String val = jedis.hget("student1","name");
        log.info(val);
        jedis.hgetAll("student1").forEach((k,v)->{
            log.info("Filed:{},Value:{}",k,v);
        });
    }
    //
    @Test
    void t6() throws  Exception{
        jedis.subscribe(new JedisPubSub() {
            @Override
            public void onMessage(String channel, String message) {
                log.info("接收到了：{}批到发布的消息,内容如下：{}",channel, message);
            }
        },"Traffic","Sport","Music");
        log.info("当前线程进入睡眠状态，等待消息到来~");
        TimeUnit.MINUTES.sleep(2);
    }

    @Test
    void t7(){
        jedis.publish("Sport","中国赢了");
        jedis.publish("Music","again");
    }
}
