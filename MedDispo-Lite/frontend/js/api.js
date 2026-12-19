// Appels REST centralisés. Contrat (voir aicha-rest/README.md) :
//   GET  /api/medicaments?nom=
//   GET  /api/pharmacies?ville=&deGarde=                      -> pharmacies
//   GET  /api/pharmacies?medicament={id}&ville=&ruptures=true -> pharmacies + "quantite" (0 = rupture)
//   GET|POST /api/pharmacies/{id}/stocks      PUT|DELETE /api/pharmacies/{id}/stocks/{medId}
//   POST /api/pharmacies/{id}/depannages      { destinationId, medicamentId, quantite }
const CONFIG = { API: "/api", SOAP: "/soap", TIMEOUT: 8000 };   // URLs : voir server.js pour les cibles réelles

// Mode données fictives (démo hors ligne) : ajouter ?mock=1 à une URL pour l'activer, ?mock=0 pour le couper
const _m = new URLSearchParams(location.search).get("mock");
try { if (_m !== null) localStorage.setItem("mock", _m); } catch { /* stockage indisponible : on ignore */ }
let MOCK = false;
try { MOCK = localStorage.getItem("mock") === "1"; } catch { MOCK = _m === "1"; }

class ApiError extends Error { constructor(m, status) { super(m); this.status = status; } }
const MSG = { 400: "Données invalides.", 404: "Ressource introuvable.", 409: "Opération impossible : conflit avec les données existantes.", 500: "Erreur interne du serveur." };

async function http(method, path, body) {
  const c = new AbortController(), t = setTimeout(() => c.abort(), CONFIG.TIMEOUT);
  try {
    const r = await fetch(CONFIG.API + path, { method, signal: c.signal,
      headers: { Accept: "application/json", ...(body ? { "Content-Type": "application/json" } : {}) },
      body: body ? JSON.stringify(body) : undefined });
    if (!r.ok) {
      // Le REST renvoie { status, message } pour 400/404/409 ; Tomcat renvoie une page HTML pour une URL inconnue ou un 405
      let msg = null;
      try { msg = (await r.json()).message; } catch { /* pas du JSON : message par défaut */ }
      throw new ApiError(msg || MSG[r.status] || "Erreur serveur (" + r.status + ").", r.status);
    }
    const txt = await r.text();
    return txt ? JSON.parse(txt) : null;
  } catch (e) {
    if (e instanceof ApiError) throw e;
    if (e.name === "AbortError") throw new ApiError("Le serveur ne répond pas (délai dépassé).", 0);
    if (e instanceof SyntaxError) throw new ApiError("Réponse du serveur invalide.", 0);
    throw new ApiError("Serveur injoignable. Vérifiez que le Backend est démarré.", 0);
  } finally { clearTimeout(t); }
}
const list = x => { if (!Array.isArray(x)) throw new ApiError("Réponse inattendue du serveur.", 0); return x; };
const stockRow = s => ({ id: s.id, medicament: s.medicament || {}, quantite: s.quantite });

// --- Mode démo : mêmes données que le SQL (fichier généré js/mock-data.js), modifiées en mémoire ---
const DB = typeof MOCK_DATA !== "undefined"
  ? { m: MOCK_DATA.m, p: MOCK_DATA.p, s: MOCK_DATA.s.map(x => ({ ...x })) }
  : { m: [], p: [], s: [] };
const sleep = () => new Promise(r => setTimeout(r, 250));
const mock = {
  async medicaments(nom) { await sleep(); return DB.m.filter(m => m.nom.toLowerCase().includes(nom.toLowerCase())).sort((a, b) => a.nom.localeCompare(b.nom, "fr")); },
  // Sans medId : les pharmacies. Avec medId : pharmacies + quantite, ruptures comprises (comme le vrai REST avec ruptures=true)
  async pharmacies(ville, medId, deGarde) {
    await sleep();
    const l = DB.p.filter(p => (!ville || p.ville.toLowerCase() === ville.toLowerCase()) && (deGarde === undefined || p.deGarde === deGarde));
    if (!medId) return l;
    return l.flatMap(p => { const s = DB.s.find(s => s.ph === p.id && s.md === +medId); return s ? [{ ...p, quantite: s.q }] : []; })
      .sort((a, b) => b.quantite - a.quantite || a.nom.localeCompare(b.nom, "fr"));
  },
  async stocks(id) { await sleep(); return DB.s.filter(s => s.ph === id).map(s => ({ id: s.id, medicament: DB.m[s.md - 1], quantite: s.q })).sort((a, b) => a.medicament.nom.localeCompare(b.medicament.nom, "fr")); },
  async add(id, medId, q) {
    await sleep();
    if (DB.s.some(s => s.ph === id && s.md === medId)) throw new ApiError("Ce médicament est déjà en stock dans cette pharmacie.", 409);
    DB.s.push({ id: DB.s.length + 1, ph: id, md: medId, q });
  },
  async set(id, medId, q) { await sleep(); const s = DB.s.find(s => s.ph === id && s.md === medId); if (!s) throw new ApiError(MSG[404], 404); s.q = q; },
  async del(id, medId) { await sleep(); DB.s = DB.s.filter(s => !(s.ph === id && s.md === medId)); },
  async depannage(id, destId, medId, q) {   // mêmes règles que POST /pharmacies/{id}/depannages
    await sleep();
    if (id === destId) throw new ApiError("La pharmacie destinataire doit être différente de la pharmacie source", 400);
    const src = DB.s.find(s => s.ph === id && s.md === medId);
    if (!src) throw new ApiError("Cette pharmacie n'a pas ce médicament en stock", 404);
    if (src.q < q) throw new ApiError(`Stock insuffisant : seulement ${src.q} unité(s) disponible(s)`, 409);
    src.q -= q;
    const dst = DB.s.find(s => s.ph === destId && s.md === medId);
    if (dst) dst.q += q; else DB.s.push({ id: DB.s.length + 1, ph: destId, md: medId, q });
  }
};

// Paramètres vides ignorés : "?ville=&medicament=" enverrait des chaînes vides au serveur (deGarde= serait lu comme "false")
const qs = o => Object.entries(o).filter(([, v]) => v !== undefined && v !== null && v !== "").map(([k, v]) => k + "=" + encodeURIComponent(v)).join("&");
const api = {
  medicaments: nom => MOCK ? mock.medicaments(nom || "") : http("GET", "/medicaments?" + qs({ nom })).then(list),
  // pharmacies(ville, medId, deGarde) : ville = nom de région ou "" ; medId = id du médicament ou "" ; deGarde = true ou undefined
  pharmacies: (ville, medId, deGarde) => MOCK ? mock.pharmacies(ville, medId, deGarde)
    : http("GET", "/pharmacies?" + qs({ ville, medicament: medId, deGarde, ruptures: medId ? true : undefined })).then(list),
  stocks: id => MOCK ? mock.stocks(+id) : http("GET", `/pharmacies/${id}/stocks`).then(list).then(r => r.map(stockRow)),
  addStock: (id, medId, quantite) => MOCK ? mock.add(+id, +medId, quantite) : http("POST", `/pharmacies/${id}/stocks`, { medicamentId: +medId, quantite }),
  setStock: (id, medId, quantite) => MOCK ? mock.set(+id, +medId, quantite) : http("PUT", `/pharmacies/${id}/stocks/${medId}`, { quantite }),
  delStock: (id, medId) => MOCK ? mock.del(+id, +medId) : http("DELETE", `/pharmacies/${id}/stocks/${medId}`),
  depannage: (id, destId, medId, quantite) => MOCK ? mock.depannage(+id, +destId, +medId, quantite)
    : http("POST", `/pharmacies/${id}/depannages`, { destinationId: +destId, medicamentId: +medId, quantite })
};
