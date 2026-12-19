/* admin.js - every administrator screen. The page is chosen by <body data-page="...">. */
const docLinks = (id, docs) => docs.length ? docs.map(d => '<button class="btn btn-sm btn-outline-secondary me-1 mb-1" data-doc="' + UI.esc(d.storedName) + '" data-rid="' + id + '"><i class="bi bi-file-earmark"></i> ' + UI.esc(d.originalName) + '</button>').join("") : '<span class="text-muted small">No documents uploaded</span>';
const bindDocs = c => c.querySelectorAll("[data-doc]").forEach(b => b.onclick = () => API.openFile("/admin/recruiters/" + b.dataset.rid + "/documents/" + encodeURIComponent(b.dataset.doc)));

function recruiterCard(r, withActions) {
  return '<div class="card mb-3"><div class="card-body"><div class="d-flex justify-content-between flex-wrap gap-2"><div><h5 class="mb-0">' + UI.esc(r.companyName) + '</h5><div class="text-muted small">Recruiter: ' + UI.esc(r.recruiterName) + ' (' + UI.esc(r.recruiterEmail) + ')</div></div>' + UI.statusBadge(r.verificationStatus) + '</div><hr class="my-2">' +
    '<div class="row small g-1"><div class="col-md-6"><b>Website:</b> ' + UI.esc(r.companyWebsite || "-") + '</div><div class="col-md-6"><b>Official email:</b> ' + UI.esc(r.officialEmail || "-") + '</div><div class="col-md-6"><b>Registration no.:</b> ' + UI.esc(r.registrationNumber || "-") +
    '</div><div class="col-md-6"><b>Registered:</b> ' + UI.fmtDate(r.createdAt) + '</div><div class="col-12"><b>About:</b> ' + UI.esc(r.about || "-") + '</div>' + (r.adminRemarks ? '<div class="col-12"><b>Remarks:</b> ' + UI.esc(r.adminRemarks) + '</div>' : '') + '</div>' +
    '<div class="mt-2"><b class="small">Documents:</b><div>' + docLinks(r.id, r.documents) + '</div></div>' +
    (withActions ? '<div class="mt-3 d-flex gap-2"><button class="btn btn-success btn-sm" data-approve="' + r.id + '"><i class="bi bi-check-lg"></i> Approve</button><button class="btn btn-danger btn-sm" data-reject="' + r.id + '"><i class="bi bi-x-lg"></i> Reject</button></div>' : '') + '</div></div>';
}
function bindDecisions(c, reload) {
  c.querySelectorAll("[data-approve]").forEach(b => b.onclick = async () => { if (await UI.confirm("Approve this company? The recruiter will be able to post jobs.", "Approve", "btn-success")) { try { await API.put("/admin/recruiters/" + b.dataset.approve + "/approve", {}); UI.toast("Recruiter approved."); reload(); } catch (e) { UI.toast(e.message, "danger"); } } });
  c.querySelectorAll("[data-reject]").forEach(b => b.onclick = async () => { const why = await UI.prompt("Reject recruiter", "Reason for rejection (shown to the recruiter)"); if (why) { try { await API.put("/admin/recruiters/" + b.dataset.reject + "/reject", { remarks: why }); UI.toast("Recruiter rejected."); reload(); } catch (e) { UI.toast(e.message, "danger"); } } });
  bindDocs(c);
}
function jobsTable(list, withActions) {
  return '<div class="card"><div class="table-responsive"><table class="table align-middle mb-0"><thead><tr><th>Title</th><th>Company</th><th>Location</th><th>Status</th><th>Applicants</th><th>Posted</th>' + (withActions ? '<th></th>' : '') + '</tr></thead><tbody>' +
    (list.map(j => '<tr><td><a href="#" data-view="' + j.id + '">' + UI.esc(j.title) + '</a></td><td>' + UI.esc(j.companyName) + (j.companyVerified ? ' <i class="bi bi-patch-check text-success"></i>' : '') + '</td><td>' + UI.esc(j.location) + '</td><td>' + UI.statusBadge(j.status) + '</td><td>' + j.applicantCount + '</td><td>' + UI.fmtDate(j.createdAt) + '</td>' +
      (withActions ? '<td class="text-nowrap"><button class="btn btn-sm btn-success" data-japprove="' + j.id + '">Approve</button> <button class="btn btn-sm btn-danger" data-jreject="' + j.id + '">Reject</button></td>' : '') + '</tr>').join("") || '<tr><td colspan="7">' + UI.empty("No jobs.", "bi-card-list") + '</td></tr>') + '</tbody></table></div></div>';
}
function bindJobs(c, list, reload) {
  c.querySelectorAll("[data-view]").forEach(a => a.onclick = e => { e.preventDefault(); const j = list.find(x => x.id == a.dataset.view);
    const m = document.createElement("div"); m.className = "modal fade"; m.innerHTML = '<div class="modal-dialog modal-lg"><div class="modal-content"><div class="modal-header"><h5 class="modal-title">' + UI.esc(j.title) + '</h5><button class="btn-close" data-bs-dismiss="modal"></button></div><div class="modal-body"><div class="small text-muted mb-2">' +
      UI.esc(j.companyName) + ' &middot; ' + UI.esc(j.location) + ' &middot; ' + UI.esc(j.salaryRange || "no salary stated") + '</div><div style="white-space:pre-wrap">' + UI.esc(j.description) + '</div></div></div></div>';
    document.body.appendChild(m); const bm = new bootstrap.Modal(m); m.addEventListener("hidden.bs.modal", () => m.remove()); bm.show(); });
  c.querySelectorAll("[data-japprove]").forEach(b => b.onclick = async () => { if (await UI.confirm("Approve this job posting?", "Approve", "btn-success")) { try { await API.put("/admin/jobs/" + b.dataset.japprove + "/approve", {}); UI.toast("Job approved."); reload(); } catch (e) { UI.toast(e.message, "danger"); } } });
  c.querySelectorAll("[data-jreject]").forEach(b => b.onclick = async () => { const why = await UI.prompt("Reject job", "Reason for rejection"); if (why) { try { await API.put("/admin/jobs/" + b.dataset.jreject + "/reject", { remarks: why }); UI.toast("Job rejected."); reload(); } catch (e) { UI.toast(e.message, "danger"); } } });
}
function usersTable(list) {
  return '<div class="card"><div class="table-responsive"><table class="table align-middle mb-0"><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Joined</th><th></th></tr></thead><tbody>' +
    (list.map(u => '<tr><td>' + UI.esc(u.fullName) + '</td><td>' + UI.esc(u.email) + '</td><td>' + UI.esc(UI.nice(u.role)) + '</td><td>' + UI.statusBadge(u.enabled ? "ACTIVE" : "SUSPENDED") + '</td><td>' + UI.fmtDate(u.createdAt) + '</td><td>' +
      (u.role === "ADMIN" ? "" : u.enabled ? '<button class="btn btn-sm btn-outline-danger" data-susp="' + u.id + '">Suspend</button>' : '<button class="btn btn-sm btn-outline-success" data-act="' + u.id + '">Activate</button>') + '</td></tr>').join("") || '<tr><td colspan="6">' + UI.empty("No users.", "bi-people") + '</td></tr>') + '</tbody></table></div></div>';
}
function bindUsers(c, reload) {
  c.querySelectorAll("[data-susp]").forEach(b => b.onclick = async () => { if (await UI.confirm("Suspend this account? The user will be unable to log in.", "Suspend", "btn-danger")) { try { await API.put("/admin/users/" + b.dataset.susp + "/suspend", {}); UI.toast("Account suspended."); reload(); } catch (e) { UI.toast(e.message, "danger"); } } });
  c.querySelectorAll("[data-act]").forEach(b => b.onclick = async () => { try { await API.put("/admin/users/" + b.dataset.act + "/activate", {}); UI.toast("Account activated."); reload(); } catch (e) { UI.toast(e.message, "danger"); } });
}
const chart = (el, type, labels, data, colors) => new Chart(el, { type, data: { labels, datasets: [{ data, backgroundColor: colors || ["#2563eb", "#16a34a", "#d97706", "#dc2626", "#7c3aed", "#0891b2", "#64748b", "#db2777"] }] }, options: { maintainAspectRatio: false, plugins: { legend: { display: type !== "bar" } }, scales: type === "bar" ? { y: { beginAtZero: true, ticks: { precision: 0 } } } : {} } });

const AdminPages = {
  dashboard() {
    Shell.run("Admin Dashboard", async c => {
      const d = await API.get("/admin/dashboard");
      c.innerHTML = '<div class="row g-3 mb-3">' + Shell.statCard("bi-people", "primary", d.totalUsers, "Total users") + Shell.statCard("bi-person", "info", d.totalCandidates, "Candidates") + Shell.statCard("bi-building", "secondary", d.totalRecruiters, "Recruiters") + Shell.statCard("bi-patch-check", "success", d.verifiedRecruiters, "Verified recruiters") +
        Shell.statCard("bi-hourglass-split", "warning", d.pendingRecruiters, "Pending recruiters") + Shell.statCard("bi-card-list", "primary", d.totalJobs, "Job adverts") + Shell.statCard("bi-check2-square", "warning", d.pendingJobApprovals, "Pending job approvals") + Shell.statCard("bi-shield-check", "info", d.totalVerifications, "Verification requests") +
        Shell.statCard("bi-x-octagon", "danger", d.highRiskVerifications, "High-risk results") + Shell.statCard("bi-flag", "danger", d.openJobReports, "Open suspicious reports") + '</div>' +
        '<div class="card"><div class="card-header">Recent activity</div><div class="table-responsive"><table class="table table-sm mb-0"><thead><tr><th>When</th><th>User</th><th>Action</th><th>Details</th></tr></thead><tbody>' +
        (d.recentActivity.map(a => '<tr><td>' + UI.fmtDateTime(a.createdAt) + '</td><td>' + UI.esc(a.userEmail || "-") + '</td><td>' + UI.esc(a.action) + '</td><td>' + UI.esc(a.details || "") + '</td></tr>').join("") || '<tr><td colspan="4">' + UI.empty("No activity yet.") + '</td></tr>') + '</tbody></table></div></div>';
    });
  },

  "recruiter-verification"() {
    Shell.run("Recruiter Verification Requests", async c => {
      const draw = async () => { const list = await API.get("/admin/recruiters/pending"); c.innerHTML = list.length ? list.map(r => recruiterCard(r, true)).join("") : UI.empty("No recruiters are waiting for review.", "bi-patch-check"); bindDecisions(c, draw); };
      await draw();
    });
  },

  "company-review"() {
    Shell.run("Company Document Review", async c => {
      const draw = async () => { const r = await API.get("/admin/recruiters/" + encodeURIComponent(UI.param("id"))); c.innerHTML = recruiterCard(r, true); bindDecisions(c, draw); };
      await draw();
    });
  },

  recruiters() {
    Shell.run("Manage Recruiters", async c => {
      const draw = async () => {
        const st = c.querySelector("#st") ? c.querySelector("#st").value : "";
        const list = await API.get("/admin/recruiters" + (st ? "?status=" + st : ""));
        c.innerHTML = '<div class="mb-3" style="max-width:240px"><select id="st" class="form-select"><option value="">All statuses</option><option>PENDING</option><option>APPROVED</option><option>REJECTED</option></select></div>' + (list.map(r => recruiterCard(r, r.verificationStatus === "PENDING")).join("") || UI.empty("No recruiters.", "bi-building"));
        c.querySelector("#st").value = st; c.querySelector("#st").onchange = draw; bindDecisions(c, draw);
      };
      await draw();
    });
  },

  "job-approvals"() {
    Shell.run("Pending Job Approvals", async c => { const draw = async () => { const l = await API.get("/admin/jobs?status=PENDING_APPROVAL"); c.innerHTML = jobsTable(l, true); bindJobs(c, l, draw); }; await draw(); });
  },

  "manage-jobs"() {
    Shell.run("Manage Job Postings", async c => {
      const draw = async () => {
        const st = c.querySelector("#st") ? c.querySelector("#st").value : ""; const l = await API.get("/admin/jobs" + (st ? "?status=" + st : ""));
        c.innerHTML = '<div class="mb-3" style="max-width:240px"><select id="st" class="form-select"><option value="">All statuses</option><option>PENDING_APPROVAL</option><option>ACTIVE</option><option>REJECTED</option><option>CLOSED</option></select></div>' + jobsTable(l, false);
        c.querySelector("#st").value = st; c.querySelector("#st").onchange = draw; bindJobs(c, l, draw);
      };
      await draw();
    });
  },

  "job-reports"() {
    Shell.run("Suspicious Job Reports", async c => {
      const draw = async () => {
        const st = c.querySelector("#st") ? c.querySelector("#st").value : ""; const l = await API.get("/admin/reports" + (st ? "?status=" + st : ""));
        c.innerHTML = '<div class="mb-3" style="max-width:240px"><select id="st" class="form-select"><option value="">All statuses</option><option>OPEN</option><option>UNDER_REVIEW</option><option>RESOLVED</option><option>DISMISSED</option></select></div><div class="card"><div class="table-responsive"><table class="table align-middle mb-0"><thead><tr><th>Job</th><th>Company</th><th>Reported by</th><th>Risk</th><th>Status</th><th>Date</th><th></th></tr></thead><tbody>' +
          (l.map(r => '<tr><td>' + UI.esc(r.jobTitle) + '</td><td>' + UI.esc(r.companyName) + '</td><td>' + UI.esc(r.reportedByEmail) + '</td><td>' + UI.riskBadge(r.latestRiskLevel) + '</td><td>' + UI.statusBadge(r.status) + '</td><td>' + UI.fmtDate(r.createdAt) + '</td><td><a class="btn btn-sm btn-outline-primary" href="report-investigation.html?id=' + r.id + '">Investigate</a></td></tr>').join("") || '<tr><td colspan="7">' + UI.empty("No reports.", "bi-flag") + '</td></tr>') + '</tbody></table></div></div>';
        c.querySelector("#st").value = st; c.querySelector("#st").onchange = draw;
      };
      await draw();
    });
  },

  "report-investigation"() {
    Shell.run("Report Investigation", async c => {
      const id = encodeURIComponent(UI.param("id"));
      const [r, e] = await Promise.all([API.get("/admin/reports/" + id), API.get("/admin/reports/" + id + "/verification")]);
      const lr = e.latestReport;
      c.innerHTML = '<div class="row g-3"><div class="col-lg-7"><div class="card mb-3"><div class="card-header">Complaint</div><div class="card-body"><div class="small text-muted mb-2">Reported by ' + UI.esc(r.reportedByName) + ' (' + UI.esc(r.reportedByEmail) + ') on ' + UI.fmtDateTime(r.createdAt) + '</div><div style="white-space:pre-wrap">' + UI.esc(r.reason) + '</div></div></div>' +
        '<div class="card"><div class="card-header">Reported advert</div><div class="card-body small"><div><b>' + UI.esc(e.jobTitle) + '</b> at ' + UI.esc(e.companyName) + '</div><div>Source: ' + UI.esc(UI.nice(e.jobSource)) + ' | Location: ' + UI.esc(e.location || "-") + ' | Salary: ' + UI.esc(e.salary || "-") + '</div><div>Recruiter email: ' + UI.esc(e.recruiterEmail || "-") + '</div><div>URL: ' + UI.esc(e.jobUrl || "-") + '</div><div>Fee requested: ' + (e.feeRequested ? "Yes - " + UI.esc(e.feeDetails || "") : "No") + '</div>' +
        '<div class="mt-2" style="white-space:pre-wrap">' + UI.esc(e.description || "") + '</div></div></div></div><div class="col-lg-5"><div class="card mb-3"><div class="card-header">Latest verification</div><div class="card-body">' + (lr ? '<div>' + UI.riskBadge(lr.riskLevel) + ' score <b>' + lr.riskScore + '</b>/100</div><ul class="small mt-2 mb-0">' + lr.indicators.map(i => '<li>' + UI.esc(i.title) + ' (+' + i.points + ')</li>').join("") + '</ul>' : "None") + '</div></div>' +
        '<div class="card"><div class="card-header">Decision</div><div class="card-body"><form id="f"><label class="form-label">Status</label><select name="status" class="form-select mb-3">' + ["OPEN", "UNDER_REVIEW", "RESOLVED", "DISMISSED"].map(s => '<option ' + (s === r.status ? "selected" : "") + '>' + s + '</option>').join("") +
        '</select><label class="form-label">Admin notes</label><textarea name="adminNotes" class="form-control mb-3" rows="4" maxlength="2000">' + UI.esc(r.adminNotes) + '</textarea><button class="btn btn-primary">Save decision</button></form></div></div></div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async ev => { ev.preventDefault(); try { await UI.busy(f.querySelector("button"), () => API.put("/admin/reports/" + id, { status: f.status.value, adminNotes: f.adminNotes.value })); UI.toast("Report updated."); } catch (err) { UI.showFieldErrors(f, err); } };
    });
  },

  "manage-users"() { Shell.run("Manage Users", async c => { const draw = async () => { const l = await API.get("/admin/users"); c.innerHTML = usersTable(l); bindUsers(c, draw); }; await draw(); }); },
  candidates() { Shell.run("Manage Candidates", async c => { const draw = async () => { const l = await API.get("/admin/users?role=CANDIDATE"); c.innerHTML = usersTable(l); bindUsers(c, draw); }; await draw(); }); },

  "verification-analytics"() {
    Shell.run("Verification Analytics", async c => {
      const [a, v] = await Promise.all([API.get("/admin/analytics"), API.get("/admin/verifications")]);
      c.innerHTML = '<div class="row g-3 mb-3"><div class="col-lg-4"><div class="card"><div class="card-header">Results by risk level</div><div class="card-body"><div class="chart-box"><canvas id="c1"></canvas></div></div></div></div><div class="col-lg-4"><div class="card"><div class="card-header">Submissions by source</div><div class="card-body"><div class="chart-box"><canvas id="c2"></canvas></div></div></div></div>' +
        '<div class="col-lg-4"><div class="card"><div class="card-header">Complaints by status</div><div class="card-body"><div class="chart-box"><canvas id="c3"></canvas></div></div></div></div></div>' +
        '<div class="card"><div class="card-header">Latest verification results</div><div class="table-responsive"><table class="table table-sm mb-0"><thead><tr><th>Date</th><th>Candidate</th><th>Job</th><th>Company</th><th>Source</th><th>Score</th><th>Risk</th></tr></thead><tbody>' +
        (v.map(x => '<tr><td>' + UI.fmtDateTime(x.createdAt) + '</td><td>' + UI.esc(x.candidateEmail) + '</td><td>' + UI.esc(x.jobTitle) + '</td><td>' + UI.esc(x.companyName) + '</td><td>' + UI.esc(UI.nice(x.jobSource)) + '</td><td>' + x.riskScore + '</td><td>' + UI.riskBadge(x.riskLevel) + '</td></tr>').join("") || '<tr><td colspan="7">' + UI.empty("No verifications yet.") + '</td></tr>') + '</tbody></table></div></div>';
      chart(c.querySelector("#c1"), "doughnut", Object.keys(a.verificationByRisk), Object.values(a.verificationByRisk), ["#16a34a", "#d97706", "#dc2626"]);
      chart(c.querySelector("#c2"), "bar", Object.keys(a.externalJobsBySource).map(UI.nice), Object.values(a.externalJobsBySource));
      chart(c.querySelector("#c3"), "doughnut", Object.keys(a.reportsByStatus).map(UI.nice), Object.values(a.reportsByStatus));
    });
  },

  "application-analytics"() {
    Shell.run("Application Analytics", async c => {
      const a = await API.get("/admin/analytics");
      c.innerHTML = '<div class="row g-3"><div class="col-lg-6"><div class="card"><div class="card-header">Applications by status</div><div class="card-body"><div class="chart-box"><canvas id="c1"></canvas></div></div></div></div><div class="col-lg-3"><div class="card"><div class="card-header">Jobs by status</div><div class="card-body"><div class="chart-box"><canvas id="c2"></canvas></div></div></div></div>' +
        '<div class="col-lg-3"><div class="card"><div class="card-header">Recruiters by status</div><div class="card-body"><div class="chart-box"><canvas id="c3"></canvas></div></div></div></div></div>';
      chart(c.querySelector("#c1"), "bar", Object.keys(a.applicationsByStatus).map(UI.nice), Object.values(a.applicationsByStatus));
      chart(c.querySelector("#c2"), "doughnut", Object.keys(a.jobsByStatus).map(UI.nice), Object.values(a.jobsByStatus));
      chart(c.querySelector("#c3"), "doughnut", Object.keys(a.recruitersByStatus).map(UI.nice), Object.values(a.recruitersByStatus), ["#d97706", "#16a34a", "#dc2626"]);
    });
  },

  "audit-logs"() {
    Shell.run("Audit Logs", async c => {
      const l = await API.get("/admin/audit-logs");
      c.innerHTML = '<div class="card"><div class="card-body"><input id="q" class="form-control mb-3" placeholder="Filter by user, action or details"><div class="table-responsive"><table class="table table-sm align-middle"><thead><tr><th>When</th><th>User</th><th>Action</th><th>Entity</th><th>Details</th><th>IP</th></tr></thead><tbody id="b"></tbody></table></div></div></div>';
      const draw = () => { const q = c.querySelector("#q").value.toLowerCase(); c.querySelector("#b").innerHTML = l.filter(a => (a.userEmail + " " + a.action + " " + a.details).toLowerCase().includes(q)).map(a => '<tr><td class="text-nowrap">' + UI.fmtDateTime(a.createdAt) + '</td><td>' + UI.esc(a.userEmail || "-") + '</td><td>' + UI.esc(a.action) + '</td><td>' + UI.esc((a.entityType || "") + (a.entityId ? " #" + a.entityId : "")) + '</td><td>' + UI.esc(a.details || "") + '</td><td>' + UI.esc(a.ipAddress || "") + '</td></tr>').join("") || '<tr><td colspan="6">' + UI.empty("No entries.") + '</td></tr>'; };
      c.querySelector("#q").oninput = draw; draw();
    });
  },
  "change-password": () => SharedPages.changePassword()
};
AdminPages["recruiter-details"] = AdminPages["company-review"];
(AdminPages[document.body.dataset.page] || (() => {}))();
