(() => {
  const forgot = document.getElementById("forgot-form"), reset = document.getElementById("reset-form");
  if (forgot) forgot.onsubmit = async e => {
    e.preventDefault();
    try { const r = await UI.busy(forgot.querySelector("button"), () => API.post("/auth/forgot-password", { email: forgot.email.value })); UI.toast(r.message); forgot.reset(); }
    catch (err) { UI.showFieldErrors(forgot, err); }
  };
  if (reset) {
    const token = UI.param("token");
    if (!token) UI.toast("This page needs a reset link with a token.", "warning");
    reset.onsubmit = async e => {
      e.preventDefault();
      if (reset.newPassword.value !== reset.confirm.value) { UI.toast("Passwords do not match.", "danger"); return; }
      try { await UI.busy(reset.querySelector("button"), () => API.post("/auth/reset-password", { token, newPassword: reset.newPassword.value })); UI.toast("Password updated. Redirecting to login...");
        setTimeout(() => location.href = "login.html", 1500); }
      catch (err) { UI.showFieldErrors(reset, err); }
    };
  }
})();
