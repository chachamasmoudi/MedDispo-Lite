// Serveur de développement MedDispo Lite : sert le front et relaie /api (REST) et /soap (SOAP)
// vers les services existants. Le navigateur ne voit qu'une seule origine : pas de CORS.
// Lancer : node server.js   (variables optionnelles : PORT, REST_URL, SOAP_URL)
const http = require("http"), fs = require("fs"), path = require("path");
const PORT = process.env.PORT || 3000;
const REST = new URL(process.env.REST_URL || "http://localhost:8080/meddispo-rest/api");
const SOAP = new URL(process.env.SOAP_URL || "http://localhost:8081/meddispo/soap");
const TYPES = { ".html": "text/html; charset=utf-8", ".css": "text/css", ".js": "text/javascript", ".svg": "image/svg+xml", ".png": "image/png" };

function proxy(req, res, target, rest) {
  const opts = { hostname: target.hostname, port: target.port, path: target.pathname.replace(/\/$/, "") + rest,
                 method: req.method, headers: { ...req.headers, host: target.host } };
  const out = http.request(opts, r => { res.writeHead(r.statusCode, r.headers); r.pipe(res); });
  out.on("error", () => { res.writeHead(502, { "Content-Type": "application/json" }); res.end('{"erreur":"Backend injoignable"}'); });
  req.pipe(out);
}

http.createServer((req, res) => {
  const u = new URL(req.url, "http://localhost");
  if (u.pathname.startsWith("/api")) return proxy(req, res, REST, u.pathname.slice(4) + u.search);
  if (u.pathname === "/soap") return proxy(req, res, SOAP, u.search);
  const file = path.join(__dirname, u.pathname === "/" ? "index.html" : decodeURIComponent(u.pathname));
  if (!file.startsWith(__dirname)) { res.writeHead(403); return res.end(); }
  fs.readFile(file, (err, data) => {
    if (err) { res.writeHead(404); return res.end("404"); }
    res.writeHead(200, { "Content-Type": TYPES[path.extname(file)] || "application/octet-stream" });
    res.end(data);
  });
}).listen(PORT, () => console.log("MedDispo Lite : http://localhost:" + PORT));
