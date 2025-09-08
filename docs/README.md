# 对接说明（最小）
TCP 协议：4字节大端长度 + JSON
先 AUTH 再 LOCATION，token=team-demo
REST 校验：
  GET /api/vehicles/{id}/latest
  GET /api/vehicles/{id}/tracks?start=<ms>&end=<ms>&limit=1000
