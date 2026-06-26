package com.dv16888.www.commandpattern;

import java.util.Base64;

import com.dv16888.www.command.LeaveCommand;
import com.dv16888.www.dto.LeaveDTO;
import com.dv16888.www.proto.ChatProto;
import com.dv16888.www.receiver.LeaveFunction;
import com.google.protobuf.InvalidProtocolBufferException;

import lombok.Data;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.stereotype.Component;

import com.dv16888.www.command.ChatMessageCommand;
import com.dv16888.www.command.JoinCommand;
import com.dv16888.www.dto.JoinDTO;
import com.dv16888.www.dto.ResponseDataDTO;
import com.dv16888.www.receiver.BackendSocketFunction;
import com.dv16888.www.receiver.ChatMessageFunction;
import com.dv16888.www.receiver.JoinFunction;
import com.google.gson.Gson;

import static com.dv16888.www.proto.ResponseDTOProto.*;
import static java.nio.charset.StandardCharsets.UTF_8;


@Component
@Data
public class Receiver {
	
	private final DefaultListableBeanFactory beanFactory;
	
	
	@Autowired
	private Invoker i;
	static Logger logger = LogManager.getLogger(Receiver.class);
	public void doCommand(String tag, MessageExt messageExt) throws InvalidProtocolBufferException {
		
		    
			String messagejson = new String(messageExt.getBody(), UTF_8);


			if(tag.equals(MessageTag.chatmessageapi)) {
				ResponseDataDTOProto dtoData = ResponseDataDTOProto.parseFrom(messageExt.getBody());
				ChatProto.ChatDTOProto chat = ChatProto.ChatDTOProto.parseFrom(dtoData.getData());
				//logger.info(chat.getReceive());
				logger.info(chat.getReceive());
//				byte[] decodedjsonobj = Base64.getDecoder().decode(data.getData());
//				String rjson = new String(decodedjsonobj, UTF_8);
//
				//ChatDTO dto = new Gson().fromJson(rjson, ChatDTO.class);
				ChatMessageFunction chatFunction = (ChatMessageFunction) beanFactory.getBean("chatFunction");
				String traceId = messageExt.getUserProperty("traceId");
				if (traceId == null || traceId.isEmpty()) {
					traceId = messageExt.getMsgId();
				}
				chatFunction.setTraceId(traceId);
				chatFunction.setSm(chat);
				Command command =  new ChatMessageCommand(chatFunction);
				
				i.invokerCommand(command);
			}

			else if(tag.equals(MessageTag.joinapi)) {
				ResponseDataDTO data = new Gson().fromJson(messagejson, ResponseDataDTO.class);
				byte[] decodedjsonobj = Base64.getDecoder().decode(data.getData());
				String rjson = new String(decodedjsonobj, UTF_8);
				JoinDTO dto = new Gson().fromJson(rjson, JoinDTO.class);
				JoinFunction joinFunction = (JoinFunction) beanFactory.getBean("joinFunction");
				joinFunction.setDto(dto);
				Command command =  new JoinCommand(joinFunction);

				i.invokerCommand(command);

			}
//			else if (tag.equals(MessageTag.leaveapi)){
//				ResponseDataDTO data = new Gson().fromJson(messagejson, ResponseDataDTO.class);
//				byte[] decodedjsonobj = Base64.getDecoder().decode(data.getData());
//				String rjson = new String(decodedjsonobj , UTF_8 );
//				LeaveDTO dto = new Gson().fromJson(rjson, LeaveDTO.class);
//				LeaveFunction leaveFunction = (LeaveFunction) beanFactory.getBean("leaveFunction");
//				leaveFunction.setDt(dto);
//				Command command = new LeaveCommand(leaveFunction);
//
//				i.invokerCommand(command);
//
//
//			}
	}
}
	
