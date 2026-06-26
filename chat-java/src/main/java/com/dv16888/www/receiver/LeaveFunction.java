package com.dv16888.www.receiver;

import com.dv16888.www.dto.LeaveDTO;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Session;
import com.dv16888.www.repository.SessionRepository;
import com.dv16888.www.service.QueueService;
import com.dv16888.www.service.SocketService;

import io.github.centrifugal.centrifuge.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Service(value = "leaveFunction")
@Scope("prototype")
public class LeaveFunction {

    static Logger logger = LogManager.getLogger(LeaveFunction.class);

    private LeaveDTO dt;
    
    @Autowired
	private Client client;

    @Autowired
    private QueueService queueService;
    
    @Autowired
    private SocketService socketService;
    
    @Autowired
    private SessionRepository sessionRepository;
    
    
    public void leave(){
        String customerid = dt.getCustomerid();


//        System.out.println("Customer Id Inactive Function "+ customerid);
        byte b = 1;
        Queue queue = queueService.findFirstByCustomerid(customerid);
        if(queue != null){
            // Update to queue table
        	
//            queue.setActive(b);
        	queue.setCustomerdisconnect(1);
            queueService.update(queue);
            
            // Reduce from Backend list
//            queueService.reduceQueueListFromAllCs(customerid, "");
        }
        Session session = sessionRepository.findFirstByChannelId(customerid).orElse(new Session());
        
        Client client = socketService.getSocketClient(session.getCustomerid());
        if(client != null) client.disconnect();
        


    }
}
