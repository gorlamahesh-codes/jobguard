(() => {
  const f = document.getElementById("login-form");
  if (UI.param("expired")) UI.toast("Your session expired. Please log in again.", "warning");
  f.onsubmit = async e => {
    e.preventDefault();
    if (!f.checkValidity()) { f.classList.add("was-validated"); return; }
    try {
      const r = await UI.busy(f.querySelector("button[type=submit]"), () => API.post("/auth/login", { email: f.email.value, password: f.password.value }));
      Auth.save(r);
      location.href = "../" + r.role.toLowerCase() + "/dashboard.html";
    } catch (err) { UI.showFieldErrors(f, err); }
  };
})();
