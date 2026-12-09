const { handler, send } = require("./_lib");
const { query } = require("./_db");

module.exports = handler({}, async (req, res) => {
  let database = "unavailable";
  try {
    await query("SELECT 1");
    database = "neon";
  } catch (error) {
    console.error("Database health check failed:", error.message);
  }
  send(res, database === "neon" ? 200 : 503, {
    status: database === "neon" ? "ok" : "degraded",
    service: "Resume Analyzer",
    database,
    date: new Date().toISOString().slice(0, 10),
  });
});
