package com.dv16888.www.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.github.centrifugal.centrifuge.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Component
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SocketUtil {
	static Logger logger = LogManager.getLogger(SocketUtil.class);
	@Autowired
	private Client client;
	public void kickToHomePage() {
		
		
		
		
	}
	private void sendtosocket(Client client, String channel, byte[]data) {
		logger.info("publishing channel " + channel);
		client.publish(channel, data, (err, res) -> {
    		logger.info("just after publish");
          if (err != null) {
          logger.info("error publish: " + err);
          return;
      };
      logger.info("successfully published");
    });
	}

}
