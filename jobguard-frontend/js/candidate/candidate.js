/* candidate.js - every candidate screen. The page is chosen by <body data-page="...">. */
const jobCard = j => '<div class="col-md-6"><div class="card job-card h-100"><div class="card-body"><div class="d-flex justify-content-between"><h6 class="mb-1">' + UI.esc(j.title) +
  '</h6>' + (j.companyVerified ? '<span class="badge text-bg-success"><i class="bi bi-patch-check"></i> Verified company</span>' : '') + '</div>' +
  '<div class="text-muted small mb-2">' + UI.esc(j.companyName) + ' &middot; ' + UI.esc(j.location) + (j.salaryRange ? ' &middot; ' + UI.esc(j.salaryRange) : '') + '</div>' +
  '<p class="small mb-3">' + UI.esc(j.description.length > 140 ? j.description.slice(0, 140) + "..." : j.description) + '</p>' +
  '<a href="job-details.html?id=' + j.id + '" class="btn btn-sm btn-outline-primary">View details</a></div></div></div>';

const appRows = list => list.map(a => '<tr><td>' + UI.esc(a.jobTitle) + '</td><td>' + UI.esc(a.companyName) + '</td><td>' + UI.statusBadge(a.status) + '</td><td>' +
  UI.fmtDate(a.appliedAt) + '</td><td>' + (a.interviewAt ? UI.fmtDateTime(a.interviewAt) : "-") + '</td></tr>').join("");

function reportView(e, full) {
  const r = e.latestReport;
  const ind = r.indicators.length ? r.indicators.map(i => '<div class="indicator"><div class="d-flex justify-content-between"><b>' + UI.esc(i.title) + '</b><span class="badge text-bg-warning">+' + i.points +
    '</span></div><div class="small">' + UI.esc(i.explanation) + '</div></div>').join("") : '<div class="alert alert-secondary mb-0">No warning indicators were triggered by the information you provided.</div>';
  let html = '<div class="row g-3"><div class="col-lg-4"><div class="card h-100"><div class="card-body text-center"><div class="score-circle bg-risk-' + r.riskLevel + '"><b>' + r.riskScore +
    '</b><span>/ 100</span></div><h5 class="mt-3">' + UI.riskBadge(r.riskLevel) + ' risk indicators</h5><div class="small text-muted mb-2">Status: ' + UI.esc(UI.nice(r.verificationStatus)) +
    '</div><div class="small text-muted">Checked ' + UI.fmtDateTime(r.createdAt) + '</div></div></div></div>' +
    '<div class="col-lg-8"><div class="card h-100"><div class="card-header">Advert details</div><div class="card-body small"><div class="row g-2">' +
    '<div class="col-sm-6"><b>Title:</b> ' + UI.esc(e.jobTitle) + '</div><div class="col-sm-6"><b>Company:</b> ' + UI.esc(e.companyName) + '</div>' +
    '<div class="col-sm-6"><b>Source:</b> ' + UI.esc(UI.nice(e.jobSource)) + '</div><div class="col-sm-6"><b>Location:</b> ' + UI.esc(e.location || "-") + '</div>' +
    '<div class="col-sm-6"><b>Salary:</b> ' + UI.esc(e.salary || "-") + '</div><div class="col-sm-6"><b>Recruiter email:</b> ' + UI.esc(e.recruiterEmail || "-") + '</div>' +
    '<div class="col-12"><b>URL:</b> ' + UI.esc(e.jobUrl || "-") + '</div><div class="col-12"><b>Fee requested:</b> ' + (e.feeRequested ? "Yes - " + UI.esc(e.feeDetails || "") : "No") + '</div></div></div></div></div></div>' +
    '<div class="card mt-3"><div class="card-header">Warning indicators</div><div class="card-body">' + ind + '</div></div>' +
    '<div class="card mt-3"><div class="card-header">Explanation</div><div class="card-body">' + UI.esc(r.explanation) + '</div></div>' +
    '<div class="card mt-3"><div class="card-header">Safety recommendations</div><ul class="list-group list-group-flush">' + r.recommendations.map(x => '<li class="list-group-item">' + UI.esc(x) + '</li>').join("") + '</ul></div>' +
    '<div class="disclaimer mt-3"><i class="bi bi-info-circle me-1"></i>' + UI.esc(r.disclaimer) + '</div>' +
    '<div class="d-flex flex-wrap gap-2 mt-3"><button class="btn btn-primary" id="recheck"><i class="bi bi-arrow-repeat"></i> Check again</button>' +
    '<a class="btn btn-outline-danger" href="report-job.html?id=' + e.id + '"><i class="bi bi-flag"></i> Report this job</a>' +
    '<a class="btn btn-outline-secondary" href="' + (full ? "verification-history.html" : "verification-details.html?id=" + e.id) + '">' + (full ? "Back to history" : "All reports for this job") + '</a></div>';
  if (full && e.reports) {
    html += '<div class="card mt-3"><div class="card-header">Report history for this advert</div><div class="table-responsive"><table class="table mb-0"><thead><tr><th>Date</th><th>Score</th><th>Risk</th><th>Status</th></tr></thead><tbody>' +
      e.reports.map(x => '<tr><td>' + UI.fmtDateTime(x.createdAt) + '</td><td>' + x.riskScore + '</td><td>' + UI.riskBadge(x.riskLevel) + '</td><td>' + UI.esc(UI.nice(x.verificationStatus)) + '</td></tr>').join("") + '</tbody></table></div></div>';
  }
  return html;
}

const CandidatePages = {
  dashboard() {
    Shell.run("Candidate Dashboard", async c => {
      const d = await API.get("/candidate/dashboard");
      c.innerHTML = '<div class="row g-3 mb-3">' + Shell.statCard("bi-shield-check", "primary", d.totalVerified, "Jobs verified") + Shell.statCard("bi-check-circle", "success", d.lowRisk, "Low risk") +
        Shell.statCard("bi-exclamation-circle", "warning", d.mediumRisk, "Medium risk") + Shell.statCard("bi-x-octagon", "danger", d.highRisk, "High risk") + '</div>' +
        '<div class="d-flex flex-wrap gap-2 mb-3"><a href="verify-job.html" class="btn btn-primary"><i class="bi bi-shield-check"></i> Verify a job</a><a href="search-jobs.html" class="btn btn-outline-primary"><i class="bi bi-search"></i> Search jobs</a>' +
        '<a href="profile.html" class="btn btn-outline-secondary"><i class="bi bi-person"></i> Update profile</a></div>' +
        '<div class="row g-3"><div class="col-lg-5"><div class="card h-100"><div class="card-header">Risk overview</div><div class="card-body"><div class="chart-box"><canvas id="risk-chart"></canvas></div></div></div></div>' +
        '<div class="col-lg-7"><div class="card h-100"><div class="card-header">Recent verifications</div><div class="table-responsive"><table class="table mb-0"><thead><tr><th>Job</th><th>Company</th><th>Risk</th><th></th></tr></thead><tbody>' +
        (d.recentVerifications.map(e => '<tr><td>' + UI.esc(e.jobTitle) + '</td><td>' + UI.esc(e.companyName) + '</td><td>' + UI.riskBadge(e.latestReport && e.latestReport.riskLevel) + '</td><td><a href="verification-details.html?id=' + e.id + '">View</a></td></tr>').join("") ||
          '<tr><td colspan="4">' + UI.empty("No verifications yet.", "bi-shield") + '</td></tr>') + '</tbody></table></div></div></div></div>' +
        '<div class="row g-3 mt-1"><div class="col-lg-6"><div class="card h-100"><div class="card-header">Recommended jobs</div><div class="card-body">' +
        (d.recommendedJobs.map(j => '<div class="d-flex justify-content-between border-bottom py-2"><div><b>' + UI.esc(j.title) + '</b><div class="small text-muted">' + UI.esc(j.companyName) + ' &middot; ' + UI.esc(j.location) + '</div></div><a class="btn btn-sm btn-outline-primary align-self-center" href="job-details.html?id=' + j.id + '">View</a></div>').join("") || UI.empty("No active jobs right now.", "bi-briefcase")) +
        '</div></div></div><div class="col-lg-6"><div class="card h-100"><div class="card-header">Recent applications</div><div class="table-responsive"><table class="table mb-0"><thead><tr><th>Job</th><th>Company</th><th>Status</th><th>Applied</th><th>Interview</th></tr></thead><tbody>' +
        (appRows(d.recentApplications) || '<tr><td colspan="5">' + UI.empty("You have not applied yet.", "bi-briefcase") + '</td></tr>') + '</tbody></table></div></div></div></div>';
      new Chart(c.querySelector("#risk-chart"), { type: "doughnut", data: { labels: ["Low", "Medium", "High"], datasets: [{ data: [d.lowRisk, d.mediumRisk, d.highRisk], backgroundColor: ["#16a34a", "#d97706", "#dc2626"] }] }, options: { maintainAspectRatio: false } });
    });
  },

  profile() {
    Shell.run("My Profile", async c => {
      const p = await API.get("/candidate/profile");
      c.innerHTML = '<div class="card" style="max-width:760px"><div class="card-body"><form id="f" novalidate><div class="row g-3">' +
        '<div class="col-md-6"><label class="form-label">Full name</label><input name="fullName" class="form-control" required maxlength="120" value="' + UI.esc(p.fullName) + '"></div>' +
        '<div class="col-md-6"><label class="form-label">Email</label><input class="form-control" disabled value="' + UI.esc(p.email) + '"></div>' +
        '<div class="col-md-6"><label class="form-label">Phone</label><input name="phone" class="form-control" maxlength="20" value="' + UI.esc(p.phone) + '"></div>' +
        '<div class="col-md-6"><label class="form-label">Location</label><input name="location" class="form-control" maxlength="100" value="' + UI.esc(p.location) + '"></div>' +
        '<div class="col-md-8"><label class="form-label">Education</label><input name="education" class="form-control" maxlength="200" value="' + UI.esc(p.education) + '"></div>' +
        '<div class="col-md-4"><label class="form-label">Experience (years)</label><input name="experienceYears" type="number" min="0" max="60" class="form-control" value="' + UI.esc(p.experienceYears) + '"></div>' +
        '<div class="col-12"><label class="form-label">Skills (comma separated)</label><textarea name="skills" class="form-control" rows="3" maxlength="1000">' + UI.esc(p.skills) + '</textarea><div class="form-text">Used to recommend jobs.</div></div>' +
        '</div><button class="btn btn-primary mt-3">Save profile</button></form></div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async e => {
        e.preventDefault();
        const body = { fullName: f.fullName.value, phone: f.phone.value, location: f.location.value, education: f.education.value, skills: f.skills.value, experienceYears: f.experienceYears.value === "" ? null : Number(f.experienceYears.value) };
        try { await UI.busy(f.querySelector("button"), () => API.put("/candidate/profile", body)); UI.toast("Profile saved."); } catch (err) { UI.showFieldErrors(f, err); }
      };
    });
  },

  resume() {
    Shell.run("Resume", async c => {
      const draw = async () => {
        const p = await API.get("/candidate/profile");
        c.innerHTML = '<div class="card" style="max-width:640px"><div class="card-body"><p class="mb-3">' + (p.hasResume ? '<i class="bi bi-file-earmark-check text-success"></i> Current resume: <b>' + UI.esc(p.resumeName) + '</b> <button class="btn btn-sm btn-link" id="dl">Download</button>' : 'No resume uploaded yet.') +
          '</p><input type="file" id="file" class="form-control mb-3" accept=".pdf,.doc,.docx"><div class="form-text mb-3">PDF, DOC or DOCX, maximum 5 MB.</div><button class="btn btn-primary" id="up">Upload resume</button></div></div>';
        const dl = c.querySelector("#dl"); if (dl) dl.onclick = () => API.openFile("/candidate/resume");
        c.querySelector("#up").onclick = async e => {
          const file = c.querySelector("#file").files[0];
          if (!file) { UI.toast("Choose a file first.", "warning"); return; }
          try { await UI.busy(e.currentTarget, () => API.upload("/candidate/resume", file)); UI.toast("Resume uploaded."); draw(); } catch (err) { UI.toast(err.message, "danger"); }
        };
      };
      await draw();
    });
  },

  "verify-job"() {
    Shell.run("Verify an External Job", c => {
      c.innerHTML = '<div class="row g-3"><div class="col-lg-8"><div class="card"><div class="card-body"><p class="text-muted">Paste the details of a job advert you found elsewhere. JobGuard analyses <b>only the information you enter</b>; it does not scrape other websites.</p><form id="f" novalidate><div class="row g-3">' +
        '<div class="col-12"><label class="form-label">Job URL</label><input name="jobUrl" class="form-control" maxlength="1000" placeholder="https://..."></div>' +
        '<div class="col-md-6"><label class="form-label">Company name *</label><input name="companyName" class="form-control" required maxlength="150"></div>' +
        '<div class="col-md-6"><label class="form-label">Job title *</label><input name="jobTitle" class="form-control" required maxlength="150"></div>' +
        '<div class="col-md-6"><label class="form-label">Location</label><input name="location" class="form-control" maxlength="100"></div>' +
        '<div class="col-md-6"><label class="form-label">Salary</label><input name="salary" class="form-control" maxlength="100"></div>' +
        '<div class="col-md-6"><label class="form-label">Recruiter email</label><input name="recruiterEmail" type="email" class="form-control" maxlength="150"></div>' +
        '<div class="col-md-6"><label class="form-label">Where did you see it? *</label><select name="jobSource" class="form-select" required><option value="LINKEDIN">LinkedIn</option><option value="NAUKRI">Naukri</option><option value="INDEED">Indeed</option><option value="GLASSDOOR">Glassdoor</option><option value="COMPANY_SITE">Company website</option><option value="AGENCY">Recruitment agency</option><option value="SOCIAL_MEDIA">Social media / messaging</option><option value="OTHER">Other</option></select></div>' +
        '<div class="col-12"><label class="form-label">Job description</label><textarea name="description" class="form-control" rows="5" maxlength="5000"></textarea></div>' +
        '<div class="col-12"><div class="form-check"><input type="checkbox" class="form-check-input" name="feeRequested" id="fee"><label class="form-check-label" for="fee">The recruiter asked me to pay a fee (registration, training, kit, deposit, etc.)</label></div></div>' +
        '<div class="col-12 d-none" id="fee-box"><label class="form-label">Fee details</label><input name="feeDetails" class="form-control" maxlength="500"></div></div>' +
        '<button class="btn btn-primary mt-3">Analyse this job</button></form></div></div></div>' +
        '<div class="col-lg-4"><div class="card"><div class="card-body small"><h6>How to read the result</h6><p>The score counts warning signs. It is <b>not</b> a probability of fraud. A low score never proves a job is genuine.</p></div></div></div></div>';
      const f = c.querySelector("#f");
      f.feeRequested.onchange = () => c.querySelector("#fee-box").classList.toggle("d-none", !f.feeRequested.checked);
      f.onsubmit = async e => {
        e.preventDefault();
        if (!f.checkValidity()) { f.classList.add("was-validated"); return; }
        const body = {}; ["jobUrl", "companyName", "jobTitle", "location", "salary", "recruiterEmail", "jobSource", "description", "feeDetails"].forEach(k => body[k] = f[k].value);
        body.feeRequested = f.feeRequested.checked;
        try { const r = await UI.busy(f.querySelector("button"), () => API.post("/candidate/verify-job", body)); location.href = "verification-result.html?id=" + r.id; }
        catch (err) { UI.showFieldErrors(f, err); }
      };
    });
  },

  "verification-result"() { CandidatePages._detail("Verification Result", false); },
  "verification-details"() { CandidatePages._detail("Verification Report Details", true); },
  _detail(title, full) {
    Shell.run(title, async c => {
      const id = UI.param("id"); if (!id) { c.innerHTML = UI.empty("No job selected."); return; }
      const draw = async () => {
        const e = await API.get("/candidate/verification-history/" + encodeURIComponent(id));
        c.innerHTML = reportView(e, full);
        c.querySelector("#recheck").onclick = async ev => {
          try { await UI.busy(ev.currentTarget, () => API.post("/candidate/verification-history/" + id + "/recheck")); UI.toast("New report generated."); draw(); } catch (err) { UI.toast(err.message, "danger"); }
        };
      };
      await draw();
    });
  },

  "verification-history"() {
    Shell.run("Verification History", async c => {
      const list = await API.get("/candidate/verification-history");
      const draw = () => {
        const lvl = c.querySelector("#lvl") ? c.querySelector("#lvl").value : "", q = c.querySelector("#q") ? c.querySelector("#q").value.toLowerCase() : "";
        const rows = list.filter(e => (!lvl || (e.latestReport && e.latestReport.riskLevel === lvl)) && (!q || (e.jobTitle + " " + e.companyName).toLowerCase().includes(q)));
        c.querySelector("#body").innerHTML = rows.map(e => '<tr><td>' + UI.esc(e.jobTitle) + '</td><td>' + UI.esc(e.companyName) + '</td><td>' + UI.esc(UI.nice(e.jobSource)) + '</td><td>' + (e.latestReport ? e.latestReport.riskScore : "-") +
          '</td><td>' + UI.riskBadge(e.latestReport && e.latestReport.riskLevel) + '</td><td>' + UI.fmtDate(e.submittedAt) + '</td><td><a class="btn btn-sm btn-outline-primary" href="verification-details.html?id=' + e.id + '">Open</a></td></tr>').join("") ||
          '<tr><td colspan="7">' + UI.empty("No matching verifications.", "bi-clock-history") + '</td></tr>';
      };
      c.innerHTML = '<div class="card"><div class="card-body"><div class="row g-2 mb-3"><div class="col-md-5"><input id="q" class="form-control" placeholder="Search by job or company"></div><div class="col-md-3"><select id="lvl" class="form-select"><option value="">All risk levels</option><option>LOW</option><option>MEDIUM</option><option>HIGH</option></select></div>' +
        '<div class="col-md-4 text-md-end"><a href="verify-job.html" class="btn btn-primary">New verification</a></div></div><div class="table-responsive"><table class="table align-middle"><thead><tr><th>Job</th><th>Company</th><th>Source</th><th>Score</th><th>Risk</th><th>Submitted</th><th></th></tr></thead><tbody id="body"></tbody></table></div></div></div>';
      c.querySelector("#q").oninput = draw; c.querySelector("#lvl").onchange = draw; draw();
    });
  },

  "report-job"() {
    Shell.run("Report Suspicious Job", async c => {
      const id = UI.param("id"); if (!id) { c.innerHTML = UI.empty("No job selected."); return; }
      const e = await API.get("/candidate/verification-history/" + encodeURIComponent(id));
      c.innerHTML = '<div class="card" style="max-width:640px"><div class="card-body"><p>You are reporting: <b>' + UI.esc(e.jobTitle) + '</b> at <b>' + UI.esc(e.companyName) + '</b>. An administrator will review it.</p><form id="f" novalidate>' +
        '<label class="form-label">What looks suspicious? *</label><textarea name="reason" class="form-control" rows="5" required minlength="10" maxlength="2000"></textarea><button class="btn btn-danger mt-3">Submit report</button></form></div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async ev => {
        ev.preventDefault();
        try { const r = await UI.busy(f.querySelector("button"), () => API.post("/candidate/report-job", { externalJobId: Number(id), reason: f.reason.value })); UI.toast(r.message); setTimeout(() => location.href = "verification-details.html?id=" + id, 1200); }
        catch (err) { UI.showFieldErrors(f, err); }
      };
    });
  },

  "search-jobs"() {
    Shell.run("Search Jobs", async c => {
      c.innerHTML = '<div class="row g-2 mb-3"><div class="col-md-5"><input id="q" class="form-control" placeholder="Job title, skill or company"></div><div class="col-md-4"><input id="loc" class="form-control" placeholder="Location"></div><div class="col-md-3"><button id="go" class="btn btn-primary w-100"><i class="bi bi-search"></i> Search</button></div></div><div id="results"></div>';
      const go = async () => {
        const r = c.querySelector("#results"); r.innerHTML = UI.spinner();
        try { const list = await API.get("/jobs?q=" + encodeURIComponent(c.querySelector("#q").value) + "&location=" + encodeURIComponent(c.querySelector("#loc").value));
          r.innerHTML = list.length ? '<div class="row g-3">' + list.map(jobCard).join("") + '</div>' : UI.empty("No jobs found.", "bi-search"); } catch (e) { r.innerHTML = '<div class="alert alert-danger">' + UI.esc(e.message) + '</div>'; }
      };
      c.querySelector("#go").onclick = go; c.querySelectorAll("input").forEach(i => i.onkeydown = e => { if (e.key === "Enter") go(); }); await go();
    });
  },

  "job-details"() {
    Shell.run("Job Details", async c => {
      const j = await API.get("/jobs/" + encodeURIComponent(UI.param("id")));
      c.innerHTML = '<div class="card"><div class="card-body"><div class="d-flex justify-content-between flex-wrap gap-2"><div><h4 class="mb-1">' + UI.esc(j.title) + '</h4><div class="text-muted">' + UI.esc(j.companyName) + ' &middot; ' + UI.esc(j.location) + '</div></div>' +
        (j.companyVerified ? '<span class="badge text-bg-success align-self-start"><i class="bi bi-patch-check"></i> Company verified by JobGuard</span>' : '') + '</div><hr><div class="row small mb-3"><div class="col-sm-4"><b>Type:</b> ' + UI.esc(j.jobType || "-") + '</div><div class="col-sm-4"><b>Salary:</b> ' + UI.esc(j.salaryRange || "-") +
        '</div><div class="col-sm-4"><b>Apply before:</b> ' + UI.fmtDate(j.closesAt) + '</div></div><div style="white-space:pre-wrap">' + UI.esc(j.description) + '</div><a href="apply-job.html?id=' + j.id + '" class="btn btn-primary mt-4">Apply now</a> <a href="search-jobs.html" class="btn btn-light mt-4">Back</a></div></div>';
    });
  },

  "apply-job"() {
    Shell.run("Apply for Job", async c => {
      const [j, p] = await Promise.all([API.get("/jobs/" + encodeURIComponent(UI.param("id"))), API.get("/candidate/profile")]);
      c.innerHTML = '<div class="card" style="max-width:680px"><div class="card-body"><h5>' + UI.esc(j.title) + '</h5><div class="text-muted mb-3">' + UI.esc(j.companyName) + '</div>' +
        (p.hasResume ? '<div class="alert alert-success py-2"><i class="bi bi-file-earmark-check"></i> Your resume <b>' + UI.esc(p.resumeName) + '</b> will be visible to the recruiter.</div>' : '<div class="alert alert-warning py-2">You have not uploaded a resume. <a href="resume.html">Upload one</a> to improve your chances.</div>') +
        '<form id="f"><label class="form-label">Cover note (optional)</label><textarea name="coverNote" class="form-control" rows="5" maxlength="1000"></textarea><button class="btn btn-primary mt-3">Submit application</button></form></div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async e => { e.preventDefault();
        try { await UI.busy(f.querySelector("button"), () => API.post("/applications/" + j.id, { coverNote: f.coverNote.value })); UI.toast("Application submitted."); setTimeout(() => location.href = "my-applications.html", 1000); } catch (err) { UI.showFieldErrors(f, err); } };
    });
  },

  "my-applications"() {
    Shell.run("My Applications", async c => {
      const list = await API.get("/candidate/applications");
      c.innerHTML = '<div class="card"><div class="table-responsive"><table class="table align-middle mb-0"><thead><tr><th>Job</th><th>Company</th><th>Status</th><th>Applied</th><th>Interview</th></tr></thead><tbody>' + (appRows(list) || '<tr><td colspan="5">' + UI.empty("No applications yet.", "bi-briefcase") + '</td></tr>') + '</tbody></table></div></div>';
    });
  },
  notifications: () => SharedPages.notifications(),
  "change-password": () => SharedPages.changePassword()
};
CandidatePages["edit-profile"] = CandidatePages.profile;
CandidatePages["application-details"] = CandidatePages["my-applications"];
(CandidatePages[document.body.dataset.page] || (() => {}))();
