import com.rabbitmq.client.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
public class MessageReceiver {
    static Connection conn;
    @BeforeAll
    public static void createConn()throws IOException, TimeoutException {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("192.168.202.77");
        factory.setPort(5672);
        factory.setUsername("rabbitmq");
        factory.setPassword("rabbitmq");
        factory.setVirtualHost("/mdmall");
        conn = factory.newConnection();
    }
    @Test
    public void r1() throws IOException, TimeoutException, InterruptedException {
        //建立一个信道
        Channel channel = conn.createChannel();
        String queueName = "simple_queue";//声明队列名称
        /**
         * 声明一个队列
         * 参数1：队列名称 2：是否持久化消息 3：是否独占当前连接 4：消费完毕后是否删除
         */
        channel.queueDeclare(queueName,true,false,true,null);
        Consumer consumer = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("1号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        /**
         * 设置消费者监听指定的队列
         * 1.队列名称 2.接收消息之后自动向消息队列回复一个ack确认通知 3.消费者实例
         */
        channel.basicConsume(queueName,true,consumer);
        TimeUnit.MINUTES.sleep(2);
        channel.close();
        conn.close();
    }

    @Test
    public void r2() throws IOException, InterruptedException, TimeoutException {
        //建立一个信道
        Channel channel = conn.createChannel();
        String queueName = "work_queue";//声明队列名称
        channel.queueDeclare(queueName, true, false, true, null);
        Consumer c1 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("2号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        log.info("2号消费者准备完毕！");
        channel.basicConsume(queueName,true,c1);
        Consumer c2 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("3号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        log.info("3号消费者准备完毕！");
        channel.basicConsume(queueName,true,c2);
        Consumer c3 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("4号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        log.info("4号消费者准备完毕！");
        channel.basicConsume(queueName,true,c3);
        TimeUnit.MINUTES.sleep(2);
        channel.close();
        conn.close();
    }
    //扇形交换机 发布/订阅模式下的消息消费
    @Test
    public void r3() throws IOException, InterruptedException, TimeoutException {
        Channel channel = conn.createChannel();
        String queue1 = "fanout_queue1",queue2 = "fanout_queue2";
        channel.queueDeclare(queue1, true, false, false, null);
        channel.queueDeclare(queue2, true, false, false, null);
        DefaultConsumer c5 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("5号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        channel.basicConsume(queue1,c5);
        DefaultConsumer c6 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("6号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        channel.basicConsume(queue2,c6);
        log.info("5号消费者准备完毕！他订阅了1号队列~");
        log.info("6号消费者准备完毕！他订阅了2号队列~");
        TimeUnit.MINUTES.sleep(2);
        channel.close();
        conn.close();
    }
    @Test
    public void r4() throws IOException, InterruptedException, TimeoutException {
        Channel channel = conn.createChannel();
        String queue1 = "direct_queue1",queue2 = "direct_queue2";
        channel.queueDeclare(queue1, true, false, false, null);
        channel.queueDeclare(queue2, true, false, false, null);
        DefaultConsumer c5 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("5号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        channel.basicConsume(queue1,c5);
        DefaultConsumer c6 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("6号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        channel.basicConsume(queue2,c6);
        log.info("5号消费者准备完毕！他订阅了1号队列~");
        log.info("6号消费者准备完毕！他订阅了2号队列~");
        TimeUnit.MINUTES.sleep(2);
        channel.close();
        conn.close();
    }
    @Test
    public void r5() throws IOException, InterruptedException, TimeoutException {
        Channel channel = conn.createChannel();
        String queue1 = "topic_queue1",queue2 = "topic_queue2";
        channel.queueDeclare(queue1, true, false, false, null);
        channel.queueDeclare(queue2, true, false, false, null);
        DefaultConsumer c5 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("5号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        channel.basicConsume(queue1,c5);
        DefaultConsumer c6 = new DefaultConsumer(channel){
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                log.info("6号消费者接收到新消息:{}",new String(body,StandardCharsets.UTF_8));
            }
        };
        channel.basicConsume(queue2,c6);
        log.info("5号消费者准备完毕！他订阅了1号队列~");
        log.info("6号消费者准备完毕！他订阅了2号队列~");
        TimeUnit.MINUTES.sleep(2);
        channel.close();
        conn.close();
    }
}
