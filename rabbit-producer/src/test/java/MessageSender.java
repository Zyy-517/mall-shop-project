import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// 负责生产各式各样的消息到 RabbitMQ
@Slf4j
public class MessageSender {
    static Connection conn;

    @BeforeAll
    public static void createConn() throws IOException, TimeoutException {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("192.168.202.77");
        factory.setPort(5672);
        factory.setUsername("rabbitmq");
        factory.setPassword("rabbitmq");
        factory.setVirtualHost("/mdmall");
        conn = factory.newConnection();
    }

    @Test
    public void t0() {
        log.info("建立rabbit连接:{}", conn);
    }

    @Test
    public void s1() throws IOException, TimeoutException {
        //建立一个信道
        Channel channel = conn.createChannel();
        String queueName = "simple_queue";//声明队列名称
        /**
         * 声明一个队列
         * 参数1：队列名称 2：是否持久化消息 3：是否独占当前连接 4：消费完毕后是否删除
         */
        channel.queueDeclare(queueName, true, false, true, null);
        String message = "你好，Rabbit!";
        channel.basicPublish("", queueName, null, message.getBytes(StandardCharsets.UTF_8));
        log.info("消息已经成功投递到Rabbit!内容:{}", message);
        channel.close();
        conn.close();
    }

    @Test
    public void s2() throws IOException, InterruptedException, TimeoutException {
        //建立一个信道
        Channel channel = conn.createChannel();
        String queueName = "work_queue";//声明队列名称
        channel.queueDeclare(queueName, true, false, true, null);
        //生成30条消息
        for (int i = 1; i <= 30; i++) {
            String message = "你好，zyy!" + i;
            channel.basicPublish("", queueName, null, message.getBytes(StandardCharsets.UTF_8));
            log.info("一成功发送第{}条消息到RabbitMQ!内容:{}", i, message);
            TimeUnit.MILLISECONDS.sleep(500);//半秒钟发一条
        }
        channel.close();
        conn.close();
    }

    @Test
    public void s3() throws IOException, InterruptedException, TimeoutException {
        //建立一个信道
        Channel channel = conn.createChannel();
        String exchange = "fanout_exchange";
        String queue1 = "fanout_queue1",queue2 = "fanout_queue2";
        /**
         * 声明交换机
         * 参数1：交换机名称2.交换机类型（扇形交换机）3.是否对消息进行持久化4.是否自动删除消息5.其他参数
         */
        channel.exchangeDeclare(exchange, BuiltinExchangeType.FANOUT,true,true,null);
        //声明俩个队列
        channel.queueDeclare(queue1,true,false,false,null);
        channel.queueDeclare(queue2,true,false,false,null);
        /**
         * 绑定交换机和队列
         * 参数1：队列 2.交换机 3.交换机和队列绑定的路由键（空白表示消息会同时发送给每一个绑定队列） 4.其他参数
         */
        channel.queueBind(queue1,exchange,"",null);
        channel.queueBind(queue2,exchange,"",null);
        String message = "-----------------------------------------";
        channel.basicPublish(exchange,"",null,message.getBytes(StandardCharsets.UTF_8));
        channel.close();
        conn.close();
    }
    //路由 模式
    @Test
    public void s4() throws IOException, InterruptedException, TimeoutException {
        //建立一个信道
        Channel channel = conn.createChannel();
        String  exchange = "direct_exchange";//直连交换机
        channel.exchangeDeclare(exchange,BuiltinExchangeType.DIRECT,true,false,null);
        String queue1 = "direct_queue1",queue2 = "direct_queue2";
        //声明俩个队列
        channel.queueDeclare(queue1,true,false,false,null);
        channel.queueDeclare(queue2,true,false,false,null);
        channel.queueBind(queue1,exchange,"sport",null);
        channel.queueBind(queue2,exchange,"traffic",null);
        channel.queueBind(queue2,exchange,"study",null);
        //设置消息的路由键
        channel.basicPublish(exchange,"sport",null,"111111111".getBytes(StandardCharsets.UTF_8));
        channel.basicPublish(exchange,"traffic",null,"222222222".getBytes(StandardCharsets.UTF_8));
        channel.basicPublish(exchange,"study",null,"333333333".getBytes(StandardCharsets.UTF_8));
        log.info("消息已投递到队列~");
        channel.close();
        conn.close();
    }
    @Test
    public void s5() throws IOException, InterruptedException, TimeoutException {
        //建立一个信道
        Channel channel = conn.createChannel();
        String exchange = "topic_exchange";//主题交换机
        channel.exchangeDeclare(exchange,BuiltinExchangeType.TOPIC,true,false,null);
        String queue1 = "topic_queue1",queue2 = "topic_queue2";
        //声明俩个队列
        channel.queueDeclare(queue1,true,false,false,null);
        channel.queueDeclare(queue2,true,false,false,null);
        channel.queueBind(queue1,exchange,"*.*.friend");
        channel.queueBind(queue1,exchange,"*.libai.*");
        channel.queueBind(queue2,exchange,"#.view");
        String m1 = "libai view",m2 = "libai friend";
        String m3 = "dufu view",m4 = "gaoshi friend";
        channel.basicPublish(exchange,"tang.libai.view",null,m1.getBytes(StandardCharsets.UTF_8));//q1 q2
        channel.basicPublish(exchange,"tang.libai.friend",null,m2.getBytes(StandardCharsets.UTF_8));//q1
        channel.basicPublish(exchange,"tang.dufu.view",null,m3.getBytes(StandardCharsets.UTF_8));//q2
        channel.basicPublish(exchange,"tang.goshi.friend",null,m4.getBytes(StandardCharsets.UTF_8));//q1
        log.info("消息已投递到队列~");
        channel.close();
        conn.close();
    }
    }

