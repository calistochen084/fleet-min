package demo.api;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*; import java.util.*;

@RestController @RequestMapping("/api")
public class VehicleController {
  private final JdbcTemplate jdbc; public VehicleController(JdbcTemplate j){ this.jdbc=j; }
  record R(int code,String msg,Object data){} private R ok(Object d){ return new R(0,"ok",d); } private R bad(String m){ return new R(1,m,null); }

  @GetMapping("/healthz") public String health(){ return "ok"; }

  @GetMapping("/vehicles/{id}/latest")
  public R latest(@PathVariable String id){
    var rows = jdbc.queryForList("SELECT vehicle_id,lng,lat,speed,heading,status,ts FROM vehicle_latest WHERE vehicle_id=?", id);
    return rows.isEmpty()? bad("not found") : ok(rows.get(0));
  }

  @GetMapping("/vehicles/{id}/tracks")
  public R tracks(@PathVariable String id, @RequestParam long start, @RequestParam long end,
                  @RequestParam(defaultValue="1") int step, @RequestParam(defaultValue="2000") int limit){
    var sql = "SELECT vehicle_id,ts,lng,lat,speed,heading,status FROM vehicle_track WHERE vehicle_id=? AND ts BETWEEN ? AND ? ORDER BY ts LIMIT ?";
    var rows = jdbc.queryForList(sql, id, start, end, Math.min(limit, 20000)*(Math.max(step,1)));
    if (step<=1) return ok(rows);
    List<Map<String,Object>> out = new ArrayList<>(); for (int i=0;i<rows.size();i+=step) out.add(rows.get(i));
    return ok(out);
  }
}
