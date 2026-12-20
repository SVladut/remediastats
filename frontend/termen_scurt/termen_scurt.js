// ============================================================
// 0. CONFIG. Pagina "Termen Scurt" (produse care urmează să
// expire) — aceeași arhitectură ca produse_nerulate.js, dar cu
// coloana "zile ultima intrare" înlocuită de "data expirare".
// Momentan lucrează 100% în browser (localStorage). Când se leagă
// backend-ul, funcțiile din secțiunea "DATA LAYER"
// (loadState/saveState/confirmImport/valideazaProdus/
// anuleazaValidare) sunt singurele de înlocuit cu apeluri fetch()
// către API — restul (randare, filtrare, parsare excel) rămâne
// neschimbat.
// ============================================================
// const API_BASE = "https://remediastats.onrender.com/api"; // TODO: folosește când se leagă backend-ul

const GESTIUNI = ["corni", "suharau", "sulita", "ungureni", "mihalaseni"];
const GESTIUNE_LABELS = {
  corni: "Corni",
  suharau: "Suharau",
  sulita: "Sulița",
  ungureni: "Ungureni",
  mihalaseni: "Mihalaseni",
};

// ============================================================
// GESTIUNI MAP (ID -> Nume + Culoare) — identic cu cel din
// comenzi_normale.js, pentru consistență vizuală când se leagă
// backend-ul (userId vine din același tabel de utilizatori).
// ============================================================
const gestiuniMap = {
  1: { name: "Corni", color: "#FF6B6B", textColor: "#fff" },
  2: { name: "Suharau", color: "#4ECDC4", textColor: "#fff" },
  3: { name: "Sulita", color: "#FFE66D", textColor: "#333" },
  4: { name: "Ungureni", color: "#95E1D3", textColor: "#333" },
  5: { name: "Mihalaseni", color: "#C7CEEA", textColor: "#333" },
};

function getGestiuneNameFromId(idUser) {
  const gestiune = gestiuniMap[idUser];
  return gestiune ? gestiune.name : `Gestiune ${idUser}`;
}

function getGestiuneColorFromId(idUser) {
  const gestiune = gestiuniMap[idUser];
  return gestiune ? { bg: gestiune.color, text: gestiune.textColor } : { bg: "#e0e0e0", text: "#333" };
}

function toggleSidebar() {
  document.getElementById("sideMenu")?.classList.toggle("closed");
}

function handleLogout() {
  localStorage.removeItem("user_id");
  localStorage.removeItem("user_name");
  localStorage.removeItem("user_rol");
  window.location.href = "../login/login.html";
}

document.addEventListener("DOMContentLoaded", () => {
  // ============================================================
  // 1. AUTENTIFICARE
  // ============================================================
  const userIdRaw = localStorage.getItem("user_id");
  const userRole = localStorage.getItem("user_rol");
  const currentUser = localStorage.getItem("user_name") || "Necunoscut";

  if (!userIdRaw) {
    window.location.href = "../login/login.html";
    return;
  }

  // ============================================================
  // 2. ELEMENTE
  // ============================================================
  const selectGestiune = document.getElementById("selectGestiune");
  const searchInput = document.getElementById("searchInput");
  const filterZile = document.getElementById("filterZile");
  const produseContainer = document.getElementById("produseContainer");
  const produseCount = document.getElementById("produseCount");
  const lastUploadDateEl = document.getElementById("lastUploadDate");
  const daysSinceUploadEl = document.getElementById("daysSinceUpload");

  const btnImportExcel = document.getElementById("btnImportExcel");
  const popupImport = document.getElementById("popupImport");
  const importFileInput = document.getElementById("importFileInput");
  const importPreviewBox = document.getElementById("importPreviewBox");
  const importPreviewText = document.getElementById("importPreviewText");
  const btnConfirmaImport = document.getElementById("btnConfirmaImport");

  let parsedPreview = null;

  // ============================================================
  // 3. HELPERS
  // ============================================================
  function escapeHtml(value) {
    return String(value ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#039;");
  }

  function formatDate(date) {
    if (!date || Number.isNaN(date.getTime())) return "—";
    return new Intl.DateTimeFormat("ro-RO", {
      day: "2-digit",
      month: "short",
      year: "numeric",
    }).format(date);
  }

  function notify(message) {
    if (typeof window.showAppToast === "function") {
      window.showAppToast(message);
    } else {
      console.warn(message);
    }
  }

  function renderUserBadge() {
    const nameEl = document.getElementById("userBadgeName");
    const badge = document.getElementById("userBadgeTop");
    if (!nameEl || !badge) return;
    nameEl.textContent = currentUser;

    const isAdmin = String(userRole || "").toUpperCase() === "ADMIN";
    badge.classList.toggle("role-admin", isAdmin);

    // Culoarea badge-ului e mereu cea a gestiunii userului conectat
    // (aliniat la modelul gestiuniMap din comenzi_normale.js), nu se
    // schimbă în funcție de gestiunea selectată în dropdown.
    if (!isAdmin) {
      const culoare = getGestiuneColorFromId(Number(userIdRaw));
      badge.style.background = culoare.bg;
      badge.style.color = culoare.text;
      badge.style.borderColor = "transparent";
    } else {
      badge.style.background = "";
      badge.style.color = "";
      badge.style.borderColor = "";
    }
  }

  function arePermisiune() {
    // Doar userul propriei gestiuni sau adminul pot edita/importa.
    // Nu mai există noțiunea de "gestiune cumulată" — celelalte
    // gestiuni sunt doar vizibile (read-only) pentru ceilalți useri.
    if (String(userRole || "").toUpperCase() === "ADMIN") return true;
    const gestiuneVal = selectGestiune?.value ?? "";
    return !!(
      currentUser &&
      gestiuneVal &&
      currentUser.toLowerCase() === gestiuneVal.toLowerCase()
    );
  }

  // ============================================================
  // 4. DATA LAYER — localStorage (de înlocuit ulterior cu API)
  // ============================================================
  function emptyState() {
    return { active: [], validated: [], lastUpload: null, uploadHistory: [] };
  }

  function loadState(gestiune) {
    const g = gestiune || selectGestiune?.value || GESTIUNI[0];
    const raw = localStorage.getItem(`expira_${g}`);
    if (!raw) return emptyState();

    try {
      const parsed = JSON.parse(raw);
      return {
        active: parsed.active || [],
        validated: parsed.validated || [],
        lastUpload: parsed.lastUpload || null,
        uploadHistory: parsed.uploadHistory || [],
      };
    } catch {
      return emptyState();
    }
  }

  function saveState(state, gestiune) {
    const g = gestiune || selectGestiune?.value || GESTIUNI[0];
    localStorage.setItem(`expira_${g}`, JSON.stringify(state));
  }

  // ============================================================
  // 5. PARSARE EXCEL (SheetJS)
  // ============================================================
  const HEADER_TARGETS = {
    nrCrt: "Nr. crt.",
    denumire: "Denumire",
    fa: "FA",
    cutii: "Cutii",
    fractii: "Fracții",
    dataExpirare: "Data expirare",
    ariaTerapeutica: "Aria terapeutică",
    utilitate: "Utilitate / indicație principală",
  };

  function normalizeHeader(value) {
    return String(value ?? "")
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .replace(/[.\/\s]+/g, " ")
      .trim();
  }

  // Excel poate da data ca obiect Date (cellDates:true), ca serial
  // numeric (dacă celula nu era formatată ca dată) sau ca text.
  function parseDataExpirare(value) {
    if (value instanceof Date && !Number.isNaN(value.getTime())) return value;

    if (typeof value === "number" && window.XLSX?.SSF?.parse_date_code) {
      const parsed = XLSX.SSF.parse_date_code(value);
      if (parsed) return new Date(parsed.y, parsed.m - 1, parsed.d);
    }

    if (typeof value === "string" && value.trim()) {
      const parsedDate = new Date(value.trim());
      if (!Number.isNaN(parsedDate.getTime())) return parsedDate;
    }

    return null;
  }

  function findHeaderRowIndex(rows) {
    const targetDenumire = normalizeHeader(HEADER_TARGETS.denumire);
    const targetAria = normalizeHeader(HEADER_TARGETS.ariaTerapeutica);

    for (let i = 0; i < Math.min(rows.length, 25); i++) {
      const normalized = (rows[i] || []).map(normalizeHeader);
      if (normalized.includes(targetDenumire) && normalized.includes(targetAria)) {
        return i;
      }
    }
    return -1;
  }

  function buildColumnIndex(headerRow) {
    const normalized = headerRow.map(normalizeHeader);
    const index = {};
    Object.entries(HEADER_TARGETS).forEach(([key, label]) => {
      index[key] = normalized.indexOf(normalizeHeader(label));
    });
    return index;
  }

  function extractProduse(workbook) {
    const sheetName = workbook.SheetNames[0];
    const sheet = workbook.Sheets[sheetName];
    const rows = XLSX.utils.sheet_to_json(sheet, { header: 1, defval: null, raw: true });

    const headerRowIndex = findHeaderRowIndex(rows);
    if (headerRowIndex === -1) {
      throw new Error("Nu am găsit antetul așteptat (coloanele Denumire / Aria terapeutică).");
    }

    const columnIndex = buildColumnIndex(rows[headerRowIndex]);
    const requiredCols = ["denumire", "fa", "cutii", "fractii", "dataExpirare", "ariaTerapeutica", "utilitate"];
    const missing = requiredCols.filter((key) => columnIndex[key] === -1);
    if (missing.length) {
      throw new Error(`Lipsesc coloane în fișier: ${missing.join(", ")}`);
    }

    const produse = [];

    for (let i = headerRowIndex + 1; i < rows.length; i++) {
      const row = rows[i];
      if (!row || !row.length) continue;

      const nrCrtVal = columnIndex.nrCrt !== -1 ? row[columnIndex.nrCrt] : null;
      const esteRandDeDate = typeof nrCrtVal === "number";
      if (!esteRandDeDate) continue; // sare peste rândurile de grup ("Cardiovascular... (10 produse)")

      const denumire = row[columnIndex.denumire];
      if (!denumire) continue;

      const dataExpirare = parseDataExpirare(row[columnIndex.dataExpirare]);

      produse.push({
        id: `${Date.now()}_${i}_${Math.random().toString(36).slice(2, 7)}`,
        denumire: String(denumire).trim(),
        fa: row[columnIndex.fa] ?? "",
        cutii: Number(row[columnIndex.cutii]) || 0,
        fractii: Number(row[columnIndex.fractii]) || 0,
        dataExpirare: dataExpirare ? dataExpirare.toISOString() : null,
        aria: String(row[columnIndex.ariaTerapeutica] || "Neîncadrat").trim(),
        utilitate: String(row[columnIndex.utilitate] || "").trim(),
      });
    }

    return produse;
  }

  // ============================================================
  // 6. IMPORT — DESCHIDERE / ÎNCHIDERE POPUP
  // ============================================================
  function resetImportPreview() {
    parsedPreview = null;
    if (importPreviewBox) importPreviewBox.style.display = "none";
    if (importPreviewText) importPreviewText.textContent = "";
    if (btnConfirmaImport) btnConfirmaImport.disabled = true;
    if (importFileInput) importFileInput.value = "";
  }

  function updateImportButtonState() {
    if (!btnImportExcel) return;
    const allowed = arePermisiune();
    btnImportExcel.disabled = !allowed;
    btnImportExcel.title = allowed
      ? ""
      : "Doar userul acestei gestiuni sau adminul poate importa aici.";
  }

  function openImportModal() {
    if (!arePermisiune()) {
      notify("Nu ai permisiune să imporți date pe această gestiune.");
      return;
    }
    resetImportPreview();
    popupImport.style.display = "flex";
  }

  function closeImportModal() {
    popupImport.style.display = "none";
    resetImportPreview();
  }
  window.closeImportModal = closeImportModal;

  btnImportExcel?.addEventListener("click", openImportModal);

  popupImport?.addEventListener("click", (e) => {
    if (e.target === popupImport) closeImportModal();
  });

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") closeImportModal();
  });

  importFileInput?.addEventListener("change", async (e) => {
    const file = e.target.files?.[0];
    parsedPreview = null;
    if (importPreviewBox) importPreviewBox.style.display = "none";
    if (btnConfirmaImport) btnConfirmaImport.disabled = true;
    if (!file) return;

    try {
      const [buffer, XLSX] = await Promise.all([file.arrayBuffer(), window.loadExcel()]);
      if (importFileInput.files?.[0] !== file) return;
      const workbook = XLSX.read(buffer, { type: "array", cellDates: true });
      const produse = extractProduse(workbook);

      if (!produse.length) {
        throw new Error("Nu am găsit niciun produs în fișier.");
      }

      parsedPreview = produse;
      const arii = new Set(produse.map((p) => p.aria));

      importPreviewText.textContent =
        `✓ S-au găsit ${produse.length} produse în ${arii.size} arii terapeutice.`;
      importPreviewBox.style.display = "block";
      btnConfirmaImport.disabled = false;
    } catch (err) {
      console.error("Eroare parsare Excel:", err);
      importPreviewText.textContent = `⚠️ ${err.message}`;
      importPreviewBox.style.display = "block";
      btnConfirmaImport.disabled = true;
    }
  });

  btnConfirmaImport?.addEventListener("click", () => {
    if (!parsedPreview || !parsedPreview.length) return;

    const gestiuneVal = selectGestiune?.value ?? "";
    if (!gestiuneVal) {
      notify("Selectează o gestiune înainte de import.");
      return;
    }
    if (!arePermisiune()) {
      notify("Nu ai permisiune să imporți date pe această gestiune.");
      return;
    }

    // TODO: când există backend, aici se face POST cu parsedPreview
    // în locul scrierii directe în localStorage.
    const state = loadState(gestiuneVal);
    const now = new Date().toISOString();

    if (state.lastUpload?.data) {
      state.uploadHistory.push({ data: state.lastUpload.data, nrProduse: state.active.length });
    }

    state.active = parsedPreview;
    state.lastUpload = { data: now, nrProduse: parsedPreview.length };

    saveState(state, gestiuneVal);

    const nrProduse = state.lastUpload.nrProduse;
    closeImportModal();
    renderUploadStatus();
    renderProduse();
    notify(`Import reușit: ${nrProduse} produse.`);
  });

  // ============================================================
  // 7. STARE ÎNCĂRCARE (bara de sus)
  // ============================================================
  function renderUploadStatus() {
    const gestiuneVal = selectGestiune?.value ?? "";
    const state = loadState(gestiuneVal);

    if (!state.lastUpload?.data) {
      lastUploadDateEl.textContent = "—";
      daysSinceUploadEl.textContent = "Niciun fișier încărcat încă pentru această gestiune.";
      return;
    }

    const uploadDate = new Date(state.lastUpload.data);
    lastUploadDateEl.textContent = formatDate(uploadDate);

    const days = Math.floor((Date.now() - uploadDate.getTime()) / (1000 * 60 * 60 * 24));
    let text = `${days} ${days === 1 ? "zi" : "zile"} de la ultima încărcare · ${state.lastUpload.nrProduse} produse`;

    if (state.uploadHistory.length) {
      const prev = state.uploadHistory[state.uploadHistory.length - 1];
      const cycleDays = Math.round((uploadDate - new Date(prev.data)) / (1000 * 60 * 60 * 24));
      if (Number.isFinite(cycleDays) && cycleDays >= 0) {
        text += ` · ciclu anterior: ${cycleDays} zile`;
      }
    }

    daysSinceUploadEl.textContent = text;
  }

  // ============================================================
  // 8. VALIDARE / ANULARE VALIDARE
  // ============================================================
  function valideazaProdus(id) {
    if (!arePermisiune()) {
      notify("Nu ai permisiune să validezi produse pe această gestiune.");
      return;
    }

    const gestiuneVal = selectGestiune?.value ?? "";
    // TODO: când există backend, aici se face PATCH/PUT în locul localStorage.
    const state = loadState(gestiuneVal);
    const idx = state.active.findIndex((p) => p.id === id);
    if (idx === -1) return;

    const [produs] = state.active.splice(idx, 1);
    produs.validatLa = new Date().toISOString();
    produs.validatDe = currentUser;
    state.validated.unshift(produs);

    saveState(state, gestiuneVal);
    renderProduse(false);
  }
  window.valideazaProdus = valideazaProdus;

  function anuleazaValidare(id) {
    if (!arePermisiune()) {
      notify("Nu ai permisiune să anulezi validarea pe această gestiune.");
      return;
    }

    const gestiuneVal = selectGestiune?.value ?? "";
    const state = loadState(gestiuneVal);
    const idx = state.validated.findIndex((p) => p.id === id);
    if (idx === -1) return;

    const [produs] = state.validated.splice(idx, 1);
    delete produs.validatLa;
    delete produs.validatDe;
    state.active.unshift(produs);

    saveState(state, gestiuneVal);
    renderProduse(false);
  }
  window.anuleazaValidare = anuleazaValidare;

  // ============================================================
  // 9. RANDARE LISTĂ
  // ============================================================
  // Aici, spre deosebire de "produse nerulate", PUȚINE zile rămase
  // înseamnă urgent (roșu), iar MULTE zile rămase înseamnă liniște (verde)
  // — invers față de logica "zile fără mișcare".
  function zileRamase(p) {
    if (!p.dataExpirare) return null;
    const azi = new Date();
    azi.setHours(0, 0, 0, 0);
    const exp = new Date(p.dataExpirare);
    exp.setHours(0, 0, 0, 0);
    return Math.round((exp.getTime() - azi.getTime()) / (1000 * 60 * 60 * 24));
  }

  function getZileClass(zile) {
    if (zile === null) return "zile-mediu";
    if (zile <= 30) return "zile-critic";
    if (zile <= 90) return "zile-avansat";
    return "zile-mediu";
  }

  function formatZileBadge(zile) {
    if (zile === null) return "fără dată";
    if (zile < 0) return "expirat";
    if (zile === 0) return "expiră azi";
    return `${zile} zile`;
  }

  function buildProdusRow(p) {
    const row = document.createElement("div");
    row.className = "produs-row" + (p.__validated ? " produs-row-validated" : "");
    row.dataset.id = p.id;

    const canAct = arePermisiune();
    const zile = p.zileRamase;

    const expDateText = p.dataExpirare ? formatDate(new Date(p.dataExpirare)) : "—";
    const indicatieHtml = p.utilitate
      ? `<div class="produs-indicatie">${escapeHtml(p.utilitate)}</div>`
      : "";

    const validareMetaHtml = p.__validated && p.validatLa
      ? `<div class="produs-validare-meta">Validat de ${escapeHtml(p.validatDe || "—")} · ${formatDate(new Date(p.validatLa))}</div>`
      : "";

    row.innerHTML = `
      <div class="produs-check-cell">
        <input type="checkbox" class="produs-checkbox" ${p.__validated ? "checked" : ""} ${canAct ? "" : "disabled"}>
      </div>
      <div class="produs-main">
        <div class="produs-denumire">${escapeHtml(p.denumire)}</div>
        <div class="produs-indicatie">Expiră la: <strong>${expDateText}</strong></div>
        ${indicatieHtml}
        ${validareMetaHtml}
      </div>
      <div class="produs-meta">
        <span class="meta-chip">FA ${escapeHtml(String(p.fa))}</span>
        <span class="meta-chip">${p.cutii} cutii</span>
        <span class="meta-chip">${p.fractii} fracții</span>
        <span class="meta-chip zile-badge ${getZileClass(zile)}">${formatZileBadge(zile)}</span>
      </div>
    `;

    const checkbox = row.querySelector(".produs-checkbox");
    checkbox?.addEventListener("change", () => {
      if (checkbox.checked) {
        valideazaProdus(p.id);
      } else {
        anuleazaValidare(p.id);
      }
    });

    return row;
  }

  // Numărătoare generală (total produse / vândute) pentru gestiunea curentă.
  function renderSummary(state) {
    const summaryTotal = document.getElementById("summaryTotal");
    const summaryVandute = document.getElementById("summaryVandute");
    const total = state.active.length + state.validated.length;
    const vandute = state.validated.length;
    if (summaryTotal) summaryTotal.textContent = String(total);
    if (summaryVandute) summaryVandute.textContent = String(vandute);
  }

  const showProducts = window.createProductList(produseContainer, buildProdusRow);

  function renderProduse(reset = true) {
    if (!produseContainer) return;

    const query = searchInput?.value.toLowerCase().trim() || "";
    const zileMax = Number(filterZile?.value) || 0;
    const gestiuneVal = selectGestiune?.value ?? "";
    const state = loadState(gestiuneVal);

    updateImportButtonState();
    renderSummary(state);

    const matchesFilters = (p) => {
      const matchSearch =
        !query ||
        p.denumire.toLowerCase().includes(query) ||
        (p.aria || "").toLowerCase().includes(query);
      const zile = p.zileRamase;
      // filtrul e "expiră în mai puțin de X zile" — invers față de
      // produsele nerulate, unde filtrul era "peste X zile fără mișcare"
      const matchZile = !zileMax || (zile !== null && zile <= zileMax);
      return matchSearch && matchZile;
    };

    // Produsele active rămân grupate/sortate pe arie terapeutică
    // (ca în tabelul original). Cele bifate ca vândute devin
    // inactive, coboară în josul paginii și acolo stau la grămadă,
    // fără să mai conteze aria terapeutică.
    const active = state.active
      .map((p) => ({ ...p, zileRamase: zileRamase(p), __validated: false }))
      .filter(matchesFilters);

    const validate = state.validated
      .map((p) => ({ ...p, zileRamase: zileRamase(p), __validated: true }))
      .filter(matchesFilters);

    const totalAfisate = active.length + validate.length;

    if (produseCount) {
      produseCount.textContent = `${totalAfisate} ${totalAfisate === 1 ? "produs" : "produse"}`;
    }

    showProducts(active, validate, reset, (a, b) => {
      if (a.zileRamase === null && b.zileRamase === null) return a.denumire.localeCompare(b.denumire, "ro");
      if (a.zileRamase === null) return 1;
      if (b.zileRamase === null) return -1;
      return a.zileRamase - b.zileRamase;
    });
  }
  window.renderProduse = renderProduse;

  // ============================================================
  // 10. EVENIMENTE FILTRARE / GESTIUNE
  // ============================================================
  searchInput?.addEventListener("input", () => renderProduse());
  filterZile?.addEventListener("change", () => renderProduse());

  selectGestiune?.addEventListener("change", () => {
    updateImportButtonState();
    renderUploadStatus();
    renderProduse();
  });

  // ============================================================
  // 11. INIT
  // ============================================================
  renderUserBadge();

  // Default: gestiunea proprie a userului conectat. Adminul (sau
  // orice user fără gestiune proprie în listă) pornește pe prima
  // gestiune din dropdown — nu mai există opțiunea "Cumulat".
  const gestiuneSalvata = (localStorage.getItem("user_name") || "").toLowerCase();
  if (selectGestiune) {
    const optiune = [...selectGestiune.options].find(
      (opt) => opt.value.toLowerCase() === gestiuneSalvata
    );
    selectGestiune.value = optiune ? optiune.value : (selectGestiune.options[0]?.value ?? "");
  }

  updateImportButtonState();
  renderUploadStatus();
  renderProduse();
});