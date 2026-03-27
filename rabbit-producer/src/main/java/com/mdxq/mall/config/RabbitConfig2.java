package com.mdxq.mall.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig2 {
    public static final String EXCHANGE_NAME = "upbm_exchange";//声信交换机
    public static final String QUEUE_NAME = "upbm_queue";//声信队列

    @Bean("normalQueue1")
    public Queue queue(){
        return QueueBuilder
                .durable(QUEUE_NAME)
                .expires(1000*60*60*24) //该队列如果连续24小时未被使用（存或取消息），将会被删除
                .ttl(60*1000)//设置10秒内未被处理的消息加入死信队列
                .build();
    }
    @Bean("normalExchange1")
    public Exchange exchange(){
        //创建一个位能够持久化消息的类想为主题交换机
        return ExchangeBuilder.topicExchange(EXCHANGE_NAME).durable(true).build();
    }
    @Bean("binding1")
    public Binding binding(@Qualifier("normalExchange1") Exchange exchange,@Qualifier("normalQueue1") Queue queue){
        //将队列绑定到主题交换机上，同时指定路由键为"*.info"
        return BindingBuilder.bind(queue).to(exchange).with("person.*").noargs();
    }
}
