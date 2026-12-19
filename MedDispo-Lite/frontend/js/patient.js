// Espace patient : recherche de médicaments, filtre par région (24 gouvernorats), disponibilité par pharmacie
let meds = [], sel = null;
const R = $("#meds"), P = $("#pharm"), V = $("#ville"), G = $("#garde");
const fail = (el, e) => { el.innerHTML = `<p class="info err">${esc(e.message)}</p>`; };

async function chercher(e) {
  if (e) e.preventDefault();
  sel = null; P.innerHTML = ""; R.innerHTML = '<p class="info">Recherche en cours…</p>';
  try {
    meds = await api.medicaments($("#nom").value.trim());
    R.innerHTML = meds.length ? meds.map(m => `<article class="card"><h3>${esc(m.nom)} ${esc(m.dosage)}</h3>
      <p>${esc(m.forme)}<br>${esc(m.codeAMM)}</p>
      <button class="btn sm" data-id="${esc(m.id)}">Voir les pharmacies</button>
      <a class="btn sm ghost" href="/pages/details-medicament.html?id=${encodeURIComponent(m.id)}&nom=${encodeURIComponent(m.nom)}">Détails</a></article>`).join("")
      : '<p class="info">Aucun médicament ne correspond. Vérifiez l’orthographe ou essayez un autre nom.</p>';
  } catch (err) { fail(R, err); }
}

async function pharmacies() {
  if (!sel) return;
  P.innerHTML = '<p class="info">Chargement des pharmacies…</p>';
  try {
    // Le REST renvoie les pharmacies avec leur quantité (0 = rupture), les plus fournies d'abord
    const l = await api.pharmacies(V.value, sel.id, G.checked ? true : undefined);
    const dispo = l.filter(p => p.quantite > 0).length;
    const lieu = V.value ? " à " + esc(V.value) : " en Tunisie";
    P.innerHTML = `<h2 style="margin-top:36px">Pharmacies pour ${esc(sel.nom)} ${esc(sel.dosage)}</h2>` + (l.length
      ? `<p class="hint"><b>${dispo}</b> disponible${dispo > 1 ? "s" : ""}, <b>${l.length - dispo}</b> en rupture${esc(lieu)}${G.checked ? " (pharmacies de garde)" : ""}.</p><div class="grid">${l.map(pharmCard).join("")}</div>`
      : `<p class="info">Aucune pharmacie${G.checked ? " de garde" : ""} ne référence ce médicament${lieu}.</p>`);
  } catch (err) { fail(P, err); }
}

// Les 24 gouvernorats sont toujours proposés, même si une région n'a pas (encore) de pharmacie
REGIONS.forEach(v => V.add(new Option(v, v)));

R.addEventListener("click", e => {
  const b = e.target.closest("button[data-id]");
  if (b) { sel = meds.find(m => String(m.id) === b.dataset.id); pharmacies(); P.scrollIntoView({ behavior: "smooth", block: "start" }); }
});
$("#f").addEventListener("submit", chercher);
V.addEventListener("change", pharmacies);
G.addEventListener("change", pharmacies);
chercher();
