const { JOBS, handler, send } = require("./_lib");

module.exports = handler({ auth: true, methods: ["GET", "POST"] }, (req, res) => {
  if (req.method === "POST") {
    return send(res, 503, { error: "PostgreSQL is unavailable" });
  }
  send(res, 200, { jobs: JOBS });
});
