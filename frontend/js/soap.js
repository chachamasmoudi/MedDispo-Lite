// Client SOAP 1.1 : envoie du XML à /soap (relayé par server.js vers http://localhost:8081/meddispo/soap)
// En mode démo (?mock=1), les réponses viennent de js/mock-data.js (mêmes règles que le vrai service).
const NS = "http://meddispo.tn/soap";
const SOAP_MSG = {
  MEDICAMENT_INCONNU: "Médicament absent du catalogue officiel.",
  QUANTITE_INVALIDE: "La quantité doit être strictement positive.",
  QUANTITE_TROP_ELEVEE: "Quantité supérieure au maximum autorisé pour un dépannage."
};

async function soapCall(op, params) {
  const body = Object.entries(params).map(([k, v]) => `<${k}>${esc(v)}</${k}>`).join("");
  const xml = `<?xml version="1.0" encoding="UTF-8"?><soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:s="${NS}"><soapenv:Body><s:${op}>${body}</s:${op}></soapenv:Body></soapenv:Envelope>`;
  let r;
  try { r = await fetch(CONFIG.SOAP, { method: "POST", headers: { "Content-Type": "text/xml; charset=utf-8", SOAPAction: '""' }, body: xml }); }
  catch { throw new Error("Service SOAP injoignable. Vérifiez qu’il est démarré (port 8081)."); }
  const doc = new DOMParser().parseFromString(await r.text(), "text/xml");
  const all = [...doc.getElementsByTagName("*")];
  const first = n => all.find(e => e.localName === n)?.textContent;
  if (all.some(e => e.localName === "Fault")) throw new Error(SOAP_MSG[first("code")] || first("faultstring") || "Erreur SOAP.");
  if (!r.ok) throw new Error("Erreur du service SOAP (" + r.status + ").");
  return first;
}

const soap = {
  async verifierMedicament(codeAMM) {
    if (MOCK) {
      await sleep();
      const m = DB.m.find(x => x.codeAMM === codeAMM);
      if (!m) throw new Error(SOAP_MSG.MEDICAMENT_INCONNU);
      return { codeAMM, nom: m.nom, laboratoire: m.laboratoire, generique: m.generique, max: m.max };
    }
    const g = await soapCall("verifierMedicament", { codeAMM });
    if (!g("codeAMM")) throw new Error("Réponse SOAP inattendue.");
    return { codeAMM: g("codeAMM"), nom: g("nom"), laboratoire: g("laboratoire"), generique: g("generique") === "true", max: Number(g("quantiteMaxDepannage")) };
  },
  async verifierDepannage(codeAMM, quantite) {
    if (MOCK) {
      const m = await this.verifierMedicament(codeAMM);
      if (!(quantite > 0)) throw new Error(SOAP_MSG.QUANTITE_INVALIDE);
      if (quantite > m.max) throw new Error(SOAP_MSG.QUANTITE_TROP_ELEVEE);
      return true;
    }
    return (await soapCall("verifierDisponibiliteDepannage", { codeAMM, quantite }))("autorise") === "true";
  }
};
