const { CANDIDATES, handler, send } = require("./_lib");

const metric = (label, value, delta, context) => ({ label, value, delta, context });

module.exports = handler({ auth: true }, (req, res) => {
  const eligible = CANDIDATES.filter((candidate) => candidate.status === "Eligible").length;
  const averageMatch = Math.round(CANDIDATES.reduce((total, candidate) => total + candidate.match, 0) / CANDIDATES.length);
  send(res, 200, {
    metrics: [
      metric("Total candidates", "12", "+3", "this month"),
      metric("Eligible profiles", String(eligible), "+12%", "from last week"),
      metric("Average match", `${averageMatch}%`, "+8.4%", "vs last month"),
      metric("Open requisitions", "12", "+2", "active roles"),
      metric("Profiles reviewed", "48", "+18%", "this month"),
      metric("Skill gaps found", "31", "-9%", "fewer gaps"),
      metric("Shortlisted", "17", "+5", "this week"),
      metric("Interviews", "9", "+3", "scheduled"),
      metric("Offer conversion", "67%", "+4%", "this quarter"),
      metric("Time to shortlist", "1.8d", "-0.6d", "improvement"),
      metric("Remote candidates", "5", "+2", "available"),
      metric("Hiring coverage", "82%", "+6%", "active"),
    ],
    skillAlignment: [43, 58, 52, 68, 74, 82, 76, 88],
  });
});
