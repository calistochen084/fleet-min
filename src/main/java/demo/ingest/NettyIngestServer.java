package demo.ingest;
import com.fasterxml.jackson.databind.ObjectMapper;
import demo.ws.WsHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct; import jakarta.annotation.PreDestroy;
import io.netty.bootstrap.ServerBootstrap; import io.netty.buffer.*; import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup; import io.netty.channel.socket.SocketChannel; import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder; import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.timeout.IdleStateHandler;
import java.nio.charset.StandardCharsets; import java.util.*; import java.util.concurrent.ConcurrentHashMap;

@Component
public class NettyIngestServer {
  private final int port; private final String token; private final int minIntervalMs;
  private final JdbcTemplate jdbc; private final WsHandler ws;
  private EventLoopGroup boss, worker; private final ObjectMapper M = new ObjectMapper();
  public NettyIngestServer(JdbcTemplate jdbc, WsHandler ws,
      @Value("${app.ingest.port}") int port,
      @Value("${app.ingest.token}") String token,
      @Value("${app.ingest.min-interval-ms}") int minIntervalMs) {
    this.jdbc = jdbc; this.ws = ws; this.port = port; this.token = token; this.minIntervalMs = minIntervalMs;
  }

  @PostConstruct public void start() throws Exception {
    boss = new NioEventLoopGroup(1); worker = new NioEventLoopGroup();
    new ServerBootstrap().group(boss, worker).channel(NioServerSocketChannel.class)
      .childHandler(new ChannelInitializer<SocketChannel>() {
        @Override protected void initChannel(SocketChannel ch){
          ch.pipeline()
            .addLast(new IdleStateHandler(30,0,0))
            .addLast(new LengthFieldBasedFrameDecoder(1024*1024,0,4,0,4))
            .addLast(new LengthFieldPrepender(4))
            .addLast(new SimpleChannelInboundHandler<ByteBuf>(){
              final Map<String,Long> lastTs = new ConcurrentHashMap<>();
              boolean authed=false;
              @Override protected void channelRead0(ChannelHandlerContext ctx, ByteBuf buf) throws Exception {
                String json = buf.toString(StandardCharsets.UTF_8);
                Map<String,Object> msg = M.readValue(json, Map.class);
                long seq = ((Number)msg.getOrDefault("seq",0)).longValue();
                String type = String.valueOf(msg.get("type"));
                String tk = String.valueOf(msg.getOrDefault("token",""));
                if (!authed){
                  if (!"AUTH".equals(type) || !token.equals(tk)){ write(ctx, nack(seq,401,"unauthorized")); ctx.close(); return; }
                  authed=true; write(ctx, ack(seq)); return;
                }
                if (!token.equals(tk)){ write(ctx, nack(seq,401,"bad token")); return; }
                if ("HEARTBEAT".equals(type)){ write(ctx, ack(seq)); return; }
                if ("LOCATION".equals(type)){
                  Map<String,Object> p = (Map<String,Object>) msg.get("payload");
                  String vid = String.valueOf(p.get("vehicleId"));
                  double lng = toD(p.get("lng")), lat = toD(p.get("lat"));
                  Long ts = toL(p.get("ts")); if (ts==null) ts = ((Number)msg.getOrDefault("ts",0)).longValue();
                  if (!validLatLng(lat,lng)){ write(ctx, nack(seq,400,"bad lat/lng")); return; }
                  if (Math.abs(System.currentTimeMillis()-ts)>10*60*1000){ write(ctx, nack(seq,422,"ts out of range")); return; }
                  long last = lastTs.getOrDefault(vid,0L);
                  if (ts-last < minIntervalMs){ write(ctx, nack(seq,429,"too frequent")); return; }
                  lastTs.put(vid, ts);
                  // 入库：最新 + 轨迹（轨迹幂等）
                  jdbc.update("INSERT INTO vehicle(vehicle_id) VALUES(?) ON DUPLICATE KEY UPDATE plate_no=plate_no", vid);
                  jdbc.update("REPLACE INTO vehicle_latest(vehicle_id,lng,lat,speed,heading,status,ts) VALUES(?,?,?,?,?,?,?)",
                    vid,lng,lat, p.get("speed"), p.get("heading"), p.get("status"), ts);
                  jdbc.update("INSERT IGNORE INTO vehicle_track(vehicle_id,ts,lng,lat,speed,heading,status) VALUES(?,?,?,?,?,?,?)",
                    vid, ts, lng, lat, p.get("speed"), p.get("heading"), p.get("status"));
                  write(ctx, ack(seq));
                  // 广播给 WS 订阅者
                  Map<String,Object> out = new LinkedHashMap<>(p); out.put("ts", ts);
                  ws.broadcast(M.writeValueAsString(out));
                  return;
                }
                if ("BATCH".equals(type)){
                  List<Map<String,Object>> arr = (List<Map<String,Object>>) msg.get("payload");
                  for (Map<String,Object> p : arr) {
                    Map<String,Object> m = new HashMap<>();
                    m.put("type","LOCATION"); m.put("seq",seq); m.put("token",token); m.put("ts",p.get("ts")); m.put("payload",p);
                    channelRead0(ctx, Unpooled.wrappedBuffer(M.writeValueAsBytes(m))); // 复用单点逻辑
                  }
                  return;
                }
                write(ctx, nack(seq,400,"unknown type"));
              }
              private void write(ChannelHandlerContext ctx, String s){
                ByteBuf out = ctx.alloc().buffer(s.length()); out.writeCharSequence(s, StandardCharsets.UTF_8); ctx.writeAndFlush(out);
              }
              private String ack(long seq){ return "{\"type\":\"ACK\",\"rc\":0,\"seq\":"+seq+",\"msg\":\"ok\"}"; }
              private String nack(long seq,int rc,String m){ return "{\"type\":\"NACK\",\"rc\":"+rc+",\"seq\":"+seq+",\"msg\":\""+m+"\"}"; }
              private boolean validLatLng(double lat,double lng){ return lat>=-90 && lat<=90 && lng>=-180 && lng<=180; }
              private double toD(Object o){ return o==null?0:((Number)o).doubleValue(); }
              private Long toL(Object o){ return o==null?null:((Number)o).longValue(); }
            });
        }
      }).bind(port).sync();
    System.out.println("Netty ingest on TCP "+port);
  }
  @PreDestroy public void stop(){ if (boss!=null) boss.shutdownGracefully(); if (worker!=null) worker.shutdownGracefully(); }
}
