package com.dv16888.www;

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

import com.dv16888.www.commandpattern.Receiver;
import com.dv16888.www.config.RocketConfig;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Component
@NoArgsConstructor
@AllArgsConstructor
@Data
public class RocketMQSubscriber {
	static Logger logger = LogManager.getLogger(RocketMQSubscriber.class);
	@Autowired
	private Receiver receiver;

	
//
//	private final ValidateReceiver receiver = new ValidateReceiver();
//
//	public RocketMQSubscriber(RedisConfig config, ServiceByUser servicebyUser, ServiceByFriend servicebyFriend,
//			ChatServiceByUser chatServiceByUser, ServiceByGroup serviceByGroup, ServiceByNotification serviceByNoti) {
//		super();
//		this.receiver.redisConnection = config.getRedisConnection();
//		this.receiver.servicebyUser = servicebyUser;
//		this.receiver.servicebyFriend = servicebyFriend;
//		this.receiver.chatServicebyUser = chatServiceByUser;
//		this.receiver.serviceByGroup = serviceByGroup;
//		this.receiver.serviceByNotification = serviceByNoti;
//	}
//
//	public void testService(String service) throws InvalidKeyException, NoSuchAlgorithmException, IllegalArgumentException, IOException {
//		receiver.testService(service);
//	}
//
	public void SubscribeTopics(String consumerGroup, String nameServer, String tags) throws MQClientException {
		
		DefaultMQPushConsumer consumer = new DefaultMQPushConsumer(consumerGroup);
		consumer.setNamesrvAddr(nameServer);
		try {
			consumer.subscribe(RocketConfig.TOPIC, tags);
			consumer.setConsumeFromWhere(ConsumeFromWhere.CONSUME_FROM_LAST_OFFSET);
			consumer.registerMessageListener((MessageListenerConcurrently) (list, context) -> {
                try {
					for (MessageExt messageExt : list) {
						String tag = messageExt.getTags();
						String id = messageExt.getMsgId();
//						byte[] AlreadyKey = redisConnection.hGet(RedisConfig.redisKey.getBytes(), id.getBytes());
//						if(AlreadyKey == null) {
//							redisConnection.hSet(RedisConfig.redisKey.getBytes(), id.getBytes(), id.getBytes());
//							
//						}
						logger.info("Tag " + tag + " " + "id: " + id);
						receiver.doCommand(tag, messageExt);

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
