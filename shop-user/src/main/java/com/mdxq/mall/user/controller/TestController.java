package com.mdxq.mall.user.controller;

import com.mdxq.mall.entity.Message;
import com.mdxq.mall.entity.Order;
import com.mdxq.mall.user.client.MessageService;
import com.mdxq.mall.user.client.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

//完成远程的服务调用测试 shop-product -> 消息服务（MessageController）
@RestController
@RequestMapping("/api/v1/test")
public class TestController {
    @Autowired// 自动装配一个 RestTemplate实例，用来进行远程的服务调用
    private RestTemplate restTemplate;
    @Qualifier("com.mdxq.mall.user.client.MessageService")
    @Autowired
    private MessageService messageService;
    @Autowired
    private OrderService orderService;
    @GetMapping("/t1")
    public Message getMessage1(Long id){
        //采用Feign的方式来调用远程的shop-product
        ResponseEntity<Message> responseEntity = messageService.getInfo(id);
        Message message = responseEntity.getBody();
        message.setInfo("来自Feign客户端："+message.getInfo());
        return message;
    }

    @GetMapping("/t0")
    public Message getMessage(Long id){
        String url ="http://shop-product/api/v1/message/getInfo/{id}";
        // 发送调用请求，将结果自动反序列化成一个 ResponseEntity 实例
        ResponseEntity<Message> responseEntity = restTemplate.getForEntity(url,Message.class,id);
        return responseEntity.getBody();
    }
//    @GetMapping("/t3")
//    public Order getOrder(Long id){
//        String url ="http://shop-product/api/v1/order/getInfo/{id}";
//        // 发送调用请求，将结果自动反序列化成一个 ResponseEntity 实例
//        ResponseEntity<Order> responseEntity = restTemplate.getForEntity(url, Order.class,id);
//        return responseEntity.getBody();
//    }
    @GetMapping("/t2")
    public Order getOrder(Long id){
        //采用Feign的方式来调用远程的shop-product
        ResponseEntity<Order> responseEntity = orderService.getInfo(id);
        Order order = responseEntity.getBody();
        return order;
    }
}
