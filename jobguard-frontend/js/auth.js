/* auth.js - session handling and role guards. */
const Auth = (() => {
  const user = () => { try { return JSON.parse(localStorage.getItem(API.USER)); } catch (e) { return null; } };
  const save = r => { localStorage.setItem(API.TOKEN, r.token); localStorage.setItem(API.USER, JSON.stringify({ role: r.role, fullName: r.fullName, email: r.email })); };
  const logout = () => { localStorage.removeItem(API.TOKEN); localStorage.removeItem(API.USER); location.href = API.rootPath() + "pages/auth/login.html"; };
  const home = role => API.rootPath().replace(/^$/, "") + "pages/" + role.toLowerCase() + "/dashboard.html";
  /** Redirects to login if not signed in, or to the user's own dashboard if the role does not match. */
  function require(role) {
    const u = user();
    if (!u || !localStorage.getItem(API.TOKEN)) { location.replace(API.rootPath() + "pages/auth/login.html"); return null; }
    if (u.role.toLowerCase() !== role) { location.replace(home(u.role)); return null; }
    return u;
  }
  return { user, save, logout, require, home };
})();
