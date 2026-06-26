package com.dv16888.www;

import com.dv16888.www.commandpattern.ChatMessageReceiver;
import com.dv16888.www.commandpattern.Receiver;
import com.dv16888.www.config.RocketConfig;
import com.google.protobuf.InvalidProtocolBufferException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.consumer.ConsumeFromWhere;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.dv16888.www.config.RocketConfig.TAGS2;
import static javassist.bytecode.SyntheticAttribute.tag;
import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ChatMessageSubscriber {
    static Logger logger = LogManager.getLogger(ChatMessageSubscriber.class);

    @Autowired
    private ChatMessageReceiver chatMessageReceiver;

    public void  SubscribeTopic(String consumerGroup, String nameServer, String tag2) throws MQClientException {
        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer(consumerGroup);
        consumer.setNamesrvAddr(nameServer);
        try{
            consumer.subscribe(RocketConfig.TOPIC2, tag2);
            consumer.setConsumeFromWhere(ConsumeFromWhere.CONSUME_FROM_LAST_OFFSET);
            consumer.registerMessageListener((MessageListenerConcurrently) (list, context) -> {
                try {
                    for (MessageExt messageExt : list) {
                        String tag = messageExt.getTags();
                        String id = messageExt.getMsgId();

                    logger.info("Tag " + tag + " " + "id: " + id);
                    chatMessageReceiver.doCommand(tag, messageExt);
                }
            } catch (Exception e) {
                    logger.error("consumeMessage Exception:" + e);
                }
                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS; // 消费成功
            });
            consumer.start();


        } catch (Exception e) {

            e.printStackTrace();
            logger.error("SubscribeTopics: Exception:" + e.fillInStackTrace());
        }
    }

}


