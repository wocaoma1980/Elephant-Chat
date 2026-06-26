package com.dv16888.www.config;

import io.github.centrifugal.centrifuge.*;
import lombok.Data;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;



import static java.nio.charset.StandardCharsets.UTF_8;

import java.util.concurrent.atomic.AtomicBoolean;


@Configuration
@Data
public class CentrifugeConfig{

    @Value("${redis.host}")
    private String host;

    @Value("${redis.port}")
    private int port;

    @Value("${redis.password:}")
    private String password;

    @Value("${redis.database}")
    private int database;

    @Value("${redis.timeout}")
    private int timeout;

    @Value("${centrifuge.socket.url}")
    private String socketUrl;
    
    AtomicBoolean isReady = new AtomicBoolean(false);

    @Bean
    public EventListener listener() {
        return new EventListener() {


            public void onConnected(Client client, ConnectedEvent event) {
            	isReady.set(true);
//                System.out.printf("connected with client id %s%n", event.getClient());

            }

            public void onConnecting(Client client, ConnectingEvent event) {
//                System.out.printf("connecting: %s%n", event.getReason());
            }


            public void onDisconnected(Client client, DisconnectedEvent event) {
            	isReady.set(false);
//                System.out.printf("disconnected %d %s%n", event.getCode(), event.getReason());
            }


            public void onError(Client client, ErrorEvent event) {
//                System.out.printf("connection error: %s%n", event.getError().toString());
            }

            public void onMessage(Client client, MessageEvent event) {
                String data = new String(event.getData(), UTF_8);
//                System.out.println("message received: " + data);
            }


            public void onSubscribed(Client client, ServerSubscribedEvent event) {
//                System.out.println("server side subscribed: " + event.getChannel() + ", recovered " + event.getRecovered());
            }


            public void onSubscribing(Client client, ServerSubscribingEvent event) {
//                System.out.println("server side subscribing: " + event.getChannel());
            }


            public void onUnsubscribed(Client client, ServerUnsubscribedEvent event) {
//                System.out.println("server side unsubscribed: " + event.getChannel());
            }


            public void onPublication(Client client, ServerPublicationEvent event) {
                String data = new String(event.getData(), UTF_8);
//                System.out.println("server side publication: " + event.getChannel() + ": " + data);
            }


            public void onJoin(Client client, ServerJoinEvent event) {
//                System.out.println("server side join: " + event.getChannel() + " from client " + event.getInfo().getClient());
            }


            public void onLeave(Client client, ServerLeaveEvent event) {
//                System.out.println("server side leave: " + event.getChannel() + " from client " + event.getInfo().getClient());
            }
        };
    }

    @Bean
    public Options opts() {
        return new Options();


    }
    @Bean(name = "socketclient")
//    @Scope("prototype")
    public Client client(EventListener listener) {
//        return new Client(socketUrl, opts(), listener);
    	Client client = new Client(socketUrl, opts(), listener);
        client.connect(); // async connect at startup
        return client;
    }
    
    @Bean
    @Scope("prototype")
    public Jedis getJedis() {
        JedisPool pool = new JedisPool(
            new GenericObjectPoolConfig(),
            host,
            port,
            timeout,
            password.isEmpty() ? null : password,
            database
        );
        return pool.getResource();
    }
    
}



