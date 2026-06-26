package com.dv16888.www.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.stereotype.Service;

import com.dv16888.www.receiver.JoinFunction;

import io.github.centrifugal.centrifuge.Client;
import lombok.Data;

@Data
@Service
@Scope("prototype")
public class SocketService {
	static Logger logger = LogManager.getLogger(SocketService.class);
	private final DefaultListableBeanFactory beanFactory;
	public String createConnection(String jointconnection) {
//		jointconnection = jointconnection.replace("-", "_");
//		logger.info("connection " + jointconnection);
////		 GenericApplicationContext context = new GenericApplicationContext();
////		------------------------------------------------------------------
//		 Client client = (Client) beanFactory.getBean("socketclient");
//		 beanFactory.registerSingleton(jointconnection, client);
////		 -----------------------------------------------------------------
////		 client.connect();
		 return jointconnection;
		 
	}
	public Client getSocketClient(String jointconnection) {
		jointconnection = jointconnection.replace("-", "_");
		logger.info(jointconnection);
		try {
			return (Client) beanFactory.getBean(jointconnection);
//			return null;
		}catch(Exception e) {
			return null;
		}
		
	}
}
