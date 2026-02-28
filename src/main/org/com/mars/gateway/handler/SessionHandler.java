package main.org.com.mars.gateway.handler;

import io.netty.channel.*;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import main.org.com.mars.gateway.session.SessionRegistry;

public class SessionHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void channelActive(ChannelHandlerContext ctx) {

        System.out.println("[Gateway] New connection: " + ctx.channel().id());
        ctx.fireChannelActive();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {

        System.out.println("[Gateway] Connection closed: " + ctx.channel().id());

        SessionRegistry.removeByChannel(ctx.channel());

        ctx.fireChannelInactive();
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {

        if (evt instanceof IdleStateEvent idleEvent) {

            if (idleEvent.state() == IdleState.READER_IDLE) {

                System.out.println("[Gateway] Idle timeout disconnect: " + ctx.channel().id());

                SessionRegistry.removeByChannel(ctx.channel());
                ctx.close();
            }
        }

        super.userEventTriggered(ctx, evt);
    }
}
