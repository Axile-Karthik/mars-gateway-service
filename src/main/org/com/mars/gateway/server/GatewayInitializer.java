package main.org.com.mars.gateway.server;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;

import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;

import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;

import io.netty.handler.timeout.IdleStateHandler;

import main.org.com.mars.gateway.handler.ExceptionHandler;
import main.org.com.mars.gateway.handler.PlayerInputHandler;
import main.org.com.mars.gateway.handler.SessionHandler;

import java.util.concurrent.TimeUnit;

public class GatewayInitializer extends ChannelInitializer<SocketChannel> {

    @Override
    protected void initChannel(SocketChannel ch) {

        ChannelPipeline pipeline = ch.pipeline();

        pipeline.addLast(new HttpServerCodec());

        pipeline.addLast(new HttpObjectAggregator(65536));

        pipeline.addLast(new WebSocketServerProtocolHandler("/ws", null, true));

        pipeline.addLast(new IdleStateHandler(
                60,
                0,
                0,
                TimeUnit.SECONDS
        ));

        pipeline.addLast(new SessionHandler());

        pipeline.addLast(new PlayerInputHandler());

        pipeline.addLast(new ExceptionHandler());
    }
}
