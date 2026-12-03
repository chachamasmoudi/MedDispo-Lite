// Appels REST centralisés. Contrat : GET /api/medicaments?nom=, GET /api/pharmacies?ville=&medicament=,
// GET|POST /api/pharmacies/{id}/stocks, PUT|DELETE /api/pharmacies/{id}/stocks/{medId}
const CONFIG = { API: "/api", SOAP: "/soap", TIMEOUT: 8000 };   // URLs : voir server.js pour les cibles réelles

// Mode données fictives (tests visuels) : ajouter ?mock=1 à une URL pour l'activer, ?mock=0 pour le couper
const _m = new URLSearchParams(location.search).get("mock");
if (_m !== null) localStorage.setItem("mock", _m);
const MOCK = localStorage.getItem("mock") === "1";

class ApiError extends Error { constructor(m, status) { super(m); this.status = status; } }
const MSG = { 400: "Données invalides.", 404: "Ressource introuvable.", 409: "Ce médicament est déjà dans le stock.", 500: "Erreur interne du serveur." };

async function http(method, path, body) {
  const c = new AbortController(), t = setTimeout(() => c.abort(), CONFIG.TIMEOUT);
  try {
    const r = await fetch(CONFIG.API + path, { method, signal: c.signal,
      headers: { Accept: "application/json", ...(body ? { "Content-Type": "application/json" } : {}) },
      body: body ? JSON.stringify(body) : undefined });
    if (!r.ok) throw new ApiError(MSG[r.status] || "Erreur serveur (" + r.status + ").", r.status);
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

// --- Données fictives (copie du jeu de données SQL) ---
const DB = {
  m: "Paracetamol,500,COMPRIME;Amoxicilline,1000,GELULE;Ibuprofene,400,COMPRIME;Metformine,850,COMPRIME;Amlodipine,5,COMPRIME;Omeprazole,20,GELULE;Salbutamol,2,SIROP;Ceftriaxone,1000,INJECTABLE;Diclofenac,1,POMMADE;Atorvastatine,20,COMPRIME"
    .split(";").map((s, i) => { const [nom, d, forme] = s.split(","); return { id: i + 1, codeAMM: "AMM-1000" + String(i + 1).padStart(2, "0"), nom, dosage: +d, forme }; }),
  p: "Pharmacie Centrale,Sfax,74000001,0;Pharmacie El Amel,Sfax,74000002,1;Pharmacie Ibn Sina,Tunis,71000003,0;Pharmacie Hammam,Sousse,73000004,0;Pharmacie Ennour,Sfax,74000005,0"
    .split(";").map((s, i) => { const [nom, ville, telephone, g] = s.split(","); return { id: i + 1, nom, ville, telephone, deGarde: g === "1" }; }),
  s: "1-1-50 1-2-0 1-4-12 1-5-8 2-1-30 2-2-15 2-3-20 2-6-10 3-1-100 3-4-0 3-7-6 3-8-4 4-3-25 4-5-0 4-9-9 4-10-14 5-4-40 5-5-22 5-10-0 5-6-7"
    .split(" ").map((s, i) => { const [ph, md, q] = s.split("-").map(Number); return { id: i + 1, ph, md, q }; })
};
const sleep = () => new Promise(r => setTimeout(r, 250));
const mock = {
  async medicaments(nom) { await sleep(); return DB.m.filter(m => m.nom.toLowerCase().includes(nom.toLowerCase())); },
  async pharmacies(ville, med) {
    await sleep();
    return DB.p.filter(p => !ville || p.ville === ville).flatMap(p => {
      if (!med) return [p];
      const s = DB.s.find(s => s.ph === p.id && DB.m[s.md - 1].nom === med);
      return s ? [{ ...p, quantite: s.q }] : [];
    });
  },
  async stocks(id) { await sleep(); return DB.s.filter(s => s.ph === id).map(s => ({ id: s.id, medicament: DB.m[s.md - 1], quantite: s.q })); },
  async add(id, medId, q) {
    await sleep();
    if (DB.s.some(s => s.ph === id && s.md === medId)) throw new ApiError(MSG[409], 409);
    DB.s.push({ id: DB.s.length + 1, ph: id, md: medId, q });
  },
  async set(id, medId, q) { await sleep(); const s = DB.s.find(s => s.ph === id && s.md === medId); if (!s) throw new ApiError(MSG[404], 404); s.q = q; },
  async del(id, medId) { await sleep(); DB.s = DB.s.filter(s => !(s.ph === id && s.md === medId)); }
};

const qs = o => Object.entries(o).map(([k, v]) => k + "=" + encodeURIComponent(v ?? "")).join("&");
const api = {
  medicaments: nom => MOCK ? mock.medicaments(nom || "") : http("GET", "/medicaments?" + qs({ nom })).then(list),
  // Le paramètre "medicament" reçoit le NOM du médicament : à adapter ici si le REST attend l'id ou le code AMM
  pharmacies: (ville, medicament) => MOCK ? mock.pharmacies(ville, medicament) : http("GET", "/pharmacies?" + qs({ ville, medicament })).then(list),
  stocks: id => MOCK ? mock.stocks(+id) : http("GET", `/pharmacies/${id}/stocks`).then(list).then(r => r.map(stockRow)),
  // Corps JSON supposé (forme de l'entité Stock) : POST { medicament: { id }, quantite } ; PUT { quantite }
  addStock: (id, medId, quantite) => MOCK ? mock.add(+id, +medId, quantite) : http("POST", `/pharmacies/${id}/stocks`, { medicament: { id: +medId }, quantite }),
  setStock: (id, medId, quantite) => MOCK ? mock.set(+id, +medId, quantite) : http("PUT", `/pharmacies/${id}/stocks/${medId}`, { quantite }),
  delStock: (id, medId) => MOCK ? mock.del(+id, +medId) : http("DELETE", `/pharmacies/${id}/stocks/${medId}`)
};
