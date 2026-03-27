package com.mdxq.mall.product.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.mdxq.mall.entity.Message;
import com.mdxq.mall.product.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/message")
@Slf4j
public class MessageController {
    //注入当前服务所在端口号
    @Value("${server.port}")
    private Integer serverPort;

    @Autowired
    private MessageService messageService;

    @SentinelResource("R2")
    @GetMapping("getInfo3")
    public String getInfo(String name,int year){
        return "Product:"+name+","+year;
    }

    @GetMapping("getInfo4")
    public String getInfo4(String ip){
        return "尊贵的vip，你好";
    }
    @GetMapping("getInfo/{id}")
    public ResponseEntity<Message> getInfo(@PathVariable long id){
        log.info("有请求打进来了~");
        String info = messageService.getInfo();
        return ResponseEntity.ok(new Message(id,"商务服务",info,serverPort));
    }
    // 丁天宇
    @GetMapping("dty")
    public ResponseEntity<Message> resDty() throws InterruptedException {
        log.info("警告：有请求打进来了~");
        Random random = new Random();
        if (random.nextBoolean()){// 每两次就有1次被睡眠，达到满调用的条件
            //TimeUnit.SECONDS.sleep(1);
            throw new RuntimeException("模拟程序出错...");
        }
        return ResponseEntity.ok(new Message(1l, "商品服务", "你好, 我是丁天宇!", serverPort));
    }

    // 李海洋
    @GetMapping("lhy")
    public ResponseEntity<Message> resLhy() {
        log.info("警告：有请求打进来了~");
        return ResponseEntity.ok(new Message(1l, "商品服务", "你好, 我是李海洋!", serverPort));
    }
}
