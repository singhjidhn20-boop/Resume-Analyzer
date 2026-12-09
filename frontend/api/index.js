const { handler, send } = require("./_lib");

module.exports = handler({}, (req, res) => {
  send(res, 200, {
    service: "Resume Analyzer API",
    endpoints: [
      "GET /api/health",
      "POST /api/auth/demo",
      "GET /api/stats",
      "GET /api/candidates",
      "GET /api/jobs",
      "POST /api/analyze",
    ],
  });
});
