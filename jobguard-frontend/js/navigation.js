/* navigation.js - builds the dashboard shell (sidebar + top bar) and pages shared by all roles. */
const MENUS = {
  candidate: [
    ["dashboard", "bi-speedometer2", "Dashboard"], ["verify-job", "bi-shield-check", "Verify a Job"],
    ["verification-history", "bi-clock-history", "Verification History"], ["search-jobs", "bi-search", "Search Jobs"],
    ["my-applications", "bi-briefcase", "My Applications"], ["profile", "bi-person", "My Profile"],
    ["resume", "bi-file-earmark-person", "Resume"], ["notifications", "bi-bell", "Notifications"], ["change-password", "bi-key", "Change Password"]],
  recruiter: [
    ["dashboard", "bi-speedometer2", "Dashboard"], ["company-profile", "bi-building", "Company Profile"],
    ["company-verification", "bi-patch-check", "Verification"], ["post-job", "bi-plus-circle", "Post a Job"],
    ["manage-jobs", "bi-card-list", "Manage Jobs"], ["applications", "bi-people", "Applications"],
    ["notifications", "bi-bell", "Notifications"], ["change-password", "bi-key", "Change Password"]],
  admin: [
    ["dashboard", "bi-speedometer2", "Dashboard"], ["recruiter-verification", "bi-patch-check", "Recruiter Verification"],
    ["job-approvals", "bi-check2-square", "Job Approvals"], ["manage-jobs", "bi-card-list", "All Jobs"],
    ["job-reports", "bi-flag", "Suspicious Reports"], ["manage-users", "bi-people", "Users"],
    ["candidates", "bi-person-lines-fill", "Candidates"], ["recruiters", "bi-building", "Recruiters"],
    ["verification-analytics", "bi-bar-chart", "Verification Analytics"], ["application-analytics", "bi-graph-up", "Application Analytics"],
    ["audit-logs", "bi-journal-text", "Audit Logs"], ["change-password", "bi-key", "Change Password"]]
};
const ALIASES = { "edit-profile": "profile", "verification-result": "verify-job", "verification-details": "verification-history",
  "report-job": "verification-history", "job-details": "search-jobs", "apply-job": "search-jobs", "verification-status": "company-verification",
  "edit-job": "manage-jobs", "candidate-details": "applications", "interview-scheduling": "applications", "company-review": "recruiter-verification",
  "report-investigation": "job-reports" };

const Shell = {
  /** Builds the layout and returns the content element. */
  init(title) {
    const role = document.body.dataset.role, page = document.body.dataset.page;
    const user = Auth.require(role);
    if (!user) return null;
    const active = ALIASES[page] || page;
    const items = MENUS[role].map(([key, icon, label]) =>
      '<a class="nav-item ' + (key === active ? "active" : "") + '" href="' + key + '.html"><i class="bi ' + icon + '"></i>' + label +
      (key === "notifications" ? ' <span class="badge rounded-pill text-bg-danger d-none" id="notif-count"></span>' : "") + '</a>').join("");
    document.getElementById("app").innerHTML =
      '<div class="app"><aside class="sidebar" id="sidebar"><a class="brand" href="dashboard.html"><img src="../../assets/logos/logo.svg" alt="">JobGuard</a>' +
      '<div class="role-tag">' + role + ' portal</div><nav>' + items + '</nav></aside>' +
      '<div class="main"><header class="topbar"><button class="btn btn-light d-lg-none" id="menu-btn"><i class="bi bi-list"></i></button>' +
      '<h1>' + UI.esc(title) + '</h1><div class="ms-auto dropdown"><button class="btn btn-light dropdown-toggle" data-bs-toggle="dropdown"><i class="bi bi-person-circle me-1"></i>' +
      UI.esc(user.fullName) + '</button><ul class="dropdown-menu dropdown-menu-end"><li><span class="dropdown-item-text small text-muted">' + UI.esc(user.email) +
      '</span></li><li><a class="dropdown-item" href="change-password.html">Change password</a></li><li><hr class="dropdown-divider"></li>' +
      '<li><a class="dropdown-item text-danger" href="#" id="logout">Logout</a></li></ul></div></header><main class="content" id="content"></main></div></div>';
    document.getElementById("menu-btn").onclick = () => document.getElementById("sidebar").classList.toggle("open");
    document.getElementById("logout").onclick = async e => { e.preventDefault(); if (await UI.confirm("Log out of JobGuard?", "Logout")) Auth.logout(); };
    if (role !== "admin") API.get("/notifications/unread-count").then(r => {
      const b = document.getElementById("notif-count"); if (b && r.unread > 0) { b.textContent = r.unread; b.classList.remove("d-none"); }
    }).catch(() => {});
    const c = document.getElementById("content"); c.innerHTML = UI.spinner(); return c;
  },
  /** Runs an async page renderer and shows a friendly error if it fails. */
  async run(title, render) {
    const c = Shell.init(title); if (!c) return;
    try { await render(c); } catch (e) { c.innerHTML = '<div class="alert alert-danger">' + UI.esc(e.message) + '</div>'; }
  },
  statCard(icon, color, value, label) {
    return '<div class="col-6 col-xl-3"><div class="card stat-card h-100"><div class="card-body d-flex align-items-center gap-3"><div class="icon bg-' + color +
      '-subtle text-' + color + '"><i class="bi ' + icon + '"></i></div><div><div class="value">' + UI.esc(value) + '</div><div class="label">' + UI.esc(label) + '</div></div></div></div></div>';
  }
};

/** Pages identical for candidate and recruiter (and admin for change-password). */
const SharedPages = {
  notifications() {
    Shell.run("Notifications", async c => {
      const draw = async () => {
        const list = await API.get("/notifications");
        c.innerHTML = '<div class="card"><div class="card-header d-flex justify-content-between align-items-center">Your notifications' +
          '<button class="btn btn-sm btn-outline-primary" id="read-all">Mark all as read</button></div><div class="list-group list-group-flush">' +
          (list.length ? list.map(n => '<div class="list-group-item d-flex justify-content-between align-items-start ' + (n.seen ? "" : "bg-primary-subtle") + '"><div>' +
            '<div>' + UI.esc(n.message) + '</div><small class="text-muted">' + UI.fmtDateTime(n.createdAt) + '</small></div>' +
            (n.seen ? "" : '<button class="btn btn-sm btn-light" data-read="' + n.id + '">Mark read</button>') + '</div>').join("") : UI.empty("No notifications yet.", "bi-bell")) +
          '</div></div>';
        c.querySelector("#read-all").onclick = async () => { await API.put("/notifications/read-all"); draw(); };
        c.querySelectorAll("[data-read]").forEach(b => b.onclick = async () => { await API.put("/notifications/" + b.dataset.read + "/read"); draw(); });
      };
      await draw();
    });
  },
  changePassword() {
    Shell.run("Change Password", c => {
      c.innerHTML = '<div class="card" style="max-width:520px"><div class="card-body"><form id="f" novalidate>' +
        '<div class="mb-3"><label class="form-label">Current password</label><input type="password" name="currentPassword" class="form-control" required></div>' +
        '<div class="mb-3"><label class="form-label">New password</label><input type="password" name="newPassword" class="form-control" required><div class="form-text">8-64 characters with at least one letter and one digit.</div></div>' +
        '<div class="mb-3"><label class="form-label">Confirm new password</label><input type="password" id="confirm" class="form-control" required></div>' +
        '<button class="btn btn-primary">Update password</button></form></div></div>';
      const f = c.querySelector("#f");
      f.onsubmit = async e => {
        e.preventDefault();
        if (f.newPassword.value !== f.confirm.value) { UI.toast("New passwords do not match.", "danger"); return; }
        try { await UI.busy(f.querySelector("button"), () => API.post("/auth/change-password", { currentPassword: f.currentPassword.value, newPassword: f.newPassword.value })); UI.toast("Password changed."); f.reset(); }
        catch (err) { UI.showFieldErrors(f, err); }
      };
    });
  }
};
