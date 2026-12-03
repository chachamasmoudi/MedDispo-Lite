// Détails d'un médicament : données REST + informations du service SOAP + pharmacies disponibles
const prm = new URLSearchParams(location.search), F = $("#fiche"), P = $("#pharm");

(async () => {
  try {
    const m = (await api.medicaments(prm.get("nom") || "")).find(x => String(x.id) === prm.get("id"));
    if (!m) { F.innerHTML = '<p class="info err">Médicament introuvable. Retournez à la recherche.</p>'; return; }
    document.title = m.nom + " | MedDispo Lite";
    F.innerHTML = `<h1>${esc(m.nom)} ${esc(m.dosage)}</h1><p>${esc(m.forme)}<br>Code AMM : ${esc(m.codeAMM)}</p><div id="soap" class="info">Vérification auprès du catalogue officiel…</div>`;
    soap.verifierMedicament(m.codeAMM).then(r => {
      $("#soap").className = "card";
      $("#soap").innerHTML = `<h3>Catalogue officiel</h3><p>Laboratoire : ${esc(r.laboratoire)}<br>${r.generique ? "Médicament générique" : "Médicament non générique"}<br>Dépannage entre pharmacies : jusqu’à ${esc(r.max)} unités</p>`;
    }).catch(e => { $("#soap").className = "info err"; $("#soap").textContent = e.message; });
    P.innerHTML = '<p class="info">Chargement des pharmacies…</p>';
    const l = await api.pharmacies("", m.nom);
    P.innerHTML = "<h2>Disponibilité en pharmacie</h2>" + (l.length ? `<div class="grid">${l.map(pharmCard).join("")}</div>` : '<p class="info">Aucune pharmacie ne propose ce médicament.</p>');
  } catch (e) { F.innerHTML = `<p class="info err">${esc(e.message)}</p>`; P.innerHTML = ""; }
})();
