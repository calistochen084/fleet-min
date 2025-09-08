package demo.ws;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WsHandler extends TextWebSocketHandler {
  private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
  @Override public void afterConnectionEstablished(WebSocketSession s){ sessions.add(s); }
  @Override public void afterConnectionClosed(WebSocketSession s, CloseStatus st){ sessions.remove(s); }
  public void broadcast(String json){
    sessions.forEach(s -> {
      try{ if (s.isOpen()) s.sendMessage(new TextMessage(json)); }catch(Exception ignored){}
    });
  }
}
