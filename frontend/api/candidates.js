const { CANDIDATES, handler, send } = require("./_lib");

module.exports = handler({ auth: true }, (req, res) => {
  send(res, 200, { candidates: CANDIDATES });
});
