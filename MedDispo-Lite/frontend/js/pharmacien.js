// Espace pharmacien : consultation et gestion du stock d'une pharmacie, ajout, modification, suppression, dépannage
let rows = [], cible = null, toutes = [], maxCatalogue = null;
const S = $("#stock"), SEL = $("#pharmacie"), REG = $("#region");
const idPh = () => SEL.value;
const pharmCourante = () => toutes.find(p => String(p.id) === idPh());

async function charger() {
  S.innerHTML = '<p class="info">Chargement du stock…</p>';
  try { rows = await api.stocks(idPh()); afficher(); }
  catch (e) { rows = []; $("#kpi").innerHTML = ""; S.innerHTML = `<p class="info err">${esc(e.message)}</p>`; }
}

// Remplit la liste « Ma pharmacie » selon la région choisie, puis charge son stock
function remplirPharmacies() {
  const l = toutes.filter(p => !REG.value || p.ville === REG.value);
  SEL.innerHTML = l.map(p => `<option value="${esc(p.id)}">${esc(p.nom)}${REG.value ? "" : " (" + esc(p.ville) + ")"}</option>`).join("");
  if (l.length) charger();
  else { rows = []; $("#kpi").innerHTML = ""; S.innerHTML = '<p class="info">Aucune pharmacie dans cette région.</p>'; }
}

function afficher() {
  const q = $("#q").value.trim().toLowerCase();
  const l = rows.filter(r => (r.medicament.nom || "").toLowerCase().includes(q));
  const ph = pharmCourante();
  $("#kpi").innerHTML = `<span><b>${rows.length}</b> médicaments</span><span><b>${rows.filter(r => r.quantite === 0).length}</b> en rupture</span>`
    + (ph ? `<span>${esc(ph.ville)}${ph.deGarde ? " · <b>de garde</b>" : ""}</span>` : "");
  S.innerHTML = l.length ? `<table><thead><tr><th>Médicament</th><th>Forme</th><th>Quantité</th><th>État</th><th>Actions</th></tr></thead><tbody>${l.map(r => `<tr>
    <td>${esc(r.medicament.nom)} ${esc(r.medicament.dosage)}</td><td>${esc(r.medicament.forme)}</td><td>${esc(r.quantite)}</td><td>${badge(r.quantite)}</td>
    <td><button class="btn sm" data-a="edit" data-id="${esc(r.medicament.id)}">Modifier</button>
    <button class="btn sm ghost" data-a="dep" data-id="${esc(r.medicament.id)}"${r.quantite === 0 ? ' disabled title="Stock à 0 : rien à envoyer"' : ""}>Dépannage</button>
    <button class="btn sm danger" data-a="del" data-id="${esc(r.medicament.id)}">Supprimer</button></td></tr>`).join("")}</tbody></table>`
    : `<p class="info">${rows.length ? "Aucun médicament ne correspond à cette recherche." : "Le stock est vide. Ajoutez un médicament avec le formulaire ci-dessous."}</p>`;
}

async function agir(promesse, ok, erreurs = {}) {
  try { await promesse; toast(ok); await charger(); }
  catch (e) { toast(erreurs[e.status] || e.message, "err"); }
}

// Dépannage : cette pharmacie envoie `n` unités à une autre. Le catalogue officiel (SOAP) fixe le maximum autorisé,
// le service REST fait le transfert (stock source -n, stock destination +n) en une seule transaction.
function ouvrirDepannage() {
  const ph = pharmCourante();
  const autres = toutes.filter(p => String(p.id) !== idPh())
    .sort((a, b) => (b.ville === ph.ville) - (a.ville === ph.ville) || a.ville.localeCompare(b.ville, "fr") || a.nom.localeCompare(b.nom, "fr"));
  maxCatalogue = null;
  $("#depT").textContent = `Dépannage : ${cible.medicament.nom} ${cible.medicament.dosage}`;
  $("#depDest").innerHTML = autres.map(p => `<option value="${esc(p.id)}">${esc(p.nom)} (${esc(p.ville)})</option>`).join("");
  const inp = $("#depQte"); inp.value = ""; inp.max = cible.quantite;
  $("#depInfo").textContent = `Stock disponible : ${cible.quantite}.`;
  $("#depErr").hidden = true;
  $("#dlgDep").showModal();
  soap.verifierMedicament(cible.medicament.codeAMM).then(r => {
    maxCatalogue = r.max; inp.max = Math.min(cible.quantite, r.max);
    $("#depInfo").textContent = `Stock disponible : ${cible.quantite}. Maximum autorisé par le catalogue officiel : ${r.max}.`;
  }).catch(() => { /* SOAP indisponible : le contrôle sera refait (et bloquant) à l'envoi */ });
}

S.addEventListener("click", e => {
  const b = e.target.closest("button[data-a]"); if (!b || b.disabled) return;
  cible = rows.find(r => String(r.medicament.id) === b.dataset.id); if (!cible) return;
  const nom = cible.medicament.nom;
  if (b.dataset.a === "edit") { $("#editT").textContent = "Modifier " + nom; $("#editQte").value = cible.quantite; $("#dlgEdit").showModal(); }
  if (b.dataset.a === "del") { $("#delT").textContent = `Retirer « ${nom} » du stock de cette pharmacie ?`; $("#dlgDel").showModal(); }
  if (b.dataset.a === "dep") ouvrirDepannage();
});

// Les erreurs du dépannage s'affichent DANS la fenêtre (un toast passerait derrière le fond sombre de la boîte de dialogue)
const depErreur = m => { const e = $("#depErr"); e.textContent = m; e.hidden = false; };

$("#dep").addEventListener("submit", async e => {
  e.preventDefault();
  $("#depErr").hidden = true;
  const n = Number($("#depQte").value), dest = $("#depDest").value, btn = $("#depOk");
  if (!Number.isInteger(n) || n <= 0) return depErreur("Saisissez un entier supérieur à 0.");
  if (n > cible.quantite) return depErreur(`Stock insuffisant : cette pharmacie n'a que ${cible.quantite} unité(s).`);
  if (maxCatalogue !== null && n > maxCatalogue) return depErreur(`Dépannage limité à ${maxCatalogue} unité(s) par le catalogue officiel.`);
  if (!dest) return depErreur("Choisissez la pharmacie destinataire.");
  btn.disabled = true;
  try {
    const autorise = await soap.verifierDepannage(cible.medicament.codeAMM, n);   // 1) règle métier : service SOAP
    if (!autorise) throw new Error("Dépannage non autorisé par le catalogue officiel.");
    await api.depannage(idPh(), dest, cible.medicament.id, n);                    // 2) transfert de stock : service REST
    $("#dlgDep").close();
    toast(`Dépannage effectué : ${n} unité(s) envoyée(s).`);
    await charger();
  } catch (err) { depErreur(err.message); }
  finally { btn.disabled = false; }
});

$("#edit").addEventListener("submit", e => {
  const n = Number($("#editQte").value);
  if (!Number.isInteger(n) || n < 0) { e.preventDefault(); return toast("La quantité doit être un entier positif ou nul.", "err"); }
  agir(api.setStock(idPh(), cible.medicament.id, n), "Quantité modifiée.");
});
$("#delOk").addEventListener("click", () => { $("#dlgDel").close(); agir(api.delStock(idPh(), cible.medicament.id), "Médicament supprimé du stock."); });
document.querySelectorAll("[data-close]").forEach(b => b.addEventListener("click", () => b.closest("dialog").close()));

$("#add").addEventListener("submit", e => {
  e.preventDefault();
  const n = Number($("#addQte").value);
  if (!Number.isInteger(n) || n < 0) return toast("La quantité doit être un entier positif ou nul.", "err");
  agir(api.addStock(idPh(), $("#addMed").value, n), "Médicament ajouté au stock.",
    { 409: "Ce médicament est déjà dans le stock de cette pharmacie : utilisez « Modifier »." });
});

SEL.addEventListener("change", charger);
REG.addEventListener("change", remplirPharmacies);
$("#q").addEventListener("input", afficher);

REGIONS.forEach(v => REG.add(new Option(v, v)));
(async () => {
  try {
    const [ph, md] = await Promise.all([api.pharmacies("", ""), api.medicaments("")]);
    toutes = ph;
    $("#addMed").innerHTML = md.map(m => `<option value="${esc(m.id)}">${esc(m.nom)} ${esc(m.dosage)}</option>`).join("");
    if (ph.length) remplirPharmacies(); else S.innerHTML = '<p class="info">Aucune pharmacie disponible.</p>';
  } catch (e) { S.innerHTML = `<p class="info err">${esc(e.message)}</p>`; }
})();
