package com.dv16888.www.receiver;

import io.github.centrifugal.centrifuge.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Service
public class ChatMessageSocketFunction {




    @Autowired
    private Client client;
    public void chatmessagesocket(){
    	client.publish(null, null, null);



//        client.publish("chat:index", data.getBytes(), (err, res) -> {
//            if (err != null) {
//                System.out.println("error publish: " + err);
//                return;
//            }
//            System.out.println("successfully published");
//        });

    }
}
