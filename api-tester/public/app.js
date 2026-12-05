const API = "/api";
const SPORTS = ["BJJ", "Boxing", "MMA", "Kickboxing", "Wrestling"];
const GROUPS = { auth: "Auth", users: "Utenti", posts: "Post" };

const ENDPOINTS = [
  {
    id: "register", group: "auth", method: "POST", path: "/auth/register", auth: false,
    title: "Registrazione",
    desc: "Crea un nuovo utente con eventuali sport praticati. Risponde 201 con l'utente creato e l'header Location.",
    fields: [
      { name: "firstName", label: "Nome", in: "body", type: "text", value: "Mario", required: true },
      { name: "lastName", label: "Cognome", in: "body", type: "text", value: "Rossi", required: true },
      { name: "email", label: "Email", in: "body", type: "email", value: "mario.rossi@example.com", required: true },
      { name: "birthDate", label: "Data di nascita", in: "body", type: "date", value: "2000-01-15", required: true },
      { name: "password", label: "Password", in: "body", type: "password", value: "Password123!", required: true, wide: true, hint: "12-72 caratteri, senza spazi, con almeno una minuscola, una maiuscola, un numero e un carattere speciale." },
      { name: "sports", label: "Sport praticati", in: "body", type: "sports", value: [{ sportType: "BJJ", yearsPracticed: "2.5", isCompeting: true }], wide: true }
    ]
  },
  {
    id: "login", group: "auth", method: "POST", path: "/auth/login", auth: false,
    title: "Login",
    desc: "Restituisce un accessToken JWT. Al successo il token viene salvato e usato in automatico sugli endpoint protetti.",
    fields: [
      { name: "email", label: "Email", in: "body", type: "email", value: "mario.rossi@example.com", required: true },
      { name: "password", label: "Password", in: "body", type: "password", value: "Password123!", required: true }
    ]
  },
  {
    id: "me", group: "users", method: "GET", path: "/users/me", auth: true,
    title: "Utente corrente",
    desc: "Restituisce l'utente a cui appartiene il token.",
    fields: []
  },
  {
    id: "allusers", group: "users", method: "GET", path: "/users/allusers", auth: true,
    title: "Tutti gli utenti",
    desc: "Lista completa degli utenti. Una lista vuota è una risposta valida.",
    fields: []
  },
  {
    id: "userbyid", group: "users", method: "GET", path: "/users/userbyid", auth: true,
    title: "Utente per id",
    desc: "Cerca un utente per id. Se non esiste risponde 404 con un ProblemDetail.",
    fields: [{ name: "id", label: "Id utente", in: "query", type: "number", value: "1", required: true }]
  },
  {
    id: "userbyname", group: "users", method: "GET", path: "/users/userbyname", auth: true,
    title: "Utenti per nome",
    desc: "Cerca per nome, senza distinzione tra maiuscole e minuscole. Un nome che non trova nessuno risponde 404, non una lista vuota.",
    fields: [{ name: "name", label: "Nome", in: "query", type: "text", value: "Mario", required: true }]
  },
  {
    id: "addpost", group: "posts", method: "POST", path: "/posts", auth: true,
    title: "Nuovo post",
    desc: "Crea un post. L'autore è l'utente del token, non va passato nel body. Titoli duplicati rispondono 409.",
    fields: [
      { name: "title", label: "Titolo", in: "body", type: "text", value: "Il mio primo allenamento", required: true, wide: true, hint: "Massimo 255 caratteri." },
      { name: "content", label: "Contenuto", in: "body", type: "textarea", value: "Oggi due ore di sparring, guardia chiusa da sistemare.", required: true, wide: true }
    ]
  },
  {
    id: "updatepost", group: "posts", method: "PATCH", path: "/posts/updatepost", auth: true,
    title: "Modifica post",
    desc: "Aggiornamento parziale: i campi lasciati vuoti non vengono inviati. Se il post non è tuo risponde 403.",
    fields: [
      { name: "id", label: "Id post", in: "body", type: "number", value: "1", required: true },
      { name: "title", label: "Nuovo titolo", in: "body", type: "text", value: "", optional: true },
      { name: "content", label: "Nuovo contenuto", in: "body", type: "textarea", value: "", optional: true, wide: true }
    ]
  },
  {
    id: "deletepost", group: "posts", method: "DELETE", path: "/posts/deletepost", auth: true,
    title: "Elimina post",
    desc: "Elimina un post di cui sei l'autore. Risponde 204 senza body.",
    fields: [{ name: "id", label: "Id post", in: "query", type: "number", value: "1", required: true }]
  },
  {
    id: "postsbyauthor", group: "posts", method: "GET", path: "/posts/postsbyauthor", auth: true,
    title: "Post per autore",
    desc: "Tutti i post di un autore, dal più recente.",
    fields: [{ name: "authorId", label: "Id autore", in: "query", type: "number", value: "1", required: true }]
  },
  {
    id: "recentposts", group: "posts", method: "GET", path: "/posts/recentposts", auth: true,
    title: "Post recenti (pagine)",
    desc: "Paginazione classica di Spring con page, size e sort. Una proprietà di sort sconosciuta risponde 400.",
    fields: [
      { name: "page", label: "Pagina", in: "query", type: "number", value: "0" },
      { name: "size", label: "Dimensione", in: "query", type: "number", value: "20" },
      { name: "sort", label: "Ordinamento", in: "query", type: "text", value: "createdAt,desc", wide: true, hint: "Formato proprietà,direzione. Esempio: title,asc" }
    ]
  },
  {
    id: "recentpostscursor", group: "posts", method: "GET", path: "/posts/recentpostscursor", auth: true,
    title: "Post recenti (cursore)",
    desc: "Paginazione a cursore sugli indici del database. Lascia vuoti i campi del cursore per la prima pagina.",
    cursor: true,
    fields: [
      { name: "lastCreatedAt", label: "lastCreatedAt", in: "query", type: "text", value: "", hint: "Instant ISO-8601, es. 2026-11-28T10:15:30Z" },
      { name: "lastId", label: "lastId", in: "query", type: "number", value: "" },
      { name: "size", label: "Dimensione", in: "query", type: "number", value: "10", hint: "Tra 1 e 50." }
    ]
  }
];

const STATUS_TEXT = {
  200: "OK", 201: "Created", 204: "No Content", 400: "Bad Request", 401: "Unauthorized",
  403: "Forbidden", 404: "Not Found", 405: "Method Not Allowed", 409: "Conflict",
  415: "Unsupported Media Type", 500: "Internal Server Error", 502: "Bad Gateway"
};

const ICONS = {
  lock: '<svg viewBox="0 0 24 24" width="13" height="13"><path d="M7 11V8a5 5 0 0 1 10 0v3M5 11h14v10H5z" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/></svg>',
  eye: '<svg viewBox="0 0 24 24" width="16" height="16"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z" fill="none" stroke="currentColor" stroke-width="1.8"/><circle cx="12" cy="12" r="3" fill="none" stroke="currentColor" stroke-width="1.8"/></svg>',
  x: '<svg viewBox="0 0 24 24" width="15" height="15"><path d="M6 6l12 12M18 6L6 18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>',
  plus: '<svg viewBox="0 0 24 24" width="14" height="14"><path d="M12 5v14M5 12h14" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>',
  wave: '<svg viewBox="0 0 48 48" width="44" height="44"><path d="M6 30h7l4-12 6 20 5-14 4 6h10" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>'
};

const store = {
  get(key, fallback) {
    try {
      const raw = localStorage.getItem("ks." + key);
      return raw === null ? fallback : JSON.parse(raw);
    } catch {
      return fallback;
    }
  },
  set(key, value) {
    try {
      localStorage.setItem("ks." + key, JSON.stringify(value));
    } catch {}
  }
};

const state = {
  token: store.get("token", null),
  currentId: store.get("current", "login"),
  values: store.get("values", {}),
  history: store.get("history", []),
  sendToken: true,
  bodyDirty: false,
  responses: {},
  activeTab: "body",
  backend: "http://localhost:8080"
};

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];
const esc = (value) => String(value ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

function current() {
  return ENDPOINTS.find((e) => e.id === state.currentId) || ENDPOINTS[0];
}

function valuesFor(ep) {
  if (!state.values[ep.id]) state.values[ep.id] = {};
  const vals = state.values[ep.id];
  for (const f of ep.fields) {
    if (!(f.name in vals)) vals[f.name] = structuredClone(f.value);
  }
  return vals;
}

function saveValues() {
  store.set("values", state.values);
}

function hasBody(ep) {
  return ep.fields.some((f) => f.in === "body");
}

function buildQuery(ep) {
  const vals = valuesFor(ep);
  const params = new URLSearchParams();
  for (const f of ep.fields.filter((f) => f.in === "query")) {
    const v = vals[f.name];
    if (v !== "" && v !== null && v !== undefined) params.append(f.name, String(v).trim());
  }
  return params.toString();
}

function buildBody(ep) {
  const vals = valuesFor(ep);
  const body = {};
  for (const f of ep.fields.filter((f) => f.in === "body")) {
    const v = vals[f.name];
    if (f.type === "sports") {
      if (Array.isArray(v) && v.length) {
        body[f.name] = v.map((s) => ({
          sportType: s.sportType,
          yearsPracticed: s.yearsPracticed === "" || s.yearsPracticed == null ? null : Number(s.yearsPracticed),
          isCompeting: !!s.isCompeting
        }));
      }
      continue;
    }
    if (v === "" || v === undefined || v === null) {
      if (f.optional) continue;
      body[f.name] = f.type === "number" ? null : "";
      continue;
    }
    body[f.name] = f.type === "number" ? Number(v) : v;
  }
  return JSON.stringify(body, null, 2);
}

function fullPath(ep) {
  const qs = buildQuery(ep);
  return ep.path + (qs ? "?" + qs : "");
}

function decodeJwt(token) {
  try {
    const part = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    const padded = part.padEnd(part.length + ((4 - (part.length % 4)) % 4), "=");
    const bytes = Uint8Array.from(atob(padded), (c) => c.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(bytes));
  } catch {
    return null;
  }
}

function tokenInfo() {
  if (!state.token) return null;
  const payload = decodeJwt(state.token) || {};
  const expMs = payload.exp ? payload.exp * 1000 : null;
  return {
    payload,
    userId: payload.sub ?? "?",
    role: payload.role ?? payload.roles ?? payload.authorities ?? null,
    expMs,
    remaining: expMs ? expMs - Date.now() : null
  };
}

function formatRemaining(ms) {
  if (ms === null) return "senza scadenza";
  if (ms <= 0) return "scaduto";
  const total = Math.floor(ms / 1000);
  const m = Math.floor(total / 60);
  const s = String(total % 60).padStart(2, "0");
  return `${m}:${s}`;
}

function setToken(token) {
  state.token = token || null;
  store.set("token", state.token);
  renderSession();
  renderTokenPill();
  renderAuthRow();
}

function renderNav() {
  $("#nav").innerHTML = Object.entries(GROUPS).map(([group, label]) => `
    <div class="nav-group">
      <p class="nav-label">${label}</p>
      ${ENDPOINTS.filter((e) => e.group === group).map((e) => `
        <button class="nav-item ${e.id === state.currentId ? "active" : ""}" data-id="${e.id}">
          <span class="method m-${e.method.toLowerCase()}">${e.method}</span>
          <span class="nav-text">${esc(e.title)}</span>
          ${e.auth ? `<span class="lock" title="Richiede token">${ICONS.lock}</span>` : ""}
        </button>`).join("")}
    </div>`).join("");
}

function fieldHtml(f, value) {
  const id = "f_" + f.name;
  const label = `<label for="${id}">${esc(f.label)}<span class="loc">${f.in}</span>${f.required ? '<span class="req">*</span>' : ""}</label>`;
  const hint = f.hint ? `<p class="hint">${esc(f.hint)}</p>` : "";
  let control;
  if (f.type === "sports") {
    return `<div class="field wide">${label}<div class="sports" id="sports"></div>${hint}</div>`;
  }
  if (f.type === "textarea") {
    control = `<textarea id="${id}" data-field="${f.name}" rows="4" placeholder="${f.optional ? "lascia vuoto per non inviarlo" : ""}">${esc(value)}</textarea>`;
  } else if (f.type === "password") {
    control = `<div class="input-wrap"><input id="${id}" data-field="${f.name}" type="password" value="${esc(value)}" autocomplete="off"><button type="button" class="peek" data-peek="${id}" aria-label="Mostra password">${ICONS.eye}</button></div>`;
  } else {
    const placeholder = f.optional ? "lascia vuoto per non inviarlo" : "";
    control = `<input id="${id}" data-field="${f.name}" type="${f.type}" value="${esc(value)}" placeholder="${placeholder}" autocomplete="off" ${f.type === "number" ? 'step="any"' : ""}>`;
  }
  return `<div class="field ${f.wide ? "wide" : ""}">${label}${control}${hint}</div>`;
}

function renderSports() {
  const box = $("#sports");
  if (!box) return;
  const vals = valuesFor(current());
  const list = vals.sports || [];
  box.innerHTML = list.map((s, i) => `
    <div class="sport-row" data-index="${i}">
      <select data-sport="sportType" aria-label="Sport">
        ${SPORTS.map((name) => `<option ${name === s.sportType ? "selected" : ""}>${name}</option>`).join("")}
      </select>
      <input type="number" data-sport="yearsPracticed" value="${esc(s.yearsPracticed)}" step="0.5" min="0" placeholder="anni" aria-label="Anni di pratica">
      <label class="switch"><input type="checkbox" data-sport="isCompeting" ${s.isCompeting ? "checked" : ""}><span class="track"></span>Gare</label>
      <button type="button" class="remove-btn" data-remove="${i}" aria-label="Rimuovi">${ICONS.x}</button>
    </div>`).join("") + `<button type="button" class="btn small add-sport" id="addSport">${ICONS.plus} Aggiungi sport</button>`;
}

function renderUrl() {
  const ep = current();
  const qs = buildQuery(ep);
  const qsHtml = qs
    ? '<span class="q">?</span>' + qs.split("&").map((pair) => {
        const [k, v = ""] = pair.split("=");
        return `<span class="qk">${esc(decodeURIComponent(k))}</span><span class="q">=</span>${esc(decodeURIComponent(v.replace(/\+/g, " ")))}`;
      }).join('<span class="q">&amp;</span>')
    : "";
  $("#urlPreview").innerHTML = esc(ep.path) + qsHtml;
}

function renderBodyEditor() {
  const ep = current();
  if (!hasBody(ep)) return;
  const area = $("#bodyRaw");
  if (!state.bodyDirty) area.value = buildBody(ep);
  $("#dirtyTag").hidden = !state.bodyDirty;
  validateJson();
}

function validateJson() {
  const area = $("#bodyRaw");
  const err = $("#jsonError");
  if (!area || !err) return;
  try {
    JSON.parse(area.value || "{}");
    err.textContent = "";
  } catch (e) {
    err.textContent = "JSON non valido";
  }
}

function renderAuthRow() {
  const row = $("#authRow");
  if (!row) return;
  const ep = current();
  if (!ep.auth) {
    row.className = "auth-row";
    row.innerHTML = `<span>Endpoint pubblico, il token non viene inviato.</span>`;
    return;
  }
  const info = tokenInfo();
  const warn = !info || (info.remaining !== null && info.remaining <= 0);
  row.className = "auth-row" + (warn && state.sendToken ? " warn" : "");
  const status = !info
    ? "Nessun token: fai login, altrimenti la risposta sarà 401."
    : info.remaining !== null && info.remaining <= 0
      ? "Il token è scaduto, rifai il login."
      : `Bearer token dell'utente ${esc(info.userId)}, scade tra ${formatRemaining(info.remaining)}.`;
  row.innerHTML = `
    <label class="switch"><input type="checkbox" id="sendToken" ${state.sendToken ? "checked" : ""}><span class="track"></span>Invia Authorization</label>
    <span>${state.sendToken ? status : "Il token non verrà inviato, utile per provare il 401."}</span>`;
}

function renderRequest() {
  const ep = current();
  const vals = valuesFor(ep);
  const bodyFields = ep.fields.filter((f) => f.in === "body");
  const queryFields = ep.fields.filter((f) => f.in === "query");

  $("#requestCard").innerHTML = `
    <div class="req-head">
      <span class="group-tag">${GROUPS[ep.group]}</span>
      <h1>${esc(ep.title)}</h1>
      <p class="desc">${esc(ep.desc)}</p>
    </div>
    <div class="urlbar">
      <span class="method m-${ep.method.toLowerCase()}">${ep.method}</span>
      <code class="url-preview" id="urlPreview"></code>
      <button class="btn primary" id="sendBtn">Invia <kbd>Ctrl ↵</kbd></button>
    </div>
    <div class="auth-row" id="authRow"></div>
    ${ep.cursor ? `<div class="helper" id="cursorHelper"></div>` : ""}
    ${queryFields.length ? `<p class="section-title">Query params</p><form class="fields" id="queryForm" autocomplete="off">${queryFields.map((f) => fieldHtml(f, vals[f.name])).join("")}</form>` : ""}
    ${bodyFields.length ? `<p class="section-title">Body</p><form class="fields" id="bodyForm" autocomplete="off">${bodyFields.map((f) => fieldHtml(f, vals[f.name])).join("")}</form>` : ""}
    ${!ep.fields.length ? `<p class="section-title">Parametri</p><p class="no-fields">Nessun parametro da compilare, basta inviare.</p>` : ""}
    ${hasBody(ep) ? `
      <p class="section-title">JSON inviato</p>
      <div class="body-editor">
        <div class="be-head">
          <span>application/json</span>
          <span class="dirty-tag" id="dirtyTag" hidden>modificato a mano</span>
          <span class="json-error" id="jsonError"></span>
          <span class="spacer"></span>
          <button type="button" class="btn small" id="regenBody">Rigenera dal form</button>
        </div>
        <textarea id="bodyRaw" spellcheck="false" rows="9"></textarea>
      </div>` : ""}
    <div class="request-foot">
      <button class="btn" id="resetFields">Ripristina valori</button>
      <button class="btn" id="copyCurl">Copia cURL</button>
    </div>`;

  state.bodyDirty = false;
  renderSports();
  renderUrl();
  renderBodyEditor();
  renderAuthRow();
  renderCursorHelper();
}

function renderCursorHelper() {
  const box = $("#cursorHelper");
  if (!box) return;
  const last = state.responses.recentpostscursor;
  const data = last ? tryJson(last.body) : null;
  const next = data && data.hasNext && data.nextCursor ? data.nextCursor : null;
  const info = !last
    ? "Invia la prima richiesta, poi potrai scorrere le pagine con il cursore restituito."
    : next
      ? `Prossimo cursore: <code>${esc(next.createdAt)}</code> / id <code>${esc(next.id)}</code>`
      : "Non ci sono altre pagine.";
  box.innerHTML = `<span>${info}</span><span class="spacer"></span>
    <button class="btn small" id="cursorReset">Prima pagina</button>
    <button class="btn small" id="cursorNext" ${next ? "" : "disabled"}>Pagina successiva</button>`;
}

function tryJson(text) {
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

function highlightJson(text) {
  const safe = text.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
  return safe.replace(/("(\\u[a-fA-F0-9]{4}|\\[^u]|[^\\"])*"(\s*:)?|\b(true|false|null)\b|-?\d+(?:\.\d*)?(?:[eE][+-]?\d+)?)/g, (m) => {
    let cls = "num";
    if (m.startsWith('"')) cls = m.trimEnd().endsWith(":") ? "key" : "str";
    else if (m === "true" || m === "false") cls = "bool";
    else if (m === "null") cls = "null";
    return `<span class="${cls}">${m}</span>`;
  });
}

function tabularRows(data) {
  if (Array.isArray(data)) return { rows: data, meta: null };
  if (data && Array.isArray(data.items)) return { rows: data.items, meta: { hasNext: data.hasNext, nextCursor: data.nextCursor ? `${data.nextCursor.createdAt} / ${data.nextCursor.id}` : "null" } };
  if (data && Array.isArray(data.content)) {
    const page = data.page || data;
    return {
      rows: data.content,
      meta: { page: page.number, size: page.size, totalElements: page.totalElements, totalPages: page.totalPages }
    };
  }
  return null;
}

function cellHtml(value) {
  if (value === null || value === undefined) return '<span class="nested">null</span>';
  if (Array.isArray(value)) {
    if (!value.length) return '<span class="nested">[]</span>';
    if (value.every((v) => v && v.sportType)) {
      return value.map((v) => `${esc(v.sportType)} <span class="nested">${esc(v.yearsPracticed ?? "-")}a${v.isCompeting ? ", gare" : ""}</span>`).join("<br>");
    }
    return `<span class="nested">${esc(JSON.stringify(value))}</span>`;
  }
  if (typeof value === "object") return `<span class="nested">${esc(JSON.stringify(value))}</span>`;
  return esc(value);
}

function tableHtml(tab) {
  if (!tab.rows.length) return '<p class="empty-body">Lista vuota.</p>';
  const cols = [...new Set(tab.rows.flatMap((r) => (r && typeof r === "object" ? Object.keys(r) : ["value"])))];
  const meta = tab.meta
    ? `<div class="page-meta">${Object.entries(tab.meta).map(([k, v]) => `<span class="chip">${esc(k)} <b>${esc(v)}</b></span>`).join("")}</div>`
    : "";
  return `${meta}<div class="table-wrap"><table>
    <thead><tr>${cols.map((c) => `<th>${esc(c)}</th>`).join("")}</tr></thead>
    <tbody>${tab.rows.map((r) => `<tr>${cols.map((c) => `<td>${cellHtml(r && typeof r === "object" ? r[c] : r)}</td>`).join("")}</tr>`).join("")}</tbody>
  </table></div>`;
}

function formatSize(n) {
  if (n < 1024) return n + " B";
  return (n / 1024).toFixed(1) + " KB";
}

function renderResponse() {
  const card = $("#responseCard");
  const res = state.responses[state.currentId];
  if (!res) {
    card.innerHTML = `
      <div class="resp-head"><h2>Risposta</h2></div>
      <div class="placeholder">${ICONS.wave}<p>Compila i campi e premi Invia, oppure <kbd>Ctrl</kbd> + <kbd>Invio</kbd>.</p></div>`;
    return;
  }
  const data = tryJson(res.body);
  const family = res.status ? Math.floor(res.status / 100) + "xx" : "0xx";
  const statusLabel = res.status ? `${res.status} ${res.statusText || STATUS_TEXT[res.status] || ""}` : "Errore di rete";
  const tab = data ? tabularRows(data) : null;
  const contentType = (res.headers.find(([k]) => k.toLowerCase() === "content-type") || [])[1] || "";
  const isProblem = data && (contentType.includes("problem") || data.proxyError) && (data.title || data.detail);
  if (state.activeTab === "table" && !tab) state.activeTab = "body";

  let bodyHtml;
  if (!res.body) {
    bodyHtml = `<p class="empty-body">${res.status === 401 ? "Corpo vuoto: Spring Security ha rifiutato la richiesta prima del controller (token mancante, scaduto o non valido)." : "Nessun body nella risposta."}</p>`;
  } else if (data !== null) {
    bodyHtml = `<pre class="json">${highlightJson(JSON.stringify(data, null, 2))}</pre>`;
  } else {
    bodyHtml = `<pre class="json">${esc(res.body)}</pre>`;
  }

  const headersHtml = `<dl class="headers-list">${res.headers.map(([k, v]) => `<dt>${esc(k)}</dt><dd>${esc(v)}</dd>`).join("")}</dl>`;

  const content = state.activeTab === "headers" ? headersHtml : state.activeTab === "table" && tab ? tableHtml(tab) : bodyHtml;

  card.innerHTML = `
    <div class="resp-head">
      <h2>Risposta</h2>
      <span class="status s-${family}">${esc(statusLabel)}</span>
      <span class="meta">${res.ms} ms</span>
      <span class="meta">${formatSize(res.size)}</span>
      <span class="spacer"></span>
      <button class="btn small" id="copyResp" ${res.body ? "" : "disabled"}>Copia</button>
    </div>
    ${isProblem ? `<div class="problem ${family === "5xx" || family === "0xx" ? "err" : ""}"><strong>${esc(data.title || "Errore")}</strong>${data.detail ? `<p>${esc(data.detail)}</p>` : ""}${data.type && data.type !== "about:blank" ? `<code>${esc(data.type)}</code>` : ""}</div>` : ""}
    <div class="tabs">
      <button class="tab ${state.activeTab === "body" ? "active" : ""}" data-tab="body">Body</button>
      ${tab ? `<button class="tab ${state.activeTab === "table" ? "active" : ""}" data-tab="table">Tabella<span class="count">${tab.rows.length}</span></button>` : ""}
      <button class="tab ${state.activeTab === "headers" ? "active" : ""}" data-tab="headers">Headers<span class="count">${res.headers.length}</span></button>
    </div>
    <div class="resp-body">${content}</div>`;
}

function renderSession() {
  const card = $("#sessionCard");
  const info = tokenInfo();
  const pasteBox = `
    <div class="paste-token">
      <input type="text" id="pasteToken" placeholder="Incolla un JWT" autocomplete="off">
      <button class="btn small" id="usePasted">Usa</button>
    </div>`;
  if (!info) {
    card.innerHTML = `
      <div class="side-card-head"><h3>Sessione</h3></div>
      <p class="session-empty">Non sei autenticato. Usa Login per ottenere un token.</p>
      <div class="session-actions"><button class="btn small" data-goto="login">Vai al login</button></div>
      ${pasteBox}`;
    return;
  }
  const role = Array.isArray(info.role) ? info.role.join(", ") : info.role;
  card.innerHTML = `
    <div class="side-card-head"><h3>Sessione</h3></div>
    <dl class="session-grid">
      <dt>Utente</dt><dd>${esc(info.userId)}</dd>
      <dt>Ruolo</dt><dd>${role ? `<span class="role-badge">${esc(role)}</span>` : "non nel token"}</dd>
      <dt>Scadenza</dt><dd id="sessionExp">${formatRemaining(info.remaining)}</dd>
    </dl>
    <div class="session-actions">
      <button class="btn small" id="copyToken">Copia token</button>
      <button class="btn small" id="showClaims">Claims</button>
      <button class="btn small danger" id="logout">Logout</button>
    </div>
    ${pasteBox}`;
}

function renderTokenPill() {
  const pill = $("#tokenPill");
  const text = $("#tokenPillText");
  const info = tokenInfo();
  pill.classList.remove("active", "expired");
  if (!info) {
    text.textContent = "nessun token";
    return;
  }
  if (info.remaining !== null && info.remaining <= 0) {
    pill.classList.add("expired");
    text.textContent = "token scaduto";
    return;
  }
  pill.classList.add("active");
  text.textContent = `utente ${info.userId} · ${formatRemaining(info.remaining)}`;
}

function renderHistory() {
  const list = $("#historyList");
  if (!state.history.length) {
    list.innerHTML = '<li class="history-empty">Ancora nessuna richiesta.</li>';
    return;
  }
  list.innerHTML = state.history.map((h, i) => {
    const family = h.status ? Math.floor(h.status / 100) : 0;
    const color = family === 2 ? "var(--green-bright)" : family === 4 ? "var(--amber)" : family === 3 ? "var(--cyan)" : "var(--red)";
    return `<li><button class="history-item" data-history="${i}" title="${esc(h.path)}">
      <span class="method m-${h.method.toLowerCase()}">${h.method}</span>
      <span class="history-path">${esc(h.path)}</span>
      <span class="history-status" style="color:${color}">${h.status || "ERR"}</span>
    </button></li>`;
  }).join("");
}

function select(id) {
  if (!ENDPOINTS.some((e) => e.id === id)) return;
  state.currentId = id;
  store.set("current", id);
  renderNav();
  renderRequest();
  renderResponse();
  closeMenu();
}

async function send() {
  const ep = current();
  const btn = $("#sendBtn");
  const headers = { Accept: "application/json" };
  let body;
  if (hasBody(ep)) {
    body = $("#bodyRaw").value;
    headers["Content-Type"] = "application/json";
  }
  if (ep.auth && state.sendToken && state.token) headers.Authorization = "Bearer " + state.token;

  const path = fullPath(ep);
  btn.classList.add("loading");
  const started = performance.now();
  let result;
  try {
    const response = await fetch(API + path, { method: ep.method, headers, body });
    const text = await response.text();
    result = {
      status: response.status,
      statusText: response.statusText,
      headers: [...response.headers.entries()],
      body: text,
      size: new Blob([text]).size
    };
  } catch (e) {
    result = {
      status: 0,
      statusText: "",
      headers: [],
      body: JSON.stringify({ proxyError: true, title: "Server del tester non raggiungibile", detail: String(e) }),
      size: 0
    };
  }
  result.ms = Math.round(performance.now() - started);
  result.method = ep.method;
  result.path = path;
  result.id = ep.id;
  result.at = Date.now();
  btn.classList.remove("loading");

  if (ep.id === "login" && result.status === 200) {
    const data = tryJson(result.body);
    if (data && data.accessToken) {
      setToken(data.accessToken);
      toast("Login riuscito, token salvato.");
    }
  }

  state.responses[ep.id] = result;
  state.history.unshift(result);
  state.history = state.history.slice(0, 40);
  store.set("history", state.history.map((h) => ({ ...h, body: h.body && h.body.length > 20000 ? h.body.slice(0, 20000) : h.body })));
  renderHistory();
  renderResponse();
  renderCursorHelper();
  if (result.status === 502 || result.status === 0) setBackend(false);
  else setBackend(true);
}

function shellQuote(s) {
  return "'" + String(s).replace(/'/g, "'\\''") + "'";
}

function buildCurl() {
  const ep = current();
  const parts = [`curl -i -X ${ep.method} ${shellQuote(state.backend + fullPath(ep))}`];
  if (ep.auth && state.sendToken && state.token) parts.push(`-H ${shellQuote("Authorization: Bearer " + state.token)}`);
  if (hasBody(ep)) {
    parts.push(`-H 'Content-Type: application/json'`);
    const raw = $("#bodyRaw").value;
    let compact = raw;
    try {
      compact = JSON.stringify(JSON.parse(raw));
    } catch {}
    parts.push(`-d ${shellQuote(compact)}`);
  }
  return parts.join(" \\\n  ");
}

async function copy(text, message) {
  try {
    await navigator.clipboard.writeText(text);
    toast(message);
  } catch {
    toast("Copia non riuscita.");
  }
}

let toastTimer;
function toast(message) {
  const el = $("#toast");
  el.textContent = message;
  el.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.remove("show"), 2200);
}

function setBackend(online) {
  const pill = $("#backendPill");
  pill.classList.toggle("online", online);
  pill.classList.toggle("offline", !online);
  $("#backendLabel").textContent = online ? state.backend.replace(/^https?:\/\//, "") : "backend offline";
}

async function ping() {
  try {
    const res = await fetch(API + "/users/me", { headers: { Accept: "application/json" } });
    setBackend(res.status !== 502);
  } catch {
    setBackend(false);
  }
}

function openMenu() {
  $("#sidebar").classList.add("open");
  $("#backdrop").classList.add("show");
}

function closeMenu() {
  $("#sidebar").classList.remove("open");
  $("#backdrop").classList.remove("show");
}

function onFieldInput(target) {
  const ep = current();
  const vals = valuesFor(ep);
  if (target.dataset.field) {
    vals[target.dataset.field] = target.value;
  } else if (target.dataset.sport) {
    const row = target.closest(".sport-row");
    const item = vals.sports[Number(row.dataset.index)];
    item[target.dataset.sport] = target.type === "checkbox" ? target.checked : target.value;
  } else {
    return false;
  }
  saveValues();
  renderUrl();
  renderBodyEditor();
  return true;
}

function bindEvents() {
  $("#nav").addEventListener("click", (e) => {
    const item = e.target.closest(".nav-item");
    if (item) select(item.dataset.id);
  });

  $("#menuBtn").addEventListener("click", () => ($("#sidebar").classList.contains("open") ? closeMenu() : openMenu()));
  $("#backdrop").addEventListener("click", closeMenu);
  $("#tokenPill").addEventListener("click", () => { if (!state.token) select("login"); });

  const req = $("#requestCard");

  req.addEventListener("input", (e) => {
    if (e.target.id === "bodyRaw") {
      state.bodyDirty = true;
      $("#dirtyTag").hidden = false;
      validateJson();
      return;
    }
    onFieldInput(e.target);
  });

  req.addEventListener("change", (e) => {
    if (e.target.id === "sendToken") {
      state.sendToken = e.target.checked;
      renderAuthRow();
      return;
    }
    if (e.target.dataset.sport) onFieldInput(e.target);
  });

  req.addEventListener("submit", (e) => {
    e.preventDefault();
    send();
  });

  req.addEventListener("click", (e) => {
    const t = e.target.closest("button");
    if (!t) return;
    const ep = current();
    const vals = valuesFor(ep);
    if (t.id === "sendBtn") send();
    else if (t.id === "addSport") {
      const used = new Set((vals.sports || []).map((s) => s.sportType));
      vals.sports = vals.sports || [];
      vals.sports.push({ sportType: SPORTS.find((s) => !used.has(s)) || SPORTS[0], yearsPracticed: "1", isCompeting: false });
      saveValues();
      renderSports();
      renderBodyEditor();
    } else if (t.dataset.remove !== undefined) {
      vals.sports.splice(Number(t.dataset.remove), 1);
      saveValues();
      renderSports();
      renderBodyEditor();
    } else if (t.dataset.peek) {
      const input = document.getElementById(t.dataset.peek);
      input.type = input.type === "password" ? "text" : "password";
    } else if (t.id === "regenBody") {
      state.bodyDirty = false;
      renderBodyEditor();
    } else if (t.id === "resetFields") {
      delete state.values[ep.id];
      saveValues();
      renderRequest();
    } else if (t.id === "copyCurl") {
      copy(buildCurl(), "Comando cURL copiato.");
    } else if (t.id === "cursorReset") {
      vals.lastCreatedAt = "";
      vals.lastId = "";
      saveValues();
      renderRequest();
      send();
    } else if (t.id === "cursorNext") {
      const data = tryJson(state.responses.recentpostscursor?.body);
      if (!data?.nextCursor) return;
      vals.lastCreatedAt = data.nextCursor.createdAt;
      vals.lastId = String(data.nextCursor.id);
      saveValues();
      renderRequest();
      send();
    }
  });

  $("#responseCard").addEventListener("click", (e) => {
    const t = e.target.closest("button");
    if (!t) return;
    if (t.dataset.tab) {
      state.activeTab = t.dataset.tab;
      renderResponse();
    } else if (t.id === "copyResp") {
      const res = state.responses[state.currentId];
      const data = tryJson(res.body);
      copy(data ? JSON.stringify(data, null, 2) : res.body, "Risposta copiata.");
    }
  });

  $("#sessionCard").addEventListener("click", (e) => {
    const t = e.target.closest("button");
    if (!t) return;
    if (t.dataset.goto) select(t.dataset.goto);
    else if (t.id === "logout") {
      setToken(null);
      toast("Token rimosso.");
    } else if (t.id === "copyToken") copy(state.token, "Token copiato.");
    else if (t.id === "showClaims") {
      const info = tokenInfo();
      state.responses[state.currentId] = {
        status: 200, statusText: "JWT claims", ms: 0, method: "JWT", path: "decoded",
        headers: [["content-type", "application/json"]],
        body: JSON.stringify(info.payload), size: JSON.stringify(info.payload).length
      };
      state.activeTab = "body";
      renderResponse();
      closeMenu();
    } else if (t.id === "usePasted") {
      const value = $("#pasteToken").value.trim().replace(/^Bearer\s+/i, "");
      if (!value) return;
      if (!decodeJwt(value)) {
        toast("Non sembra un JWT valido.");
        return;
      }
      setToken(value);
      toast("Token impostato.");
    }
  });

  $("#historyList").addEventListener("click", (e) => {
    const t = e.target.closest(".history-item");
    if (!t) return;
    const h = state.history[Number(t.dataset.history)];
    state.responses[h.id] = h;
    state.activeTab = "body";
    select(h.id);
  });

  $("#clearHistory").addEventListener("click", () => {
    state.history = [];
    store.set("history", []);
    renderHistory();
  });

  document.addEventListener("keydown", (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key === "Enter") {
      e.preventDefault();
      send();
    }
    if (e.key === "Escape") closeMenu();
  });
}

function tick() {
  renderTokenPill();
  const exp = $("#sessionExp");
  const info = tokenInfo();
  if (exp && info) exp.textContent = formatRemaining(info.remaining);
  if (current().auth) {
    const row = $("#authRow span:last-child");
    if (row && info && state.sendToken) renderAuthRow();
  }
}

async function init() {
  try {
    const res = await fetch("/__config");
    const cfg = await res.json();
    if (cfg.backend) state.backend = cfg.backend;
  } catch {}
  bindEvents();
  renderNav();
  renderRequest();
  renderResponse();
  renderSession();
  renderTokenPill();
  renderHistory();
  ping();
  setInterval(ping, 15000);
  setInterval(tick, 1000);
}

init();
