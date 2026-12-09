const { Pool } = require("pg");

let pool;

function getPool() {
  if (!process.env.DATABASE_URL) return null;
  if (!pool) {
    pool = new Pool({ connectionString: process.env.DATABASE_URL, max: 3 });
  }
  return pool;
}

async function query(text, params) {
  const activePool = getPool();
  if (!activePool) throw new Error("DATABASE_URL is not configured");
  return activePool.query(text, params);
}

module.exports = { getPool, query };
