package com.dv16888.www.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.util.ChatLogContent;
import com.dv16888.www.config.NettyConfig;
import com.dv16888.www.repository.PushService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.AttributeKey;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * TextWebSocketFrame Type, representing a text frame
 * @author sixiaojie
 * @date 2020-03-28-13:47
 */
@Component
@ChannelHandler.Sharable
public class WebSocketHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    @Autowired
    private PushService pushService;

    private static final Logger log = LogManager.getLogger(NettyServer.class);
    // Dedicated logger name used by log4j2.xml to write user chat payloads
    private static final Logger chatLogger = LogManager.getLogger("chat.user_message");

    /**
     * Once connected, the first is executed
     * @param ctx
     * @throws Exception
     */
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        log.info("handlerAdded Be called"+ctx.channel().id().asLongText());
        // Add to channelGroup channel group
        NettyConfig.getChannelGroup().add(ctx.channel());
    }

    /**
     * Read data
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        String text = msg.text();
        try {
            JSONObject o = JSON.parseObject(text);
            if (o != null) {
                String typ = o.getString("type");
                if (o.containsKey("content") && !"image".equals(typ)) {
                    String c = o.getString("content");
                    if (c != null) {
                        o.put("content", ChatLogContent.toReadableForLog(typ, c));
                    }
                }
                chatLogger.info(o.toJSONString());
            } else {
                chatLogger.info(text);
            }
        } catch (Exception e) {
            chatLogger.info(text);
        }

        // Get user ID and associate with channel
        JSONObject jsonObject = JSON.parseObject(text);
        if(jsonObject.get("uid") != null){
            String uid = jsonObject.get("uid").toString();
            NettyConfig.getUserChannelMap().put(uid,ctx.channel());

            // The user ID is added to the channel as a custom attribute, which is convenient to obtain the user ID in the channel at any time
            AttributeKey<String> key = AttributeKey.valueOf("userId");
            ctx.channel().attr(key).setIfAbsent(uid);
        }else if(jsonObject.get("touid") != null){
            pushService.pushMsgToOne(jsonObject.get("touid").toString(), msg.text(), false);
        }

        // Reply message
//        ctx.channel().writeAndFlush(new TextWebSocketFrame("Server connection succeeded!"));
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        log.info("handlerRemoved Be called"+ctx.channel().id().asLongText());
        // Delete channel
        NettyConfig.getChannelGroup().remove(ctx.channel());
        removeUserId(ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.info("Exception:{}",cause.getMessage());
        // Delete channel
        NettyConfig.getChannelGroup().remove(ctx.channel());
        removeUserId(ctx);
        ctx.close();
    }

    /**
     * Delete the corresponding relationship between user and channel
     * @param ctx
     */
    private void removeUserId(ChannelHandlerContext ctx){
        AttributeKey<String> key = AttributeKey.valueOf("userId");
        String userId = ctx.channel().attr(key).get();
        if(userId != null)NettyConfig.getUserChannelMap().remove(userId);
    }
}
