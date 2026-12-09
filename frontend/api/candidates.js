const { handler, send } = require("./_lib");
const { query } = require("./_db");

module.exports = handler({ auth: true }, async (req, res) => {
  const { rows } = await query(
    "SELECT name, degree, cgpa::float AS cgpa, experience, role, match, status FROM candidates ORDER BY match DESC, id ASC"
  );
  send(res, 200, { candidates: rows });
});
