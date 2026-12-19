(() => {
  API.get("/public/stats").then(s => document.querySelectorAll("[data-k]").forEach(el => el.textContent = s[el.dataset.k])).catch(() => {});
  const r = document.getElementById("results");
  const go = async () => {
    r.innerHTML = UI.spinner();
    try {
      const list = await API.get("/jobs?q=" + encodeURIComponent(document.getElementById("q").value) + "&location=" + encodeURIComponent(document.getElementById("loc").value));
      r.innerHTML = list.length ? '<div class="row g-3">' + list.slice(0, 12).map(j => '<div class="col-md-6"><div class="card h-100"><div class="card-body"><h6>' + UI.esc(j.title) + (j.companyVerified ? ' <span class="badge text-bg-success">Verified company</span>' : '') + '</h6><div class="small text-muted mb-2">' + UI.esc(j.companyName) + ' &middot; ' + UI.esc(j.location) + '</div><a class="btn btn-sm btn-outline-primary" href="pages/auth/login.html">Log in to view and apply</a></div></div></div>').join("") + '</div>' : UI.empty("No jobs found yet.", "bi-search");
    } catch (e) { r.innerHTML = '<div class="alert alert-warning">' + UI.esc(e.message) + '</div>'; }
  };
  document.getElementById("go").onclick = go; go();
})();
