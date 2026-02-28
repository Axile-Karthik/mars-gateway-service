package main.org.com.mars.gateway.message;

import lombok.Getter;
import lombok.Setter;
import main.org.com.mars.gateway.enums.MessageType;

import java.util.Map;

@Getter
@Setter
public class ClientMessage {


    private MessageType type;
    private Long playerId;
    private Map<String, Object> payload;
}

