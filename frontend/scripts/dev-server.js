// Local stand-in for Vercel: serves static files with clean URLs and runs /api handlers.
const http = require("http");
const fs = require("fs");
const path = require("path");

const root = path.resolve(__dirname, "..");
const port = Number(process.env.PORT) || 3000;

const envFile = [path.join(root, ".env.development.local"), path.join(root, "..", ".env.development.local")]
  .find((file) => fs.existsSync(file));
if (envFile) {
  for (const line of fs.readFileSync(envFile, "utf8").split("\n")) {
    const match = line.match(/^([A-Za-z_][A-Za-z0-9_]*)=(.*)$/);
    if (match && !(match[1] in process.env)) process.env[match[1]] = match[2].replace(/^(['"])(.*)\1$/, "$2");
  }
}

const types = { ".html": "text/html", ".css": "text/css", ".js": "text/javascript", ".json": "application/json", ".svg": "image/svg+xml", ".png": "image/png" };

function resolveApi(urlPath) {
  const relative = urlPath.replace(/^\/api\/?/, "") || "index";
  const file = path.join(root, "api", relative + ".js");
  if (!file.startsWith(path.join(root, "api")) || path.basename(file).startsWith("_")) return null;
  return fs.existsSync(file) ? file : null;
}

function resolveStatic(urlPath) {
  const clean = path.normalize(decodeURIComponent(urlPath)).replace(/^(\.\.[/\\])+/, "");
  const candidates = [clean, clean + ".html", path.join(clean, "index.html")];
  for (const candidate of candidates) {
    const file = path.join(root, candidate);
    if (file.startsWith(root) && fs.existsSync(file) && fs.statSync(file).isFile()) return file;
  }
  return null;
}

http.createServer((req, res) => {
  const { pathname } = new URL(req.url, "http://localhost");

  if (pathname === "/api" || pathname.startsWith("/api/")) {
    const file = resolveApi(pathname);
    if (!file) return res.writeHead(404, { "Content-Type": "application/json" }).end('{"error":"Not found"}');
    let raw = "";
    req.on("data", (chunk) => (raw += chunk));
    req.on("end", async () => {
      try { req.body = raw ? JSON.parse(raw) : undefined; } catch { req.body = raw; }
      res.status = (code) => { res.statusCode = code; return res; };
      res.json = (body) => { res.setHeader("Content-Type", "application/json"); res.end(JSON.stringify(body)); };
      try {
        await require(file)(req, res);
      } catch (error) {
        console.error(error);
        if (!res.headersSent) res.writeHead(500).end('{"error":"Server error"}');
      }
    });
    return;
  }

  const file = resolveStatic(pathname === "/" ? "/index.html" : pathname);
  if (!file) return res.writeHead(404).end("Not found");
  res.writeHead(200, { "Content-Type": types[path.extname(file)] || "application/octet-stream" });
  fs.createReadStream(file).pipe(res);
}).listen(port, () => console.log(`Synapse dev server on http://localhost:${port}`));
