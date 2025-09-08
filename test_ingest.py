#!/usr/bin/env python3
import os, socket, struct, json, time, pymysql
HOST, PORT = "127.0.0.1", 9000
TOKEN = "team-demo"
VEHICLE_ID = "京A12345"
DB_HOST = os.getenv("DB_HOST", "127.0.0.1")
DB_USER = os.getenv("DB_USER", "c")
DB_PASS = os.getenv("DB_PASS", "1")
DB_NAME = os.getenv("DB_NAME", "fleet")

def send(sock, obj):
    data = json.dumps(obj).encode()
    print(">>>", data.decode())
    sock.sendall(struct.pack(">I", len(data)) + data)

def recvall(sock, n):
    buf = b""
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk: break
        buf += chunk
    return buf

def recv(sock):
    l = struct.unpack(">I", recvall(sock, 4))[0]
    data = recvall(sock, l)
    print("<<<", data.decode())
    return json.loads(data.decode())

def main():
    s = socket.create_connection((HOST, PORT)); s.settimeout(5)
    send(s, {"ver":1,"type":"AUTH","seq":1,"token":TOKEN,"ts":int(time.time()*1000)})
    recv(s)
    payload = {"vehicleId":VEHICLE_ID,"lng":116.3975,"lat":39.9087,"speed":30,"heading":90,"status":0,"ts":int(time.time()*1000)}
    send(s, {"ver":1,"type":"LOCATION","seq":2,"token":TOKEN,"ts":int(time.time()*1000),"payload":payload})
    try: recv(s)
    except Exception as e: print("recv LOCATION timeout:", e)
    s.close()
    try:
        db = pymysql.connect(host=DB_HOST, user=DB_USER, password=DB_PASS, database=DB_NAME)
        cur = db.cursor(); cur.execute("SELECT * FROM vehicle_latest WHERE vehicle_id=%s", (VEHICLE_ID,))
        row = cur.fetchone(); print("DB:", "OK" if row else "NO ROW", row); db.close()
    except Exception as e:
        print("DB FAILED:", e)

if __name__ == "__main__": main()
