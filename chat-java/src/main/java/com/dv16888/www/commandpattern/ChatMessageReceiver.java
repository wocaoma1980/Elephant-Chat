package com.dv16888.www.commandpattern;

import com.dv16888.www.command.BackendSocketCommand;
import com.dv16888.www.command.ChatMessageCommand;
import com.dv16888.www.command.ChatMessageSocketCommand;
import com.dv16888.www.command.FrontendSocketCommand;
import com.dv16888.www.dto.ResponseDataDTO;
import com.dv16888.www.proto.ChatProto;
import com.dv16888.www.proto.ResponseDTOProto;
import com.dv16888.www.receiver.BackendSocketFunction;
import com.dv16888.www.receiver.ChatMessageFunction;
import com.dv16888.www.receiver.ChatMessageSocketFunction;
import com.dv16888.www.receiver.FrontendSocketFunction;
import com.dv16888.www.receiver.JoinFunction;
import com.dv16888.www.receiver.LeaveFunction;
import com.dv16888.www.util.ChangeUtil;
import com.google.gson.Gson;
import com.google.protobuf.InvalidProtocolBufferException;
import io.github.centrifugal.centrifuge.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.stereotype.Component;

import java.util.Base64;

import static java.nio.charset.StandardCharsets.UTF_8;

@Component
@Data

public class ChatMessageReceiver {


    @Autowired
    private Client client;
    @Autowired
    private ChatMessageFunction chatFunction;
    @Autowired
    private LeaveFunction leaveFunction;

    @Autowired
    private JoinFunction joinFunction;

    @Autowired
    private Invoker i;

//    @Autowired
//    private BackendSocketFunction backendSocketFunction;
//    
//    @Autowired
//    private FrontendSocketFunction frontendSocketFunction;
    
    @Autowired
    private ChangeUtil changeUtil;
    
    @Value("${servertwo.setchange.url}")
    public String api;
    
    private final DefaultListableBeanFactory beanFactory;

    static Logger logger = LogManager.getLogger(ChatMessageReceiver.class);
                                                                         
    public void doCommand(String tag2, MessageExt messageExt) throws InvalidProtocolBufferException {
//    	if(!changeUtil.checkserver1()) {
//    		changeUtil.callApiForChange(api);
//    	}
//    	changeUtil.callApiForChange(api);
        String messagejson = new String(messageExt.getBody(), UTF_8);

//       if(tag2.equals(MessageTag.chatmessageapi)) {
//           ResponseDTOProto.ResponseDataDTOProto dtoData = ResponseDTOProto.ResponseDataDTOProto.parseFrom(messageExt.getBody());
//           ChatProto.ChatDTOProto chat = ChatProto.ChatDTOProto.parseFrom(dtoData.getData());
//           //logger.info(chat.getReceive());
//           logger.info(chat.getReceive());
//
//
//           chatFunction.setSm(chat);
//           Command command =  new ChatMessageCommand(chatFunction);
//
//           i.invokerCommand(command);
//       }

       if(tag2.equals(MessageTag.backendsocketapi)) {
//           ResponseDataDTO data = new Gson().fromJson(messagejson, ResponseDataDTO.class);
    	   ResponseDTOProto.ResponseDataDTOProto dtoData = ResponseDTOProto.ResponseDataDTOProto.parseFrom(messageExt.getBody());
    	   BackendSocketFunction backendSocketFunction = (BackendSocketFunction) beanFactory.getBean("backendSocketFunction");
//           byte[] decodejsonobj = Base64.getDecoder().decode(dtoData.getData());
           backendSocketFunction.setData(dtoData.getData().toByteArray());
           backendSocketFunction.setTouid(dtoData.getMessage());
           backendSocketFunction.setUid(dtoData.getSolution());
//           String rjson = new String(decodejsonobj, UTF_8);
           Command command =  new BackendSocketCommand(backendSocketFunction);

           i.invokerCommand(command);
       }
       else if(tag2.equals(MessageTag.frontendsocketapi)) {
//         ResponseDataDTO data = new Gson().fromJson(messagejson, ResponseDataDTO.class);
  	   ResponseDTOProto.ResponseDataDTOProto dtoData = ResponseDTOProto.ResponseDataDTOProto.parseFrom(messageExt.getBody());
  	     FrontendSocketFunction frontendSocketFunction = (FrontendSocketFunction) beanFactory.getBean("frontendSocketFunction");
//         byte[] decodejsonobj = Base64.getDecoder().decode(dtoData.getData());
         frontendSocketFunction.setData(dtoData.getData().toByteArray());
         frontendSocketFunction.setCustomernameid(dtoData.getSolution());
         frontendSocketFunction.setFrontendid(dtoData.getMessage());
        
//         String rjson = new String(decodejsonobj, UTF_8);
         Command command =  new FrontendSocketCommand(frontendSocketFunction);
         
         i.invokerCommand(command);
     }

    }
    }

