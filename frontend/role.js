const $ = (selector) => document.querySelector(selector);
const apiBase = (window.SYNAPSE_API_BASE || "").replace(/\/$/, "");
const apiUrl = (path) => apiBase ? apiBase + path : path;
const token = localStorage.getItem("synapse_demo_token");
const user = JSON.parse(localStorage.getItem("synapse_demo_user") || "null");

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;"
  })[char]);
}

function initials(name) {
  return String(name).split(" ").map((part) => part[0]).join("").slice(0, 2).toUpperCase();
}

async function api(path, options = {}) {
  if (!token) throw new Error("Authentication required");
  const headers = { ...(options.headers || {}) };
  headers.Authorization = `Bearer ${token}`;
  const response = await fetch(apiUrl(path), { ...options, headers });
  const text = await response.text();
  let data;
  try {
    data = JSON.parse(text);
  } catch {
    throw new Error(`API returned ${response.status}: ${text.slice(0, 80) || "non-JSON response"}`);
  }
  if (!response.ok) throw new Error(data.error || "Request failed");
  return data;
}

if (!token || !user) window.location.href = "/";
document.querySelectorAll(".profile-name").forEach((item) => item.textContent = user?.name || "");
document.querySelectorAll(".avatar").forEach((item) => item.textContent = initials(user?.name || ""));

document.querySelectorAll(".logout-button").forEach((button) => {
  button.addEventListener("click", () => {
    localStorage.removeItem("synapse_demo_token");
    localStorage.removeItem("synapse_demo_user");
    window.location.href = "/";
  });
});

async function loadBaseData() {
  const [stats, candidates, jobs] = await Promise.all([api("/api/stats"), api("/api/candidates"), api("/api/jobs")]);
  window.synapseJobs = jobs.jobs;
  window.synapseCandidates = candidates.candidates;
  renderStats(stats.metrics);
  renderCandidates(candidates.candidates);
  renderJobs(jobs.jobs);
  return { stats, candidates: candidates.candidates, jobs: jobs.jobs };
}

function renderStats(metrics) {
  const host = document.querySelector("#studentStats") || document.querySelector("#employerStats") || document.querySelector("#adminStats");
  if (!host) return;
  host.innerHTML = metrics.slice(0, 4).map((metric) => `
    <article class="stat-card"><div class="stat-card-header"><span>${escapeHtml(metric.label)}</span><i></i></div>
    <strong>${escapeHtml(metric.value)}</strong><small><b>${escapeHtml(metric.delta)}</b> ${escapeHtml(metric.context)}</small></article>
  `).join("");
}

function renderCandidates(candidates) {
  const studentTarget = $("#candidateTable");
  if (studentTarget) {
    studentTarget.innerHTML = candidates.map((candidate) => candidateRow(candidate)).join("");
  }
  const adminTarget = $("#adminTable");
  if (adminTarget) adminTarget.innerHTML = candidates.map((candidate) => candidateRow(candidate)).join("");
}

function candidateRow(candidate) {
  return `<tr><td><div class="table-person"><span class="person-avatar">${initials(candidate.name)}</span><strong>${escapeHtml(candidate.name)}</strong></div></td>
    <td>${escapeHtml(candidate.degree)}</td><td>${candidate.cgpa}</td><td>${candidate.experience} yrs</td>
    <td><span class="match-pill">${candidate.match}%</span></td>
    <td><span class="status-badge ${candidate.status === "Review" ? "review" : ""}">${escapeHtml(candidate.status)}</span></td></tr>`;
}

function renderJobs(jobs) {
  const employers = ["#studentJobs", "#employerJobs", "#adminJobs"];
  employers.forEach((selector) => {
    const host = $(selector);
    if (host) host.innerHTML = jobs.map((job) => `
      <article class="job-card"><div class="job-top"><span class="job-icon">▣</span><span class="job-open">${job.openings} OPEN</span></div>
      <h3>${escapeHtml(job.title)}</h3><p>${escapeHtml(job.department)} · ${escapeHtml(job.location)}</p>
      <div class="job-meta"><span>${escapeHtml(job.degree)}</span><span>CGPA ${job.minimumCgpa}+</span><span>${job.minimumExperience}+ yrs</span></div>
      <div class="job-skills">${job.requiredSkills.map((skill) => `<span>#${escapeHtml(skill)}</span>`).join("")}</div></article>
    `).join("");
  });
  ["#studentJobSelect", "#employerJobSelect"].forEach((selector) => {
    const select = $(selector);
    if (select) select.innerHTML = jobs.map((job, index) =>
      `<option value="${index}">${escapeHtml(job.title)} · CGPA ${job.minimumCgpa}+ · ${job.minimumExperience}+ yrs</option>`
    ).join("");
  });
}

async function initRolePage() {
  const app = document.querySelector(".role-app");
  if (!app) return;
  const role = app.dataset.role;
  if (user.role !== role) window.location.href = "/";
  try {
    await loadBaseData();
  } catch (error) {
    localStorage.removeItem("synapse_demo_token");
    localStorage.removeItem("synapse_demo_user");
    window.location.href = "/";
  }
}

initRolePage();

document.querySelectorAll("#candidateSearch, #adminSearch").forEach((input) => {
  input.addEventListener("input", () => {
    const query = input.value.toLowerCase();
    const table = input.id === "candidateSearch" ? $("#candidateTable") : $("#adminTable");
    if (!table) return;
    const filtered = (window.synapseCandidates || []).filter((candidate) =>
      `${candidate.name} ${candidate.degree} ${candidate.role}`.toLowerCase().includes(query));
    table.innerHTML = filtered.map(candidateRow).join("");
  });
});

const resumeFile = $("#resumeFile");
if (resumeFile) resumeFile.addEventListener("change", async (event) => {
  const file = event.target.files[0];
  if (!file) return;
  $("#uploadName").textContent = "Reading " + file.name + "...";
  try {
    let text = "";
    const extension = file.name.split(".").pop().toLowerCase();
    if (extension === "txt") text = await file.text();
    else if (extension === "pdf") {
      const pdfjs = await import("https://cdnjs.cloudflare.com/ajax/libs/pdf.js/4.10.38/pdf.min.mjs");
      pdfjs.GlobalWorkerOptions.workerSrc = "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/4.10.38/pdf.worker.min.mjs";
      const pdf = await pdfjs.getDocument({ data: await file.arrayBuffer() }).promise;
      const pages = [];
      for (let number = 1; number <= pdf.numPages; number++) {
        const page = await pdf.getPage(number);
        const content = await page.getTextContent();
        pages.push(content.items.map((item) => item.str).join(" "));
      }
      text = pages.join("\n");
    } else if (extension === "docx" && window.JSZip) {
      const zip = await window.JSZip.loadAsync(await file.arrayBuffer());
      text = (await zip.file("word/document.xml").async("string")).replace(/<[^>]+>/g, " ").replace(/\s+/g, " ");
    } else throw new Error("Unsupported resume format");
    $("#resumeText").value = text.trim();
    $("#uploadName").textContent = file.name + " · extracted";
  } catch (error) {
    $("#uploadName").textContent = "Upload failed";
  }
});

async function analyze(form, target) {
  const button = form.querySelector("button[type=submit]");
  button.disabled = true;
  try {
    const result = await api("/api/analyze", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(Object.fromEntries(new FormData(form)))
    });
    const score = Math.round(result.matchPercentage);
    target.innerHTML = `<div class="panel-heading"><div><span class="eyebrow">Eligibility report</span><h3>Analysis complete</h3></div></div>
      <div class="result-score"><div class="score-ring" style="--score:${score}%"><div><strong>${score}%</strong><span>skill match</span></div></div>
      <div class="result-status"><h3 class="${result.eligible ? "eligible" : "not-eligible"}">${result.eligible ? "Eligible" : "Needs review"}</h3><p>${escapeHtml(result.jobTitle)}</p></div></div>
      <div class="result-section"><h4>Detected skills</h4><div class="chips">${result.detectedSkills.map((skill) => `<span class="chip">${escapeHtml(skill)}</span>`).join("")}</div></div>
      <div class="result-section"><h4>Missing skills</h4><div class="chips">${result.missingSkills.map((skill) => `<span class="chip missing">${escapeHtml(skill)}</span>`).join("") || '<span class="chip">No gaps</span>'}</div></div>
      <div class="result-section"><h4>Employer criteria</h4><div class="chips">${Object.entries(result.checks).map(([name, passed]) => `<span class="chip ${passed ? "" : "missing"}">${passed ? "✓" : "×"} ${escapeHtml(name)}</span>`).join("")}</div></div>`;
  } catch (error) {
    target.innerHTML = `<div class="empty-state"><h3>Analysis unavailable</h3><p>${escapeHtml(error.message)}</p></div>`;
  } finally {
    button.disabled = false;
  }
}

["#studentAnalyze", "#employerAnalyze"].forEach((selector) => {
  const form = $(selector);
  if (!form) return;
  form.addEventListener("submit", (event) => {
    event.preventDefault();
    analyze(form, selector === "#studentAnalyze" ? $("#studentResult") : $("#employerResult"));
  });
});

const jobDialog = $("#jobDialog");
if ($("#newJobButton")) $("#newJobButton").addEventListener("click", () => jobDialog.showModal());
if ($("#closeJobDialog")) $("#closeJobDialog").addEventListener("click", () => jobDialog.close());
if ($("#jobForm")) $("#jobForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    await api("/api/jobs", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(Object.fromEntries(new FormData(event.currentTarget))) });
    jobDialog.close();
    const jobs = await api("/api/jobs");
    renderJobs(jobs.jobs);
  } catch (error) {
    alert(error.message);
  }
});
