// Utilitaires communs à toutes les pages : navigation, footer, messages, badges
const $ = (s, r = document) => r.querySelector(s);
const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

function layout() {
  const p = location.pathname, l = (h, t) => `<a href="${h}"${p === h ? ' class="on"' : ""}>${t}</a>`;
  $("#nav").innerHTML = `<header><div class="bar"><a class="logo" href="/"><img src="/assets/images/logo.svg" alt="">MedDispo Lite</a><nav>${l("/", "Accueil")}${l("/pages/patient.html", "Patient")}${l("/pages/pharmacien.html", "Pharmacien")}</nav></div></header>`;
  $("#foot").innerHTML = `<footer><div class="wrap">MedDispo Lite, projet universitaire.</div></footer>`;
}

function toast(msg, type = "") {
  const t = document.createElement("div");
  t.className = "toast " + type; t.textContent = msg; t.setAttribute("role", "status");
  document.body.append(t); setTimeout(() => t.remove(), 3500);
}

// quantite : 0 = rupture, > 0 = disponible avec quantité, absente = disponible sans quantité
const badge = q => q === 0 ? '<span class="badge rupture">Rupture</span>'
  : `<span class="badge">Disponible${q > 0 ? " : " + esc(q) : ""}</span>`;

const pharmCard = p => `<article class="card ${p.quantite === 0 ? "out" : ""}"><h3>${esc(p.nom)}</h3>
  <p>${esc(p.ville)}<br>Tél. ${esc(p.telephone || "non renseigné")}</p>
  ${p.deGarde ? '<span class="badge garde">De garde</span> ' : ""}${badge(p.quantite)}</article>`;

document.addEventListener("DOMContentLoaded", layout);
