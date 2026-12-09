const { handler, send } = require("./_lib");

module.exports = handler({}, (req, res) => {
  send(res, 200, {
    status: "ok",
    service: "Resume Analyzer",
    database: "fallback",
    date: new Date().toISOString().slice(0, 10),
  });
});
