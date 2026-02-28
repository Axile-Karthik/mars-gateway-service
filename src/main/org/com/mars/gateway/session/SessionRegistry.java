package main.org.com.mars.gateway.session;

import io.netty.channel.Channel;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class SessionRegistry {

    private static final ConcurrentMap<Long, PlayerSession> playerSessions =
            new ConcurrentHashMap<>();

    private static final ConcurrentMap<String, PlayerSession> channelSessions =
            new ConcurrentHashMap<>();


    public static void register(Long playerId, Channel channel) {

        PlayerSession session = new PlayerSession(playerId, channel);

        playerSessions.put(playerId, session);
        channelSessions.put(channel.id().asLongText(), session);

        channel.attr(SessionConstants.SESSION).set(session);
    }


    public static void removeByPlayer(Long playerId) {

        PlayerSession session = playerSessions.remove(playerId);

        if (session != null) {
            channelSessions.remove(session.getChannel().id().asLongText());
        }
    }


    public static void removeByChannel(Channel channel) {

        PlayerSession session =
                channelSessions.remove(channel.id().asLongText());

        if (session != null) {
            playerSessions.remove(session.getPlayerId());
        }
    }


    // ⭐ GET BY PLAYER
    public static PlayerSession getByPlayer(Long playerId) {
        return playerSessions.get(playerId);
    }


    // ⭐ GET BY CHANNEL
    public static PlayerSession getByChannel(Channel channel) {
        return channelSessions.get(channel.id().asLongText());
    }


    // ⭐ BROADCAST SUPPORT
    public static Collection<PlayerSession> allSessions() {
        return playerSessions.values();
    }
}
