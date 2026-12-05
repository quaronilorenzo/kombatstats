import json
import os
import sys
import urllib.error
import urllib.request
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

BACKEND = os.environ.get("BACKEND_URL", "http://localhost:8080").rstrip("/")
PORT = int(os.environ.get("PORT", "5173"))
ROOT = Path(__file__).resolve().parent / "public"
FORWARDED_HEADERS = ("Content-Type", "Authorization", "Accept")
HOP_HEADERS = {"transfer-encoding", "connection", "keep-alive", "content-length", "server", "date"}


class Handler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(ROOT), **kwargs)

    def do_GET(self):
        if self.path.startswith("/api/"):
            return self.proxy()
        if self.path == "/__config":
            return self.send_json(200, {"backend": BACKEND})
        return super().do_GET()

    def do_POST(self):
        self.proxy_or_404()

    def do_PUT(self):
        self.proxy_or_404()

    def do_PATCH(self):
        self.proxy_or_404()

    def do_DELETE(self):
        self.proxy_or_404()

    def proxy_or_404(self):
        if self.path.startswith("/api/"):
            return self.proxy()
        self.send_json(404, {"error": "not found"})

    def proxy(self):
        length = int(self.headers.get("Content-Length") or 0)
        body = self.rfile.read(length) if length else None
        request = urllib.request.Request(BACKEND + self.path[4:], data=body, method=self.command)
        for name in FORWARDED_HEADERS:
            value = self.headers.get(name)
            if value:
                request.add_header(name, value)
        try:
            with urllib.request.urlopen(request, timeout=30) as response:
                self.relay(response.status, response.headers, response.read())
        except urllib.error.HTTPError as error:
            self.relay(error.code, error.headers, error.read())
        except (urllib.error.URLError, ConnectionError, TimeoutError) as error:
            reason = getattr(error, "reason", error)
            self.send_json(502, {
                "proxyError": True,
                "title": "Backend non raggiungibile",
                "detail": f"{BACKEND} non risponde: {reason}",
            })

    def relay(self, status, headers, data):
        self.send_response(status)
        for name, value in headers.items():
            if name.lower() not in HOP_HEADERS:
                self.send_header(name, value)
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def send_json(self, status, payload):
        data = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def end_headers(self):
        if not self.path.startswith("/api/"):
            self.send_header("Cache-Control", "no-store")
        super().end_headers()

    def log_message(self, fmt, *args):
        if self.path.startswith("/api/"):
            sys.stderr.write(f"{self.command} {self.path[4:]} -> {args[1] if len(args) > 1 else ''}\n")


if __name__ == "__main__":
    server = ThreadingHTTPServer(("127.0.0.1", PORT), Handler)
    print(f"KombatStats API Lab su http://localhost:{PORT}  (proxy -> {BACKEND})")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        server.server_close()
