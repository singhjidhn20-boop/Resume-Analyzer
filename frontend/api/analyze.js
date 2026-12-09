const { JOBS, calculateMatch, extractSkills, handler, readBody, send } = require("./_lib");

const toNumber = (value, fallback, parse) => {
  const parsed = parse(String(value ?? ""));
  return Number.isFinite(parsed) ? parsed : fallback;
};

const round = (value) => Math.round(value * 100) / 100;

module.exports = handler({ auth: true, methods: ["POST"] }, (req, res) => {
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

  send(res, 200, {
    candidate: name,
    degree,
    cgpa,
    experience,
    jobId,
    jobTitle: job.title,
    matchPercentage: round(match),
    eligible: checks.degree && checks.cgpa && checks.experience && checks.skills,
    checks,
    detectedSkills,
    missingSkills: requiredSkills.filter((skill) => !detectedSkills.includes(skill)),
  });
});
