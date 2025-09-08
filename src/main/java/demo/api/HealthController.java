package demo.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 简单健康检查控制器
 * 访问 http://127.0.0.1:8080/healthz 会返回 "ok"
 */
@RestController
public class HealthController {

    @GetMapping("/healthz")
    public String health() {
        return "ok";
    }
}
