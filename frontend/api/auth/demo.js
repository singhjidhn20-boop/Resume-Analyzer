const { DEMO_ACCOUNTS, handler, readBody, send } = require("../_lib");

module.exports = handler({ methods: ["POST"] }, (req, res) => {
  const body = readBody(req);
  const email = String(body.email || "").toLowerCase();
  const password = String(body.password || "");
  const account = DEMO_ACCOUNTS[email];
  if (!account || account.password !== password) {
    return send(res, 401, { error: "Invalid demo credentials" });
  }
  send(res, 200, {
    token: account.token,
    user: { name: account.name, email, role: account.role },
  });
});
