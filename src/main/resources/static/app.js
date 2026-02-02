const $ = (id) => {
  const el = document.getElementById(id);
  if (!el) console.warn(`[UI] Missing element #${id}`);
  return el;
};

const state = {
  stationId: "S1",
  parameter: "pH",
  status: "OPEN",
  search: "",
  alerts: new Map(),
  audit: [],
  stomp: null,
};


function toast(msg) {
  const t = $("toast");
  t.textContent = msg;
  t.classList.remove("hidden");
  setTimeout(() => t.classList.add("hidden"), 2200);
}

function log(msg) {
  const box = $("logBox");
  const line = `[${new Date().toLocaleTimeString()}] ${msg}`;
  box.textContent = line + "\n" + box.textContent;
}

function formatTs(ts) {
  try { return new Date(Number(ts)).toLocaleString(); } catch { return String(ts); }
}

function setView(view) {
  const titles = {
    alerts: ["Alertas", "REST + Realtime (WebSocket)"],
    strategy: ["Estrategia", "Configura Strategy desde BD"],
    simulator: ["Simulador", "Genera mediciones/anomalías desde UI"],
    audit: ["Auditoría", "Ejecuciones auditadas del CommandBus"],
    about: ["Patrones", "Resumen listo para diapositivas"],
  };

  document.querySelectorAll(".nav-btn").forEach(b => {
    b.classList.toggle("active", b.dataset.view === view);
  });

  document.querySelectorAll(".view").forEach(v => v.classList.add("hidden"));
  $(`view-${view}`).classList.remove("hidden");

  $("viewTitle").textContent = titles[view][0];
  $("viewSubtitle").textContent = titles[view][1];

  // UX: al entrar a Auditoría, carga automáticamente
  if (view === "audit") {
    loadAudit().catch(err => {
      toast("Error cargando auditoría");
      log("ERROR audit: " + err.message);
    });
  }
}

document.addEventListener("click", (e) => {
  const btn = e.target.closest(".nav-btn");
  if (!btn) return;
  setView(btn.dataset.view);
});

async function apiGet(url) {
  const res = await fetch(url);
  if (!res.ok) throw new Error(`GET ${url} -> ${res.status}`);
  return res.json();
}

async function apiPost(url, body) {
  const res = await fetch(url, {
    method: "POST",
    headers: {"Content-Type":"application/json"},
    body: JSON.stringify(body),
  });
    if (!res.ok) {
    const txt = await res.text().catch(()=> "");
    throw new Error(`POST ${url} -> ${res.status} ${txt}`);
    }

  const ct = res.headers.get("content-type") || "";
  return ct.includes("application/json") ? res.json() : res.text();
}

/* =========================
   Alerts
========================= */
function applyClientFilter(arr) {
  const q = (state.search || "").trim().toLowerCase();
  if (!q) return arr;
  return arr.filter(a =>
    (a.id || "").toLowerCase().includes(q) ||
    (a.parameter || "").toLowerCase().includes(q) ||
    (a.stationId || "").toLowerCase().includes(q)
  );
}

function updateKpis(arr) {
  const open = arr.filter(a => a.status === "OPEN").length;
  const ack = arr.filter(a => a.status === "ACKED").length;
  $("kpiCount").textContent = String(arr.length);
  $("kpiOpen").textContent = String(open);
  $("kpiAck").textContent = String(ack);
}
function updateSeverityBars(arr) {
  const counts = { LOW:0, MEDIUM:0, HIGH:0, CRITICAL:0 };

  for (const a of arr) {
    const s = (a.severity || "LOW").toUpperCase();
    if (counts[s] !== undefined) counts[s]++;
  }

  const max = Math.max(1, counts.LOW, counts.MEDIUM, counts.HIGH, counts.CRITICAL);

  const set = (key) => {
    const c = counts[key];
    const pct = Math.round((c / max) * 100);
    const bar = document.getElementById(`bar${key}`);
    const label = document.getElementById(`count${key}`);
    if (bar) bar.style.width = `${pct}%`;
    if (label) label.textContent = String(c);
  };

  set("LOW"); set("MEDIUM"); set("HIGH"); set("CRITICAL");
}

function renderAlerts() {
  const tbody = $("alertsTbody");
  tbody.innerHTML = "";

  const list = Array.from(state.alerts.values())
    .sort((a,b) => (b.ts||0) - (a.ts||0));

  const filtered = applyClientFilter(list);
  updateKpis(filtered);
  updateSeverityBars(filtered);


  for (const a of filtered) {
    const tr = document.createElement("tr");
    const shortId = (a.id || "").slice(0, 8);
    const sev = (a.severity || "LOW");
    const status = (a.status || "OPEN");

    tr.innerHTML = `
      <td><span class="pill-id">${shortId}</span></td>
      <td>${a.stationId ?? "-"}</td>
      <td>${a.parameter ?? "-"}</td>
      <td><span class="sev ${sev}">${sev}</span></td>
      <td><span class="badge ${status === "OPEN" ? "warn" : "ok"}">${status}</span></td>
      <td>${formatTs(a.ts)}</td>
      <td>
        <button class="btn ${status === "OPEN" ? "" : "ghost"}"
                data-ack="${a.id}" ${status === "OPEN" ? "" : "disabled"}>
          ACK
        </button>
      </td>
    `;
    tbody.appendChild(tr);
  }
}

async function loadAlerts() {
  const stationId = state.stationId.trim();
  const status = state.status.trim();

  const params = new URLSearchParams();
  if (stationId) params.set("stationId", stationId);
  if (status) params.set("status", status);

  const data = await apiGet(`/alerts?${params.toString()}`);

  state.alerts.clear();
  for (const a of data) state.alerts.set(a.id, a);

  renderAlerts();
  log(`Cargadas ${data.length} alertas por REST`);
}

document.addEventListener("click", async (e) => {
  const btn = e.target.closest("[data-ack]");
  if (!btn) return;

  const alertId = btn.dataset.ack;
  log(`CLICK ACK -> ${alertId}`); // <-- agrega esto

  try {
    btn.disabled = true;
    await apiPost(`/alerts/${alertId}/ack`, { actorId: "admin" });
    toast("ACK enviado");
    log(`Command ACK -> ${alertId}`);

    // ✅ blindaje: recargar alertas por REST siempre
    await loadAlerts();

    // ✅ recargar auditoría si estás viéndola
    if (!$("view-audit").classList.contains("hidden")) {
      await loadAudit();
    }
  } catch (err) {
    btn.disabled = false;
    toast("Error enviando ACK");
    log(`ERROR ACK: ${err.message}`);
    console.error(err);
  }
});


/* =========================
   Strategy
========================= */
async function loadStrategy() {
  const stationId = state.stationId.trim();
  const parameter = state.parameter;
    $("strategyParamBadge").textContent = parameter;

  const data = await apiGet(`/admin/strategies?stationId=${encodeURIComponent(stationId)}&parameter=${encodeURIComponent(parameter)}`);
  $("strategyBox").textContent = JSON.stringify(data, null, 2);
  log("Strategy cargada por REST");
}

async function saveStrategy() {
  const stationId = state.stationId.trim();
  const parameter = state.parameter;
    $("strategyParamBadge").textContent = parameter;

  const strategy = $("strategySelect").value;

  const min = Number($("minInput").value);
  const max = Number($("maxInput").value);
  const windowSize = Number($("windowInput").value);

  const body = { stationId, parameter, strategy, cfg: { min, max, windowSize } };

  await apiPost("/admin/strategies", body);
  toast("Strategy guardada");
  log(`Strategy saved -> ${strategy} for ${stationId}/${parameter}`);
  await loadStrategy();
}

/* =========================
   Simulator
========================= */
async function sendMeasurement(isAnomaly) {
  const stationId = state.stationId.trim();
  const sensorId = $("sensorInput")?.value?.trim();
  const parameter = state.parameter;

  if (!sensorId) {
    toast("Falta sensorId");
    log("ERROR: sensorId vacío");
    return;
  }

  const value = isAnomaly ? 9.5 : Number($("valueInput")?.value);
  const body = { stationId, sensorId, parameter, value, ts: Date.now() };

  try {
    log(`POST /measurements -> ${JSON.stringify(body)}`);
    const res = await apiPost("/measurements", body);
    $("simResponseBox").textContent = JSON.stringify(res, null, 2);
    log(`OK measurement id=${res?.id ?? "?"}`);

    // ✅ esperar un poquito para que el backend cree la alerta
    await new Promise(r => setTimeout(r, 250));

    // ✅ fallback confiable: siempre recargar por REST
    const before = state.alerts.size;
    await loadAlerts();
    const after = state.alerts.size;
    log(`Refresco REST: ${before} -> ${after} alertas (map)`);

    setView("alerts");
    toast(isAnomaly ? "Anomalía enviada (y recargada)" : "Medición enviada (y recargada)");
  } catch (err) {
    toast("Error al enviar");
    log(`ERROR sendMeasurement: ${err.message}`);
    console.error(err);
  }
}


/* =========================
   Audit
========================= */
function renderAudit() {
  const tbody = $("auditTbody");
  tbody.innerHTML = "";

  for (const a of state.audit) {
    const tr = document.createElement("tr");
    const ok = a.success ? "ok" : "bad";
    tr.innerHTML = `
      <td>${formatTs(a.ts)}</td>
      <td><span class="pill-id">${(a.commandName || "").slice(0, 18)}</span></td>
      <td>${a.actorId ?? "-"}</td>
      <td><span class="badge ${ok === "ok" ? "ok" : "bad"}">${a.success ? "YES" : "NO"}</span></td>
      <td class="muted">${(a.payload || "").slice(0, 120)}</td>
    `;
    tbody.appendChild(tr);
  }
}

async function loadAudit() {
  const data = await apiGet("/audit");
  state.audit = Array.isArray(data) ? data : [];
  renderAudit();
  log(`Auditoría cargada: ${state.audit.length} registros`);
}

/* =========================
   WebSocket
========================= */
function connectWS() {
  const badge = $("wsBadge");
  const sock = new SockJS("/ws");
  const stomp = Stomp.over(sock);
  stomp.debug = null;

  badge.className = "badge warn";
  badge.textContent = "conectando…";

  stomp.connect({}, async () => {
    state.stomp = stomp;
    badge.className = "badge ok";
    badge.textContent = "conectado";
    log("WebSocket conectado (STOMP)");

    stomp.subscribe("/topic/alerts", msg => {
      const a = JSON.parse(msg.body);
      state.alerts.set(a.id, a);
      $("lastAlertTs").textContent = formatTs(a.ts);
      renderAlerts();
      toast("Nueva alerta (realtime)");
      log(`WS /topic/alerts -> ${a.id}`);
    });

    stomp.subscribe("/topic/alerts/ack", msg => {
      const id = msg.body.replaceAll('"', "");
      const a = state.alerts.get(id);
      if (a) {
        a.status = "ACKED";
        state.alerts.set(id, a);
        renderAlerts();
      }
      toast("ACK realtime");
      log(`WS /topic/alerts/ack -> ${id}`);
    });

  }, (err) => {
    badge.className = "badge bad";
    badge.textContent = "error";
    log("WebSocket ERROR: " + JSON.stringify(err));
  });
}

/* =========================
   Bind UI
========================= */
function bindUI() {
  $("stationInput").addEventListener("input", (e) => {
    state.stationId = e.target.value;
    $("sidebarStation").textContent = state.stationId || "—";
  });

  $("refreshBtn").addEventListener("click", async () => {
    try {
      await loadAlerts();
      toast("Recargado");
    } catch (err) {
      toast("Error recargando");
      log("ERROR refresh: " + err.message);
    }
  });

  $("statusSelect").addEventListener("change", (e) => {
    state.status = e.target.value;
  });

  $("searchInput").addEventListener("input", (e) => {
    state.search = e.target.value;
    renderAlerts();
  });

  $("applyFiltersBtn").addEventListener("click", async () => {
    try { await loadAlerts(); toast("Filtros aplicados"); }
    catch (err) { toast("Error"); log("ERROR filters: " + err.message); }
  });

  $("clearBtn").addEventListener("click", () => {
    $("searchInput").value = "";
    state.search = "";
    renderAlerts();
  });

  $("saveStrategyBtn").addEventListener("click", async () => {
    try { await saveStrategy(); }
    catch (err) { toast("Error guardando Strategy"); log("ERROR strategy save: " + err.message); }
  });

  $("loadStrategyBtn").addEventListener("click", async () => {
    try { await loadStrategy(); toast("Strategy cargada"); }
    catch (err) { toast("Error cargando Strategy"); log("ERROR strategy load: " + err.message); }
  });

  $("sendMeasurementBtn").addEventListener("click", async () => {
    try { await sendMeasurement(false); }
    catch (err) { toast("Error enviando"); log("ERROR measurement: " + err.message); }
  });

  $("sendAnomalyBtn").addEventListener("click", async () => {
    try { await sendMeasurement(true); }
    catch (err) { toast("Error anomalía"); log("ERROR anomaly: " + err.message); }
  });

  $("auditReloadBtn").addEventListener("click", async () => {
    try { await loadAudit(); toast("Auditoría recargada"); }
    catch (err) { toast("Error auditoría"); log("ERROR audit: " + err.message); }
  });

  $("auditClearBtn").addEventListener("click", () => {
    state.audit = [];
    renderAudit();
    toast("Tabla limpiada");
  });
  const globalParam = $("globalParamSelect");
globalParam.addEventListener("change", async (e) => {
  state.parameter = e.target.value;
  $("strategyParamBadge").textContent = state.parameter;
  $("simParamBadge").textContent = state.parameter;
  toast(`Parameter: ${state.parameter}`);
  log(`Parameter set -> ${state.parameter}`);

  // opcional: al cambiar parámetro, recarga Strategy actual (si estás en vista strategy)
  if (!$("view-strategy").classList.contains("hidden")) {
    try { await loadStrategy(); } catch {}
  }
});

}

window.addEventListener("DOMContentLoaded", async () => {
  setView("alerts");
  bindUI();
  connectWS();

  try { await loadAlerts(); }
  catch (err) { log("ERROR loadAlerts: " + err.message); }

  // precarga de strategy box para que no esté vacío cuando entres
const sb = $("strategyBox");
if (sb) sb.textContent = "{}";

const sp = $("strategyParamBadge");
if (sp) sp.textContent = state.parameter;

const sim = $("simParamBadge");
if (sim) sim.textContent = state.parameter;


});
