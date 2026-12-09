const DEMO_ACCOUNTS = {
  "student@synapse.demo": { role: "Student", password: "student123", token: "student-token", name: "Jordan Lee" },
  "employer@synapse.demo": { role: "Employer", password: "employer123", token: "employer-token", name: "Priya Nair" },
  "admin@synapse.demo": { role: "College Admin", password: "admin123", token: "admin-token", name: "Dr. Alex Kim" },
  "demo@synapse.ai": { role: "Administrator", password: "demo123", token: "synapse-demo-token", name: "Alex Kim" },
};

const VALID_TOKENS = new Set(Object.values(DEMO_ACCOUNTS).map((account) => account.token));

const candidate = (name, degree, cgpa, experience, role, match, status) => ({
  name, degree, cgpa, experience, role, match, status,
});

const CANDIDATES = [
  candidate("Aarav Sharma", "B.Tech CSE", 8.7, 3, "Java Developer", 92, "Eligible"),
  candidate("Maya Chen", "B.Tech IT", 9.1, 4, "Frontend Engineer", 89, "Eligible"),
  candidate("Leo Martins", "B.E. CSE", 7.9, 2, "Backend Engineer", 84, "Eligible"),
  candidate("Nina Patel", "MCA", 8.4, 3, "Full Stack Developer", 81, "Eligible"),
  candidate("Owen Brooks", "B.Tech CSE", 7.6, 1, "QA Engineer", 76, "Review"),
  candidate("Sara Wilson", "B.Sc. CS", 8.2, 5, "Data Analyst", 73, "Review"),
  candidate("Ethan Park", "B.Tech IT", 7.4, 2, "Frontend Engineer", 71, "Review"),
  candidate("Zara Khan", "M.Tech CSE", 9.3, 6, "Backend Engineer", 94, "Eligible"),
  candidate("Liam Davis", "B.E. IT", 7.1, 1, "Java Developer", 68, "Review"),
  candidate("Isha Roy", "BCA", 8.8, 3, "Full Stack Developer", 87, "Eligible"),
  candidate("Noah Garcia", "B.Tech CSE", 6.9, 2, "QA Engineer", 64, "Review"),
  candidate("Emma Stone", "MCA", 8.5, 4, "Data Analyst", 79, "Eligible"),
];

const job = (title, department, location, degree, minimumCgpa, minimumExperience, minimumMatch, openings, ...requiredSkills) => ({
  title, department, location, degree, minimumCgpa, minimumExperience, minimumMatch, openings, requiredSkills,
});

const JOBS = [
  job("Java Developer", "Engineering", "Bengaluru", "B.Tech CSE", 7.0, 0, 60.0, 3, "Java", "SQL", "Spring", "DSA"),
  job("Frontend Engineer", "Product", "Remote", "B.Tech IT", 7.5, 1, 65.0, 4, "HTML", "CSS", "JavaScript", "React"),
  job("Backend Engineer", "Platform", "Pune", "B.E. CSE", 7.0, 2, 70.0, 2, "Java", "SQL", "Spring", "MySQL"),
  job("Full Stack Developer", "Digital", "Hyderabad", "MCA", 7.5, 1, 60.0, 3, "Java", "React", "SQL", "Git"),
];

const SKILL_DATABASE = ["java", "python", "c", "c++", "sql", "html", "css", "javascript", "react", "spring", "oops", "dsa", "mysql", "git"];
const WORD_BOUNDED_SKILLS = new Set(["c", "c++", "dsa"]);

function escapeRegExp(value) {
  return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

function extractSkills(resumeText) {
  const text = String(resumeText || "").toLowerCase();
  return SKILL_DATABASE.filter((skill) => {
    if (WORD_BOUNDED_SKILLS.has(skill)) {
      return new RegExp(`(^|[^a-z0-9])${escapeRegExp(skill)}([^a-z0-9]|$)`).test(text);
    }
    return text.includes(skill);
  });
}

function calculateMatch(detected, required) {
  if (required.length === 0) return 0;
  const matched = required.filter((skill) => detected.includes(skill.toLowerCase())).length;
  return (matched * 100) / required.length;
}

function setCors(req, res) {
  const allowedOrigins = process.env.ALLOWED_ORIGIN || "*";
  const requestOrigin = req.headers.origin;
  let allowOrigin = "*";
  if (allowedOrigins !== "*" && requestOrigin) {
    const match = allowedOrigins.split(",").some((origin) => origin.trim().toLowerCase() === requestOrigin.trim().toLowerCase());
    allowOrigin = match ? requestOrigin : "null";
  }
  res.setHeader("Access-Control-Allow-Origin", allowOrigin);
  res.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type");
  res.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
}

function send(res, status, body) {
  if (status === 204) {
    res.status(204).end();
    return;
  }
  res.status(status).json(body);
}

function isAuthenticated(req) {
  const authorization = req.headers.authorization || "";
  if (!authorization.startsWith("Bearer ")) return false;
  return VALID_TOKENS.has(authorization.slice("Bearer ".length));
}

function handler(options, action) {
  return async (req, res) => {
    setCors(req, res);
    if (req.method === "OPTIONS") return send(res, 204);
    if (options.methods && !options.methods.includes(req.method)) {
      return send(res, 405, { error: "Method not allowed" });
    }
    if (options.auth && !isAuthenticated(req)) {
      return send(res, 401, { error: "Demo authentication required" });
    }
    try {
      await action(req, res);
    } catch (error) {
      console.error("API error:", error);
      send(res, 500, { error: "Internal server error" });
    }
  };
}

function readBody(req) {
  if (req.body && typeof req.body === "object") return req.body;
  if (typeof req.body === "string") {
    try { return JSON.parse(req.body); } catch { return {}; }
  }
  return {};
}

module.exports = {
  CANDIDATES,
  DEMO_ACCOUNTS,
  JOBS,
  calculateMatch,
  extractSkills,
  handler,
  readBody,
  send,
};
