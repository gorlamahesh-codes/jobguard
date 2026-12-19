# jobguard-frontend

Static HTML/CSS/JavaScript (Bootstrap 5, Chart.js from jsDelivr CDN, so an internet connection is needed).

```powershell
python -m http.server 5500     # then open http://localhost:5500
```
API URL: `js/config.js` (`API_BASE`, default `http://localhost:8089/api`). The backend allows origins `http://localhost:5500` and `http://127.0.0.1:5500` by default.

Structure: every page under `pages/<role>/` is a tiny HTML file; its logic lives in `js/<role>/<role>.js` and is selected by `<body data-page="...">`. Shared code: `js/api.js` (HTTP, toasts, modals), `js/auth.js` (session and role guard), `js/navigation.js` (sidebar/top bar, notifications, change-password).
All user-supplied text is HTML-escaped (`UI.esc`) before it is rendered.
