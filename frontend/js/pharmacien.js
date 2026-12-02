// Espace pharmacien : consultation et gestion du stock d'une pharmacie
let rows = [], cible = null;
const S = $("#stock"), SEL = $("#pharmacie");
const idPh = () => SEL.value;

async function charger() {
  S.innerHTML = '<p class="info">Chargement du stock…</p>';
  try { rows = await api.stocks(idPh()); afficher(); }
  catch (e) { rows = []; $("#kpi").innerHTML = ""; S.innerHTML = `<p class="info err">${esc(e.message)}</p>`; }
}

function afficher() {
  const q = $("#q").value.trim().toLowerCase();
  const l = rows.filter(r => (r.medicament.nom || "").toLowerCase().includes(q));
  $("#kpi").innerHTML = `<span><b>${rows.length}</b> médicaments</span><span><b>${rows.filter(r => r.quantite === 0).length}</b> en rupture</span>`;
  S.innerHTML = l.length ? `<table><thead><tr><th>Médicament</th><th>Forme</th><th>Quantité</th><th>État</th><th>Actions</th></tr></thead><tbody>${l.map(r => `<tr>
    <td>${esc(r.medicament.nom)} ${esc(r.medicament.dosage)}</td><td>${esc(r.medicament.forme)}</td><td>${esc(r.quantite)}</td><td>${badge(r.quantite)}</td>
    <td><button class="btn sm" data-a="edit" data-id="${esc(r.medicament.id)}">Modifier</button>
    <button class="btn sm ghost" data-a="dep" data-id="${esc(r.medicament.id)}">Dépannage</button>
    <button class="btn sm danger" data-a="del" data-id="${esc(r.medicament.id)}">Supprimer</button></td></tr>`).join("")}</tbody></table>`
    : `<p class="info">${rows.length ? "Aucun médicament ne correspond à cette recherche." : "Le stock est vide. Ajoutez un médicament avec le formulaire ci-dessous."}</p>`;
}

async function agir(promesse, ok) {
  try { await promesse; toast(ok); await charger(); } catch (e) { toast(e.message, "err"); }
}

S.addEventListener("click", async e => {
  const b = e.target.closest("button[data-a]"); if (!b) return;
  cible = rows.find(r => String(r.medicament.id) === b.dataset.id); if (!cible) return;
  const nom = cible.medicament.nom;
  if (b.dataset.a === "edit") { $("#editT").textContent = "Modifier " + nom; $("#editQte").value = cible.quantite; $("#dlgEdit").showModal(); }
  if (b.dataset.a === "del") { $("#delT").textContent = `Retirer « ${nom} » du stock de cette pharmacie ?`; $("#dlgDel").showModal(); }
  if (b.dataset.a === "dep") {
    const v = prompt(`Quantité à envoyer en dépannage pour ${nom} ?`); if (v === null) return;
    const n = Number(v);
    if (!Number.isInteger(n) || n <= 0) return toast("Saisissez un entier supérieur à 0.", "err");
    try { const ok = await soap.verifierDepannage(cible.medicament.codeAMM, n); toast(ok ? "Dépannage autorisé." : "Dépannage non autorisé.", ok ? "" : "err"); }
    catch (err) { toast(err.message, "err"); }
  }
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
  agir(api.addStock(idPh(), $("#addMed").value, n), "Médicament ajouté au stock.");
});

SEL.addEventListener("change", charger);
$("#q").addEventListener("input", afficher);

(async () => {
  try {
    const [ph, md] = await Promise.all([api.pharmacies("", ""), api.medicaments("")]);
    SEL.innerHTML = ph.map(p => `<option value="${esc(p.id)}">${esc(p.nom)} (${esc(p.ville)})</option>`).join("");
    $("#addMed").innerHTML = md.map(m => `<option value="${esc(m.id)}">${esc(m.nom)} ${esc(m.dosage)}</option>`).join("");
    if (ph.length) charger(); else S.innerHTML = '<p class="info">Aucune pharmacie disponible.</p>';
  } catch (e) { S.innerHTML = `<p class="info err">${esc(e.message)}</p>`; }
})();
