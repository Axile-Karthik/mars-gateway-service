package main.org.com.mars.gateway.handler;

import io.netty.channel.*;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

public class ExceptionHandler extends ChannelDuplexHandler {

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

        System.err.println("[Gateway][ERROR] Channel: "
                + ctx.channel().id() + " Error: " + cause.getMessage());

        ctx.close();
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

        try {
            super.channelRead(ctx, msg);
        } catch (Exception e) {

            System.err.println("[Gateway][ERROR] Bad Frame / Decode Error");

            ctx.channel().writeAndFlush(
                    new TextWebSocketFrame("{\"type\":\"ERROR\",\"msg\":\"Bad request\"}")
            );

        }
    }
}
