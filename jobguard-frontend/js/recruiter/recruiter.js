/* recruiter.js - every recruiter screen. The page is chosen by <body data-page="...">. */
const verifyBanner = c => {
  const map = { APPROVED: ["success", "Your company is verified. You can post jobs."], PENDING: ["warning", "Your company is awaiting administrator review. You cannot post jobs yet."], REJECTED: ["danger", "Your company verification was rejected."] };
  const m = map[c.verificationStatus];
  return '<div class="alert alert-' + m[0] + '"><b>' + UI.esc(UI.nice(c.verificationStatus)) + ':</b> ' + m[1] + (c.adminRemarks ? '<div class="mt-1 small">Admin remarks: ' + UI.esc(c.adminRemarks) + '</div>' : '') + '</div>';
};
const jobForm = j => '<form id="f" novalidate><div class="row g-3"><div class="col-md-8"><label class="form-label">Job title *</label><input name="title" class="form-control" required maxlength="150" value="' + UI.esc(j && j.title) + '"></div>' +
  '<div class="col-md-4"><label class="form-label">Job type</label><select name="jobType" class="form-select">' + ["Full-time", "Part-time", "Contract", "Internship", "Remote"].map(t => '<option ' + (j && j.jobType === t ? "selected" : "") + '>' + t + '</option>').join("") + '</select></div>' +
  '<div class="col-md-5"><label class="form-label">Location *</label><input name="location" class="form-control" required maxlength="100" value="' + UI.esc(j && j.location) + '"></div>' +
  '<div class="col-md-4"><label class="form-label">Salary range</label><input name="salaryRange" class="form-control" maxlength="60" value="' + UI.esc(j && j.salaryRange) + '"></div>' +
  '<div class="col-md-3"><label class="form-label">Apply before</label><input name="closesAt" type="date" class="form-control" value="' + UI.esc(j && j.closesAt) + '"></div>' +
  '<div class="col-12"><label class="form-label">Description * (30+ characters)</label><textarea name="description" class="form-control" rows="8" required minlength="30" maxlength="5000">' + UI.esc(j && j.description) + '</textarea></div></div>' +
  '<div class="form-text mt-2">Genuine jobs never ask candidates for money. New and edited jobs are reviewed by an administrator before going live.</div><button class="btn btn-primary mt-3">' + (j ? "Save changes" : "Submit for approval") + '</button></form>';
const jobBody = f => ({ title: f.title.value, jobType: f.jobType.value, location: f.location.value, salaryRange: f.salaryRange.value, closesAt: f.closesAt.value || null, description: f.description.value });

const RecruiterPages = {
  dashboard() {
    Shell.run("Recruiter Dashboard", async c => {
      const d = await API.get("/recruiter/dashboard");
      const banner = verifyBanner({ verificationStatus: d.verificationStatus });
      c.innerHTML = banner + '<div class="row g-3 mb-3">' + Shell.statCard("bi-card-list", "primary", d.totalJobs, "Total jobs") + Shell.statCard("bi-broadcast", "success", d.activeJobs, "Active jobs") +
        Shell.statCard("bi-hourglass-split", "warning", d.pendingJobs, "Pending approval") + Shell.statCard("bi-people", "info", d.totalApplications, "Applications") + Shell.statCard("bi-star", "success", d.shortlisted, "Shortlisted") + '</div>' +
        '<div class="card"><div class="card-header">Recent applications for ' + UI.esc(d.companyName) + '</div><div class="table-responsive"><table class="table mb-0"><thead><tr><th>Candidate</th><th>Job</th><th>Status</th><th>Applied</th><th></th></tr></thead><tbody>' +
        (d.recentApplications.map(a => '<tr><td>' + UI.esc(a.candidateName) + '</td><td>' + UI.esc(a.jobTitle) + '</td><td>' + UI.statusBadge(a.status) + '</td><td>' + UI.fmtDate(a.appliedAt) + '</td><td><a href="candidate-details.html?id=' + a.id + '">Review</a></td></tr>').join("") ||
          '<tr><td colspan="5">' + UI.empty("No applications yet.", "bi-people") + '</td></tr>') + '</tbody></table></div></div>';
    });
  },

  "company-profile"() {
    Shell.run("Company Profile", async c => {
      const p = await API.get("/recruiter/company");
      c.innerHTML = verifyBanner(p) + '<div class="card" style="max-width:760px"><div class="card-body"><form id="f" novalidate><div class="row g-3">' +
        '<div class="col-md-6"><label class="form-label">Company name *</label><input name="companyName" class="form-control" required maxlength="150" value="' + UI.esc(p.companyName) + '"></div>' +
        '<div class="col-md-6"><label class="form-label">Website</label><input name="companyWebsite" class="form-control" maxlength="200" value="' + UI.esc(p.companyWebsite) + '"></div>' +
        '<div class="col-md-6"><label class="form-label">Official company email</label><input name="officialEmail" type="email" class="form-control" maxlength="150" value="' + UI.esc(p.officialEmail) + '"></div>' +
        '<div class="col-md-6"><label class="form-label">Registration number (CIN/GST)</label><input name="registrationNumber" class="form-control" maxlength="60" value="' + UI.esc(p.registrationNumber) + '"></div>' +
        '<div class="col-12"><label class="form-label">About the company</label><textarea name="about" class="form-control" rows="4" maxlength="1000">' + UI.esc(p.about) + '</textarea></div></div>' +
        '<div class="alert alert-info small mt-3 mb-0">Changing the company name or official email after review sends your company back for re-verification.</div><button class="btn btn-primary mt-3">Save</button></form></div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async e => { e.preventDefault();
        try { await UI.busy(f.querySelector("button"), () => API.put("/recruiter/company", { companyName: f.companyName.value, companyWebsite: f.companyWebsite.value, officialEmail: f.officialEmail.value, registrationNumber: f.registrationNumber.value, about: f.about.value }));
          UI.toast("Company details saved."); RecruiterPages["company-profile"](); } catch (err) { UI.showFieldErrors(f, err); } };
    });
  },

  "company-verification"() {
    Shell.run("Company Verification", async c => {
      const draw = async () => {
        const p = await API.get("/recruiter/company");
        c.innerHTML = verifyBanner(p) + '<div class="card"><div class="card-header">Verification documents</div><div class="card-body"><p class="text-muted small">Upload proof such as a registration certificate, GST certificate or an official letter (PDF, PNG or JPG, max 5 MB, up to 5 files). An administrator reviews them manually.</p>' +
          '<ul class="list-group mb-3">' + (p.documents.map(d => '<li class="list-group-item d-flex justify-content-between align-items-center">' + UI.esc(d.originalName) + '<button class="btn btn-sm btn-outline-danger" data-del="' + UI.esc(d.storedName) + '"><i class="bi bi-trash"></i></button></li>').join("") || '<li class="list-group-item text-muted">No documents uploaded.</li>') + '</ul>' +
          '<div class="input-group"><input type="file" id="file" class="form-control" accept=".pdf,.png,.jpg,.jpeg"><button class="btn btn-primary" id="up">Upload</button></div></div></div>';
        c.querySelector("#up").onclick = async e => { const file = c.querySelector("#file").files[0]; if (!file) { UI.toast("Choose a file first.", "warning"); return; }
          try { await UI.busy(e.currentTarget, () => API.upload("/recruiter/company/documents", file)); UI.toast("Document uploaded."); draw(); } catch (err) { UI.toast(err.message, "danger"); } };
        c.querySelectorAll("[data-del]").forEach(b => b.onclick = async () => { if (await UI.confirm("Delete this document?", "Delete", "btn-danger")) { try { await API.del("/recruiter/company/documents/" + encodeURIComponent(b.dataset.del)); draw(); } catch (err) { UI.toast(err.message, "danger"); } } });
      };
      await draw();
    });
  },

  profile() { RecruiterPages["company-profile"](); },

  "post-job"() {
    Shell.run("Post a New Job", async c => {
      const p = await API.get("/recruiter/company");
      if (p.verificationStatus !== "APPROVED") { c.innerHTML = verifyBanner(p) + '<a href="company-verification.html" class="btn btn-primary">Go to verification</a>'; return; }
      c.innerHTML = '<div class="card" style="max-width:860px"><div class="card-body">' + jobForm(null) + '</div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async e => { e.preventDefault(); if (!f.checkValidity()) { f.classList.add("was-validated"); return; }
        try { await UI.busy(f.querySelector("button"), () => API.post("/recruiter/jobs", jobBody(f))); UI.toast("Job submitted for approval."); setTimeout(() => location.href = "manage-jobs.html", 900); } catch (err) { UI.showFieldErrors(f, err); } };
    });
  },

  "manage-jobs"() {
    Shell.run("Manage Jobs", async c => {
      const draw = async () => {
        const list = await API.get("/recruiter/jobs");
        c.innerHTML = '<div class="d-flex justify-content-end mb-3"><a href="post-job.html" class="btn btn-primary"><i class="bi bi-plus-circle"></i> Post a job</a></div><div class="card"><div class="table-responsive"><table class="table align-middle mb-0"><thead><tr><th>Title</th><th>Location</th><th>Status</th><th>Applicants</th><th>Posted</th><th></th></tr></thead><tbody>' +
          (list.map(j => '<tr><td>' + UI.esc(j.title) + (j.adminRemarks ? '<div class="small text-danger">' + UI.esc(j.adminRemarks) + '</div>' : '') + '</td><td>' + UI.esc(j.location) + '</td><td>' + UI.statusBadge(j.status) + '</td><td>' + j.applicantCount + '</td><td>' + UI.fmtDate(j.createdAt) +
            '</td><td class="text-nowrap">' + (j.applicantCount ? '<a class="btn btn-sm btn-outline-secondary" href="applications.html?jobId=' + j.id + '">Applicants</a> ' : '') + (j.status !== "CLOSED" ? '<a class="btn btn-sm btn-outline-primary" href="edit-job.html?id=' + j.id + '">Edit</a> <button class="btn btn-sm btn-outline-warning" data-close="' + j.id + '">Close</button> ' : '') +
            '<button class="btn btn-sm btn-outline-danger" data-del="' + j.id + '"><i class="bi bi-trash"></i></button></td></tr>').join("") || '<tr><td colspan="6">' + UI.empty("You have not posted any jobs.", "bi-card-list") + '</td></tr>') + '</tbody></table></div></div>';
        c.querySelectorAll("[data-close]").forEach(b => b.onclick = async () => { if (await UI.confirm("Close this job? It will stop accepting applications.", "Close job", "btn-warning")) { try { await API.put("/recruiter/jobs/" + b.dataset.close + "/close"); draw(); } catch (e) { UI.toast(e.message, "danger"); } } });
        c.querySelectorAll("[data-del]").forEach(b => b.onclick = async () => { if (await UI.confirm("Delete this job permanently?", "Delete", "btn-danger")) { try { await API.del("/recruiter/jobs/" + b.dataset.del); draw(); } catch (e) { UI.toast(e.message, "danger"); } } });
      };
      await draw();
    });
  },

  "edit-job"() {
    Shell.run("Edit Job", async c => {
      const j = await API.get("/recruiter/jobs/" + encodeURIComponent(UI.param("id")));
      c.innerHTML = '<div class="alert alert-warning">Saving changes sends the job back for administrator approval.</div><div class="card" style="max-width:860px"><div class="card-body">' + jobForm(j) + '</div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async e => { e.preventDefault(); if (!f.checkValidity()) { f.classList.add("was-validated"); return; }
        try { await UI.busy(f.querySelector("button"), () => API.put("/recruiter/jobs/" + j.id, jobBody(f))); UI.toast("Job updated and sent for approval."); setTimeout(() => location.href = "manage-jobs.html", 900); } catch (err) { UI.showFieldErrors(f, err); } };
    });
  },

  applications() {
    Shell.run("Applications", async c => {
      const jobId = UI.param("jobId");
      const list = await API.get("/recruiter/applications" + (jobId ? "?jobId=" + encodeURIComponent(jobId) : ""));
      const opts = ["APPLIED", "UNDER_REVIEW", "SHORTLISTED", "REJECTED", "HIRED"];
      c.innerHTML = '<div class="card"><div class="table-responsive"><table class="table align-middle mb-0"><thead><tr><th>Candidate</th><th>Job</th><th>Applied</th><th>Status</th><th></th></tr></thead><tbody>' +
        (list.map(a => '<tr><td>' + UI.esc(a.candidateName) + '<div class="small text-muted">' + UI.esc(a.candidateEmail) + '</div></td><td>' + UI.esc(a.jobTitle) + '</td><td>' + UI.fmtDate(a.appliedAt) + '</td><td>' +
          (a.status === "INTERVIEW_SCHEDULED" ? UI.statusBadge(a.status) : '<select class="form-select form-select-sm" data-id="' + a.id + '" style="min-width:150px">' + opts.map(o => '<option value="' + o + '" ' + (o === a.status ? "selected" : "") + '>' + UI.nice(o) + '</option>').join("") + '</select>') +
          '</td><td class="text-nowrap"><a class="btn btn-sm btn-outline-primary" href="candidate-details.html?id=' + a.id + '">Profile</a> <a class="btn btn-sm btn-outline-secondary" href="interview-scheduling.html?id=' + a.id + '">Interview</a></td></tr>').join("") ||
          '<tr><td colspan="5">' + UI.empty("No applications.", "bi-people") + '</td></tr>') + '</tbody></table></div></div>';
      c.querySelectorAll("select[data-id]").forEach(s => s.onchange = async () => { try { await API.put("/recruiter/applications/" + s.dataset.id + "/status", { status: s.value }); UI.toast("Status updated."); } catch (e) { UI.toast(e.message, "danger"); } });
    });
  },

  "candidate-details"() {
    Shell.run("Candidate Details", async c => {
      const a = await API.get("/recruiter/applications/" + encodeURIComponent(UI.param("id")));
      c.innerHTML = '<div class="card" style="max-width:780px"><div class="card-body"><h5>' + UI.esc(a.candidateName) + '</h5><div class="text-muted mb-3">Applied for <b>' + UI.esc(a.jobTitle) + '</b> ' + UI.statusBadge(a.status) + '</div><div class="row g-2 small">' +
        '<div class="col-sm-6"><b>Email:</b> ' + UI.esc(a.candidateEmail) + '</div><div class="col-sm-6"><b>Phone:</b> ' + UI.esc(a.candidatePhone || "-") + '</div><div class="col-sm-6"><b>Location:</b> ' + UI.esc(a.candidateLocation || "-") +
        '</div><div class="col-sm-6"><b>Experience:</b> ' + UI.esc(a.candidateExperienceYears ?? "-") + ' years</div><div class="col-12"><b>Education:</b> ' + UI.esc(a.candidateEducation || "-") + '</div><div class="col-12"><b>Skills:</b> ' + UI.esc(a.candidateSkills || "-") +
        '</div><div class="col-12"><b>Cover note:</b><div style="white-space:pre-wrap">' + UI.esc(a.coverNote || "-") + '</div></div>' + (a.interviewAt ? '<div class="col-12"><b>Interview:</b> ' + UI.fmtDateTime(a.interviewAt) + '</div>' : '') + '</div><div class="mt-3 d-flex gap-2">' +
        (a.hasResume ? '<button class="btn btn-primary" id="cv"><i class="bi bi-download"></i> Download resume</button>' : '<span class="text-muted">No resume uploaded</span>') + '<a class="btn btn-outline-secondary" href="interview-scheduling.html?id=' + a.id + '">Schedule interview</a><a class="btn btn-light" href="applications.html">Back</a></div></div></div>';
      const cv = c.querySelector("#cv"); if (cv) cv.onclick = () => API.openFile("/recruiter/applications/" + a.id + "/resume");
    });
  },

  "interview-scheduling"() {
    Shell.run("Interview Scheduling", async c => {
      const a = await API.get("/recruiter/applications/" + encodeURIComponent(UI.param("id")));
      c.innerHTML = '<div class="card" style="max-width:560px"><div class="card-body"><p>Candidate: <b>' + UI.esc(a.candidateName) + '</b><br>Job: <b>' + UI.esc(a.jobTitle) + '</b></p><form id="f" novalidate><label class="form-label">Date and time *</label><input type="datetime-local" name="interviewAt" class="form-control mb-3" required>' +
        '<label class="form-label">Notes / meeting link</label><textarea name="notes" class="form-control mb-3" rows="3" maxlength="500"></textarea><button class="btn btn-primary">Schedule and notify candidate</button></form></div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async e => { e.preventDefault(); if (!f.interviewAt.value) { UI.toast("Choose a date and time.", "warning"); return; }
        try { await UI.busy(f.querySelector("button"), () => API.put("/recruiter/applications/" + a.id + "/interview", { interviewAt: f.interviewAt.value, notes: f.notes.value })); UI.toast("Interview scheduled."); setTimeout(() => location.href = "applications.html", 900); } catch (err) { UI.showFieldErrors(f, err); } };
    });
  },
  notifications: () => SharedPages.notifications(),
  "change-password": () => SharedPages.changePassword()
};
RecruiterPages["verification-status"] = RecruiterPages["company-verification"];
RecruiterPages["job-details"] = RecruiterPages["edit-job"];
(RecruiterPages[document.body.dataset.page] || (() => {}))();
