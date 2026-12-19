(() => {
  const f = document.getElementById("register-form");
  const company = document.getElementById("company-fields");
  const sync = () => { const rec = f.role.value === "RECRUITER"; company.classList.toggle("d-none", !rec); f.companyName.required = rec; };
  f.querySelectorAll('[name="role"]').forEach(r => r.addEventListener("change", sync));
  const q = UI.param("role"); if (q === "RECRUITER") f.querySelector('[name="role"][value="RECRUITER"]').checked = true;
  sync();
  f.onsubmit = async e => {
    e.preventDefault();
    if (!f.checkValidity()) { f.classList.add("was-validated"); return; }
    if (f.password.value !== f.confirm.value) { UI.toast("Passwords do not match.", "danger"); return; }
    const body = { fullName: f.fullName.value, email: f.email.value, password: f.password.value, role: f.role.value };
    if (body.role === "RECRUITER") { body.companyName = f.companyName.value; body.companyWebsite = f.companyWebsite.value; body.officialEmail = f.officialEmail.value; }
    try {
      const r = await UI.busy(f.querySelector("button[type=submit]"), () => API.post("/auth/register", body));
      Auth.save(r);
      location.href = "../" + r.role.toLowerCase() + "/dashboard.html";
    } catch (err) { UI.showFieldErrors(f, err); }
  };
})();
