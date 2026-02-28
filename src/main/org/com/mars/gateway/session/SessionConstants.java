package main.org.com.mars.gateway.session;

import io.netty.util.AttributeKey;

public class SessionConstants {

    public static final AttributeKey<PlayerSession> SESSION =
            AttributeKey.valueOf("PLAYER_SESSION");

}
