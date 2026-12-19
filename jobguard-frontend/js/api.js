/* api.js - one place for every HTTP call, token storage and small UI helpers. */
const API = (() => {
  const BASE = (window.JG_CONFIG && window.JG_CONFIG.API_BASE) || "http://localhost:8089/api";
  const TOKEN = "jg_token", USER = "jg_user";

  class ApiError extends Error {
    constructor(message, status, fields) { super(message); this.status = status; this.fields = fields || null; }
  }

  async function request(method, path, body, isForm) {
    const headers = {};
    const token = localStorage.getItem(TOKEN);
    if (token) headers["Authorization"] = "Bearer " + token;
    if (body !== undefined && !isForm) headers["Content-Type"] = "application/json";
    let res;
    try {
      res = await fetch(BASE + path, { method, headers, body: body === undefined ? undefined : (isForm ? body : JSON.stringify(body)) });
    } catch (e) {
      throw new ApiError("Cannot reach the server. Is the backend running at " + BASE + " ?", 0);
    }
    if (res.status === 204) return null;
    const type = res.headers.get("content-type") || "";
    const data = type.includes("json") ? await res.json() : null;
    if (!res.ok) {
      if (res.status === 401 && token && !path.startsWith("/auth/")) {
        localStorage.removeItem(TOKEN); localStorage.removeItem(USER);
        location.href = rootPath() + "pages/auth/login.html?expired=1";
      }
      throw new ApiError((data && data.message) || "Request failed (" + res.status + ")", res.status, data && data.fieldErrors);
    }
    return data;
  }

  /** Path prefix back to the frontend root, works from index.html and from pages/<group>/x.html */
  function rootPath() { return location.pathname.includes("/pages/") ? "../../" : ""; }

  async function openFile(path) {
    const res = await fetch(BASE + path, { headers: { Authorization: "Bearer " + localStorage.getItem(TOKEN) } });
    if (!res.ok) { UI.toast("Could not open the file.", "danger"); return; }
    const blob = await res.blob();
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    const cd = res.headers.get("content-disposition") || "";
    const m = /filename\*=UTF-8''([^;]+)/.exec(cd);
    a.download = m ? decodeURIComponent(m[1]) : "download";
    document.body.appendChild(a); a.click(); a.remove();
  }

  return {
    BASE, TOKEN, USER, rootPath, openFile, ApiError,
    get: p => request("GET", p), post: (p, b) => request("POST", p, b === undefined ? {} : b),
    put: (p, b) => request("PUT", p, b === undefined ? {} : b), del: p => request("DELETE", p),
    upload: (p, file) => { const f = new FormData(); f.append("file", file); return request("POST", p, f, true); }
  };
})();

const UI = (() => {
  const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const fmtDate = d => d ? new Date(d).toLocaleDateString(undefined, { day: "2-digit", month: "short", year: "numeric" }) : "-";
  const fmtDateTime = d => d ? new Date(d).toLocaleString(undefined, { day: "2-digit", month: "short", year: "numeric", hour: "2-digit", minute: "2-digit" }) : "-";
  const nice = s => s ? String(s).replace(/_/g, " ").toLowerCase().replace(/^\w/, c => c.toUpperCase()) : "-";

  function toast(msg, type = "success") {
    let box = document.querySelector(".toast-container");
    if (!box) { box = document.createElement("div"); box.className = "toast-container position-fixed top-0 end-0 p-3"; document.body.appendChild(box); }
    const el = document.createElement("div");
    el.className = "toast align-items-center text-bg-" + type + " border-0";
    el.innerHTML = '<div class="d-flex"><div class="toast-body">' + esc(msg) + '</div><button class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button></div>';
    box.appendChild(el);
    const t = new bootstrap.Toast(el, { delay: 4500 }); t.show();
    el.addEventListener("hidden.bs.toast", () => el.remove());
  }

  function confirmBox(message, okLabel = "Confirm", okClass = "btn-primary") {
    return new Promise(resolve => {
      const m = document.createElement("div");
      m.className = "modal fade";
      m.innerHTML = '<div class="modal-dialog modal-dialog-centered"><div class="modal-content"><div class="modal-body p-4">' + esc(message) +
        '</div><div class="modal-footer"><button class="btn btn-light" data-bs-dismiss="modal">Cancel</button><button class="btn ' + okClass + '" id="ok">' + esc(okLabel) + '</button></div></div></div>';
      document.body.appendChild(m);
      const modal = new bootstrap.Modal(m); let result = false;
      m.querySelector("#ok").onclick = () => { result = true; modal.hide(); };
      m.addEventListener("hidden.bs.modal", () => { m.remove(); resolve(result); });
      modal.show();
    });
  }

  /** Asks for text (e.g. rejection reason). Resolves to the string or null if cancelled. */
  function promptBox(title, label, required = true) {
    return new Promise(resolve => {
      const m = document.createElement("div");
      m.className = "modal fade";
      m.innerHTML = '<div class="modal-dialog modal-dialog-centered"><div class="modal-content"><div class="modal-header"><h5 class="modal-title">' + esc(title) +
        '</h5><button class="btn-close" data-bs-dismiss="modal"></button></div><div class="modal-body"><label class="form-label">' + esc(label) +
        '</label><textarea class="form-control" rows="3" maxlength="500"></textarea><div class="text-danger small mt-1 d-none">This field is required.</div></div>' +
        '<div class="modal-footer"><button class="btn btn-light" data-bs-dismiss="modal">Cancel</button><button class="btn btn-primary" id="ok">Submit</button></div></div></div>';
      document.body.appendChild(m);
      const modal = new bootstrap.Modal(m); let result = null;
      const ta = m.querySelector("textarea");
      m.querySelector("#ok").onclick = () => {
        if (required && !ta.value.trim()) { m.querySelector(".text-danger").classList.remove("d-none"); return; }
        result = ta.value.trim(); modal.hide();
      };
      m.addEventListener("hidden.bs.modal", () => { m.remove(); resolve(result); });
      modal.show();
    });
  }

  const spinner = () => '<div class="spinner-wrap"><div class="spinner-border text-primary"></div><div class="mt-2">Loading...</div></div>';
  const empty = (msg, icon = "bi-inbox") => '<div class="empty"><i class="bi ' + icon + '"></i>' + esc(msg) + '</div>';
  const riskBadge = l => l ? '<span class="badge badge-risk-' + esc(l) + '">' + esc(l) + '</span>' : '<span class="text-muted">-</span>';
  const COLORS = { APPROVED: "success", ACTIVE: "success", HIRED: "success", RESOLVED: "success", SHORTLISTED: "success",
    PENDING: "warning", PENDING_APPROVAL: "warning", OPEN: "warning", APPLIED: "secondary", UNDER_REVIEW: "info", INTERVIEW_SCHEDULED: "primary",
    REJECTED: "danger", CLOSED: "secondary", DISMISSED: "secondary", SUSPENDED: "danger" };
  const statusBadge = s => '<span class="badge text-bg-' + (COLORS[s] || "secondary") + '">' + esc(nice(s)) + '</span>';

  /** Shows API validation errors under form fields (fields are matched by name). */
  function showFieldErrors(form, err) {
    form.querySelectorAll(".is-invalid").forEach(e => e.classList.remove("is-invalid"));
    form.querySelectorAll(".invalid-feedback.dyn").forEach(e => e.remove());
    if (err.fields) {
      Object.entries(err.fields).forEach(([name, msg]) => {
        const input = form.querySelector('[name="' + name + '"]');
        if (input) { input.classList.add("is-invalid"); const d = document.createElement("div"); d.className = "invalid-feedback dyn"; d.textContent = msg; input.after(d); }
      });
    }
    toast(err.message, "danger");
  }

  /** Disables a button and shows a spinner while an async action runs. */
  async function busy(btn, fn) {
    const html = btn.innerHTML; btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Please wait...';
    try { return await fn(); } finally { btn.disabled = false; btn.innerHTML = html; }
  }

  const param = n => new URLSearchParams(location.search).get(n);
  return { esc, fmtDate, fmtDateTime, nice, toast, confirm: confirmBox, prompt: promptBox, spinner, empty, riskBadge, statusBadge, showFieldErrors, busy, param };
})();
