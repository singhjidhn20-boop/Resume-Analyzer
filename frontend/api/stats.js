const { JOBS, handler, send } = require("./_lib");
const { query } = require("./_db");

const metric = (label, value, delta, context) => ({ label, value, delta, context });

module.exports = handler({ auth: true }, async (req, res) => {
  const [{ rows: [candidateStats] }, { rows: [analysisStats] }] = await Promise.all([
    query(
      "SELECT count(*)::int AS total, count(*) FILTER (WHERE status = 'Eligible')::int AS eligible, coalesce(round(avg(match)), 0)::int AS average_match FROM candidates"
    ),
    query("SELECT count(*)::int AS reviewed FROM analyses"),
  ]);
  send(res, 200, {
    metrics: [
      metric("Total candidates", String(candidateStats.total), "+3", "this month"),
      metric("Eligible profiles", String(candidateStats.eligible), "+12%", "from last week"),
      metric("Average match", `${candidateStats.average_match}%`, "+8.4%", "vs last month"),
      metric("Open requisitions", String(JOBS.reduce((total, job) => total + job.openings, 0)), "+2", "active roles"),
      metric("Profiles reviewed", String(analysisStats.reviewed), "+18%", "this month"),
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
