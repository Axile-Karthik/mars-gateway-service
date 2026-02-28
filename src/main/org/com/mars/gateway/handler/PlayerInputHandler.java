package main.org.com.mars.gateway.handler;


import com.org.mars.avro.PlayerMoveEvent;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import main.org.com.mars.gateway.kafka.GatewayKafkaProducer;
import main.org.com.mars.gateway.kafka.KafkaTopics;
import main.org.com.mars.gateway.message.ClientMessage;
import main.org.com.mars.gateway.session.PlayerSession;

import main.org.com.mars.gateway.session.SessionRegistry;
import tools.jackson.databind.ObjectMapper;

public class PlayerInputHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) {

        try {

            String json = msg.text();

            PlayerMoveEvent message = MAPPER.readValue(json, PlayerMoveEvent.class);

            if (message.getMessageType() == null) {
                log(ctx, "Message type missing");
                return;
            }

            switch (message.getMessageType()) {

                case REGISTER:
                    handleRegister(ctx, message);
                    break;

                case PLAYER_MOVE:
                    handlePlayerMove(ctx, message);
                    break;

                case PING:
                    handlePing(ctx);
                    break;

                default:
                    log(ctx, "Unknown message type");
            }

        } catch (Exception e) {
            log(ctx, "Invalid JSON message");
        }
    }

    // ⭐ REGISTER HANDLER
    private void handleRegister(ChannelHandlerContext ctx, ClientMessage message) {

        if (message.getPlayerId() == null) {
            log(ctx, "REGISTER missing playerId");
            return;
        }

        SessionRegistry.register(message.getPlayerId(), ctx.channel());

        log(ctx, "Player registered: " + message.getPlayerId());
    }

    private void handlePlayerMove(ChannelHandlerContext ctx, ClientMessage message) {

        PlayerSession session = SessionRegistry.getByChannel(ctx.channel());

        if (session == null) {
            log(ctx, "Session not registered. Rejecting move.");
            return;
        }

        if (!session.getPlayerId().equals(message.getPlayerId())) {
            log(ctx, "PlayerId mismatch. Possible spoof attempt.");
            return;
        }

        try {

            String json = MAPPER.writeValueAsString(message);

            GatewayKafkaProducer.send(
                    KafkaTopics.PLAYER_MOVE,
                    String.valueOf(message.getPlayerId()),
                    json
            );

        } catch (Exception e) {
            log(ctx, "Kafka publish failed");
        }
    }


    private void handlePing(ChannelHandlerContext ctx) {

        PlayerSession session = SessionRegistry.getByChannel(ctx.channel());

        if (session != null) {
            session.updatePing();
        }

        ctx.channel().writeAndFlush(
                new TextWebSocketFrame("{\"type\":\"PONG\"}")
        );
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {

        SessionRegistry.removeByChannel(ctx.channel());

        log(ctx, "Session removed for channel");
    }

    private void log(ChannelHandlerContext ctx, String msg) {
        System.out.println("[Gateway][" + ctx.channel().id() + "] " + msg);
    }
}
