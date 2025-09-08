package demo.ws;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WsConfig implements WebSocketConfigurer {
  private final WsHandler handler;
  public WsConfig(WsHandler h){ this.handler = h; }
  @Override public void registerWebSocketHandlers(WebSocketHandlerRegistry r){
    r.addHandler(handler, "/ws/positions").setAllowedOrigins("*");
  }
}
