# Fleet-Min (Java 17 + Spring Boot + Netty + MySQL)

## 依赖
- JDK 17
- VS Code + Extension Pack for Java
- MySQL 8 (有库 `fleet` 与三表：vehicle / vehicle_latest / vehicle_track)

## 克隆与运行
```bash
git clone <repo> && cd fleet-min
./mvnw -q -DskipTests package
java -jar target/fleet-min-0.0.1.jar --app.ingest.min-interval-ms=1
