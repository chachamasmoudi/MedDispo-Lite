// Détails d'un médicament : données REST + informations du service SOAP + pharmacies (avec quantités)
const prm = new URLSearchParams(location.search), F = $("#fiche"), P = $("#pharm"), V = $("#ville");
let med = null;

async function pharmacies() {
  P.innerHTML = '<p class="info">Chargement des pharmacies…</p>';
  try {
    const l = await api.pharmacies(V.value, med.id);
    const dispo = l.filter(p => p.quantite > 0).length;
    P.innerHTML = "<h2>Disponibilité en pharmacie</h2>" + (l.length
      ? `<p class="hint"><b>${dispo}</b> disponible${dispo > 1 ? "s" : ""}, <b>${l.length - dispo}</b> en rupture${V.value ? " à " + esc(V.value) : " en Tunisie"}.</p><div class="grid">${l.map(pharmCard).join("")}</div>`
      : `<p class="info">Aucune pharmacie ne référence ce médicament${V.value ? " à " + esc(V.value) : ""}.</p>`);
  } catch (e) { P.innerHTML = `<p class="info err">${esc(e.message)}</p>`; }
}

(async () => {
  try {
    med = (await api.medicaments(prm.get("nom") || "")).find(x => String(x.id) === prm.get("id"));
    if (!med) { F.innerHTML = '<p class="info err">Médicament introuvable. Retournez à la recherche.</p>'; return; }
    document.title = med.nom + " | MedDispo Lite";
    F.innerHTML = `<h1>${esc(med.nom)} ${esc(med.dosage)}</h1><p>${esc(med.forme)}<br>Code AMM : ${esc(med.codeAMM)}</p><div id="soap" class="info">Vérification auprès du catalogue officiel…</div>`;
    soap.verifierMedicament(med.codeAMM).then(r => {
      $("#soap").className = "card";
      $("#soap").innerHTML = `<h3>Catalogue officiel</h3><p>Laboratoire : ${esc(r.laboratoire)}<br>${r.generique ? "Médicament générique" : "Médicament non générique"}<br>Dépannage entre pharmacies : jusqu’à ${esc(r.max)} unités</p>`;
    }).catch(e => { $("#soap").className = "info err"; $("#soap").textContent = e.message; });
    REGIONS.forEach(v => V.add(new Option(v, v)));
    $("#filtre").hidden = false;
    V.addEventListener("change", pharmacies);
    pharmacies();
  } catch (e) { F.innerHTML = `<p class="info err">${esc(e.message)}</p>`; P.innerHTML = ""; }
})();
