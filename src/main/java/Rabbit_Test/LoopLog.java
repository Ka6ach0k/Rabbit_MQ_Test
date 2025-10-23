package Rabbit_Test;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class LoopLog implements ApplicationRunner {

    private RabbitTemplate rabbitTemplate;
    private String routingKey;
    private String exchangeName;


    public LoopLog(RabbitTemplate rabbitTemplate,
                   @Value("${spring.rabbitmq.exchange-name}") String exchangeName,
                   @Value("${spring.rabbitmq.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.routingKey = routingKey;
        this.exchangeName = exchangeName;
    }

    @SneakyThrows
    @Override
    public void run(ApplicationArguments args){
        Thread.sleep(1000);

        String str = "message 0";
        Message message = new Message(str.getBytes());
        log.info("Send: {}", str);

        rabbitTemplate.send(exchangeName, routingKey, message, null);
    }

    @RabbitListener(queues = "${spring.rabbitmq.queue-name}")
    public void messageHandler(Message recvMessage) {
        String messageText = new String(recvMessage.getBody(), StandardCharsets.UTF_8);

        log.info("Recv: {}", messageText);

        String[] parts = messageText.split(" ");
        int number = Integer.parseInt(parts[1]);

        if (number == 100_000)
            return;

        number++;
        messageText = String.join(" ", parts[0], String.valueOf(number));

        log.info("Send: {}", messageText);

        Message sendMessage = new Message(messageText.getBytes());

        rabbitTemplate.send(exchangeName, routingKey, sendMessage, null);
    }
}
