package com.mdxq.mall.controller;

import com.mdxq.mall.config.RabbitConfig;
import com.mdxq.mall.config.RabbitConfig2;
import com.mdxq.mall.entity.Person;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.RecoveryCallback;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/rabbit")
@Slf4j
public class RabbitController {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostMapping("updateBalance")
    public String updateBalance(@RequestBody Person person){
        rabbitTemplate.convertAndSend(RabbitConfig2.EXCHANGE_NAME,"person.balance",person);
        return "Success~";
    }
    @PostMapping("sendMessage1")
    public String t1(@RequestParam String message){
        // 1.可以是队列也可以是路由键
        rabbitTemplate.send("normal_queue",new Message(message.getBytes(StandardCharsets.UTF_8)));
        //rabbitTemplate.send("user.info",new Message(message.getBytes(StandardCharsets.UTF_8)));
        return "Success~";
    }

    @PostMapping("sendMessage2")
    public String t2(@RequestParam String message){
        rabbitTemplate.send(RabbitConfig.EXCHANGE_NAME,"user.info",new Message(message.getBytes(StandardCharsets.UTF_8)));

        return "Success~";
    }
    @PostMapping("sendMessage3")
    public String t3(@RequestBody Person person){
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME,"user.info",person);
        return "Success~";
    }
    //
    @PostMapping("sendMessage4")
    public String t4(@RequestParam String message){
        //rabbitTemplate.handleConfirm();
        rabbitTemplate.setConfirmCallback(new RabbitTemplate.ConfirmCallback() {
            //1.消息唯一标识 2.消息是否成功投递到MQ 3.如果未保存，保存失败原因
            @Override
            public void confirm(CorrelationData correlationData, boolean ack, String cause) {
                //ack如果为true则什么不做，反之则重传本消息
                if (!ack){
                    rabbitTemplate.send(RabbitConfig.EXCHANGE_NAME,"user.info",
                            new Message(message.getBytes(StandardCharsets.UTF_8)),correlationData );
                }
            }
        });
        rabbitTemplate.send(RabbitConfig.EXCHANGE_NAME,"user.info",
                new Message(message.getBytes(StandardCharsets.UTF_8)),new CorrelationData("101") );
        return "Success~";

    }
    //回执模式 重新发消息
    @PostMapping("sendMessage5")
    public String t5(@RequestParam String message){
        rabbitTemplate.setMandatory(true);//强制性可靠性消息投递
        rabbitTemplate.setReturnCallback(new RabbitTemplate.ReturnCallback() {
            //如果消息从交换机投递到队列的过程中出现了故障，自动调用这个方法
            //1.正在发送的消息 2.状态码 3.状态文本 4.交换机的名称
            @Override
            public void returnedMessage(Message message, int replCode, String replyText, String exchange, String routingKey) {
                log.info("消息内容:{}",new String(message.getBody(),StandardCharsets.UTF_8));
                log.info("MQ返回的状态码:{}",replCode);
                log.info("MQ返回的状态文本:{}",replyText);
                log.info("交换机名称:{}",exchange);
                log.info("路由键:{}",routingKey);
                rabbitTemplate.send(exchange,routingKey,message);//重传消息

            }
        });
        rabbitTemplate.send(RabbitConfig.EXCHANGE_NAME,"user.info",new Message(message.getBytes(StandardCharsets.UTF_8)));
        return "Success~";
    }
}

