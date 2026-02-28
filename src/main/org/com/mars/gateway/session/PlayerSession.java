package main.org.com.mars.gateway.session;

import io.netty.channel.Channel;

public class PlayerSession {

    private final Long playerId;
    private final Channel channel;
    private final long connectedAt;
    private volatile long lastPingTime;

    public PlayerSession(Long playerId, Channel channel) {
        this.playerId = playerId;
        this.channel = channel;
        this.connectedAt = System.currentTimeMillis();
        this.lastPingTime = connectedAt;
    }

    public Long getPlayerId() {
        return playerId;
    }

    public Channel getChannel() {
        return channel;
    }

    public long getConnectedAt() {
        return connectedAt;
    }

    public long getLastPingTime() {
        return lastPingTime;
    }

    public void updatePing() {
        this.lastPingTime = System.currentTimeMillis();
    }
}
