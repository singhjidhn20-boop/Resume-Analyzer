const { JOBS, calculateMatch, extractSkills, handler, readBody, send } = require("./_lib");
const { query } = require("./_db");

const toNumber = (value, fallback, parse) => {
  const parsed = parse(String(value ?? ""));
  return Number.isFinite(parsed) ? parsed : fallback;
};

const round = (value) => Math.round(value * 100) / 100;

module.exports = handler({ auth: true, methods: ["POST"] }, async (req, res) => {
  const body = readBody(req);
  const name = String(body.name || "Candidate").slice(0, 200);
  const degree = String(body.degree || "B.Tech CSE").slice(0, 100);
  const cgpa = toNumber(body.cgpa, 0, Number.parseFloat);
  const experience = toNumber(body.experience, 0, (v) => Number.parseInt(v, 10));
  const resumeText = String(body.resumeText || "").slice(0, 50000);
  const jobId = toNumber(body.jobId, 0, (v) => Number.parseInt(v, 10));

  const job = JOBS[Math.max(0, Math.min(jobId, JOBS.length - 1))];
  const requiredSkills = job.requiredSkills.map((skill) => skill.toLowerCase());
  const detectedSkills = extractSkills(resumeText);
  const match = calculateMatch(detectedSkills, requiredSkills);

  const checks = {
    degree: degree.toLowerCase() === job.degree.toLowerCase(),
    cgpa: cgpa >= job.minimumCgpa,
    experience: experience >= job.minimumExperience,
    skills: match >= job.minimumMatch,
  };

  const eligible = checks.degree && checks.cgpa && checks.experience && checks.skills;
  const missingSkills = requiredSkills.filter((skill) => !detectedSkills.includes(skill));
  const safeCgpa = Math.max(0, Math.min(cgpa, 10));
  const safeExperience = Math.max(0, Math.min(experience, 60));

  await query(
    `INSERT INTO analyses (candidate_name, degree, cgpa, experience, job_id, job_title, match_percentage, eligible, detected_skills, missing_skills)
     VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10)`,
    [name, degree, safeCgpa, safeExperience, jobId, job.title, round(match), eligible, detectedSkills, missingSkills]
  );

  send(res, 200, {
    candidate: name,
    degree,
    cgpa,
    experience,
    jobId,
    jobTitle: job.title,
    matchPercentage: round(match),
    eligible,
    checks,
    detectedSkills,
    missingSkills,
  });
});
