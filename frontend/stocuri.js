/**
 * ============================================================
 * COMENZI.JS — complet și corectat pentru popup-ul actual
 * ============================================================
 */

document.addEventListener("DOMContentLoaded", () => {
  // ============================================================
  // 1. AUTENTIFICARE
  // ============================================================
  const userRol = localStorage.getItem("user_rol");
  const userId = localStorage.getItem("user_id");
  const userName = localStorage.getItem("user_name");

  if (!userRol || !userId) {
    window.location.href = "index.html";
    return;
  }

  // ============================================================
  // 2. CONFIG
  // ============================================================
  const API_BASE = "http://192.168.50.88:8090/api";

  // ============================================================
  // 3. STARE
  // ============================================================
  let currentView = "normal";
  let nomenclatorComplet = [];
  let randActiv = null;
  let idActiv = null;
  let produsSelectat = null;
  let originalRows = [];

  // ============================================================
  // 4. ELEMENTE PRINCIPALE
  // ============================================================
  const tableBody = document.getElementById("tableBody");
  const selectGestiune = document.getElementById("selectGestiune");
  const searchInput = document.getElementById("searchInput");
  const filterBtn = document.getElementById("filterBtn");
  const filterMenu = document.getElementById("filterMenu");
  const obsTextarea = document.getElementById("obsTextarea");
  const obsTitle = document.getElementById("obsTitle");
  const btnDeschideAdauga = document.querySelector(".btn-add");

  const sortField = document.getElementById("sortField");
  const sortOrder = document.getElementById("sortOrder");
  const minQtyInput = document.getElementById("minQty");

  const popups = {
    adauga: document.getElementById("popupOverlay"),
    editare: document.getElementById("popupEditare"),
    stergere: document.getElementById("popupStergere"),
    observatii: document.getElementById("popupObs"),
  };

  // grupuri din pagină, nu cele din popup
  const pageGroupUrgenta = Array.from(document.querySelectorAll("#groupUrgenta"))
    .find((el) => !popups.editare?.contains(el));
  const pageGroupStatus = Array.from(document.querySelectorAll("#groupStatus"))
    .find((el) => !popups.editare?.contains(el));

  // ============================================================
  // 5. ELEMENTE POPUP EDITARE
  // ============================================================
  const formEditare = document.getElementById("formEditare");
  const editNumeInput = document.getElementById("editNume");
  const editConcentratieInput = document.getElementById("editConcentratie");
  const editCantitateInput = document.getElementById("editCantitate");
  const editUrgentaSelect = popups.editare?.querySelector("#groupUrgenta select");
  const editStatusSelect = document.getElementById("statusComanda");
  const btnSalveazaEditare = popups.editare?.querySelector(".popup-actions .btn-primary");

  // ============================================================
  // 6. ELEMENTE POPUP ADĂUGARE
  // ============================================================
  const btnSalveazaAdauga = document.getElementById("btnSalveazaAdauga");
  const btnConfirmaStergere = document.getElementById("btnConfirmaStergere");

  const inputNumeProdus = popups.adauga?.querySelector('input[placeholder="Ex: Paracetamol"]');
  const inputConcentratieAdauga = popups.adauga?.querySelector('input[placeholder="500mg"]');
  const inputCantitateAdauga = popups.adauga?.querySelector('input[type="number"]');
  const selectUrgentaAdauga = document.getElementById("popupUrgenta");

  // ============================================================
  // 7. AUTOCOMPLETE BOXES
  // ============================================================
  const suggestionBox = document.createElement("div");
  suggestionBox.className = "suggestion-box";

  if (inputNumeProdus?.parentNode) {
    inputNumeProdus.parentNode.style.position = "relative";
    inputNumeProdus.parentNode.appendChild(suggestionBox);
  }

  const suggestionBoxEdit = document.createElement("div");
  suggestionBoxEdit.className = "suggestion-box";

  if (editNumeInput?.parentNode) {
    editNumeInput.parentNode.style.position = "relative";
    editNumeInput.parentNode.appendChild(suggestionBoxEdit);
  }

  // ============================================================
  // 8. MAPĂRI
  // ============================================================
  const popupUrgentaToBackend = {
    "p-1": "CRITIC",
    "p-2": "MEDIU",
    "p-3": "SCAZUT",
  };

  const backendUrgentaToPopup = {
    CRITIC: "p-1",
    MEDIU: "p-2",
    SCAZUT: "p-3",
  };

  // ============================================================
  // 9. HELPERS
  // ============================================================
  function getUrgentaClass(u) {
    return {
      CRITIC: "p-1",
      MEDIU: "p-2",
      SCAZUT: "p-3",
    }[u] ?? "p-3";
  }

  function getStatusClass(s) {
    return {
      RECEPTIONAT: "s-farmacie",
      COMANDAT: "s-comandat",
      NECOMANDAT: "s-necomandat",
    }[s] ?? "s-necomandat";
  }

  function setBtnLoading(btn, loading, textNormal) {
    if (!btn) return;
    btn.disabled = loading;
    btn.textContent = loading ? "Se procesează..." : textNormal;
  }

  function safeJsonParse(text) {
    try {
      return text ? JSON.parse(text) : null;
    } catch {
      return null;
    }
  }



  function inchideToatePopupurile() {
    Object.values(popups).forEach((p) => {
      if (p) p.style.display = "none";
    });

    suggestionBox.innerHTML = "";
    suggestionBoxEdit.innerHTML = "";
    produsSelectat = null;
    randActiv = null;
    idActiv = null;
  }

  function initializeStatusPreviousValues() {
    document.querySelectorAll(".status-select").forEach((select) => {
      select.dataset.previousValue = select.value;
    });
  }

  function arePermisiune() {
    if (userRol === "ADMIN") return true;

    const gestiuneVal = selectGestiune?.value ?? "";
    return !!(
      userName &&
      gestiuneVal &&
      userName.toLowerCase() === gestiuneVal.toLowerCase()
    );
  }

  function updateUIBasedOnPermissions() {
    const ok = arePermisiune();

    if (btnDeschideAdauga) {
      btnDeschideAdauga.style.display = ok ? "" : "none";
    }

    document.querySelectorAll(".actions-cell").forEach((el) => {
      el.style.display = ok ? "" : "none";
    });

    document.querySelectorAll("th:last-child").forEach((el) => {
      el.style.display = ok ? "" : "none";
    });
  }

  function getStatusFilterSelection() {
    return [
      ...document.querySelectorAll(
        '#filterMenu input[data-value="NECOMANDAT"], #filterMenu input[data-value="COMANDAT"], #filterMenu input[data-value="RECEPTIONAT"]'
      ),
    ]
      .filter((cb) => cb.checked)
      .map((cb) => cb.dataset.value);
  }

  function getUrgentaFilterSelection() {
    return [
      ...document.querySelectorAll(
        '#filterMenu input[data-value="SCAZUT"], #filterMenu input[data-value="MEDIU"], #filterMenu input[data-value="CRITIC"]'
      ),
    ]
      .filter((cb) => cb.checked)
      .map((cb) => cb.dataset.value);
  }

  function getCampuriAdauga() {
    const urgentaMap = { "p-1": "CRITIC", "p-2": "MEDIU", "p-3": "SCAZUT" };
    const urgentaVal = selectUrgentaAdauga?.value;

    return {
      idUser: parseInt(localStorage.getItem("user_id"), 10),
        codCim: produsSelectat?.codCim || "",   // ← adaugă asta
      denumireComerciala: produsSelectat?.denumireComerciala || inputNumeProdus?.value.trim() || "",
      concentratie: produsSelectat?.concentratie || inputConcentratieAdauga?.value.trim() || "",
      formaFarmaceutica: produsSelectat?.formaFarmaceutica || "",
      firmaTaraDetinatoareApp: produsSelectat?.firmaTaraDetinatoareApp || "",
      ambalaj: produsSelectat?.ambalaj || "",
      cantitate: parseInt(inputCantitateAdauga?.value, 10) || 0,
      cantitateAi: 0,
      urgenta: urgentaMap[urgentaVal] || "SCAZUT",
      statusComanda: "NECOMANDAT",
    };
  }

  function getCampuriEditare() {
    const payload = {};

    const numeProdus = editNumeInput?.value.trim() || "";
    const concentratie = editConcentratieInput?.value.trim() || "";
    const cantitateRaw = editCantitateInput?.value ?? "";
    const popupUrgenta = editUrgentaSelect?.value || "";
    const nivelUrgenta = popupUrgentaToBackend[popupUrgenta] || "";

    if (numeProdus !== "") {
      payload.numeProdus = numeProdus;
    }

    if (concentratie !== "") {
      payload.concentratie = concentratie;
    }

    if (cantitateRaw !== "") {
      const cantitate = parseInt(cantitateRaw, 10);
      if (!Number.isNaN(cantitate)) {
        payload.cantitate = cantitate;
      }
    }

    if (nivelUrgenta !== "") {
      payload.nivelUrgenta = nivelUrgenta;
    }

    return payload;
  }

  // ============================================================
  // 10. BLOCARE SUBMIT FORM EDITARE
  // ============================================================
  formEditare?.addEventListener("submit", (e) => {
    e.preventDefault();
    e.stopPropagation();
  });

  // ============================================================
  // 11. NOMENCLATOR
  // ============================================================
  async function initNomenclator() {
    try {
      const res = await fetch(`${API_BASE}/nomenclator`);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);

      nomenclatorComplet = await res.json();
      console.log(`✅ Nomenclator: ${nomenclatorComplet.length} înregistrări`);
    } catch (err) {
      console.error("❌ Eroare nomenclator:", err);
      nomenclatorComplet = [];
    }
  }

  // ============================================================
  // 12. AUTOCOMPLETE
  // ============================================================
  function atasaAutocomplete(inputEl, box, onSelect) {
    if (!inputEl) return;

    inputEl.addEventListener("input", () => {
      const text = inputEl.value.toLowerCase().trim();
      box.innerHTML = "";

      if (text.length < 3) return;

      nomenclatorComplet
        .filter((m) =>
          text.startsWith("%")
            ? (m.denumireComerciala || "").toLowerCase().includes(text.slice(1))
            : (m.denumireComerciala || "").toLowerCase().startsWith(text)
        )
        .slice(0, 30)
        .forEach((m) => {
          const div = document.createElement("div");
          div.className = "suggestion-item";
          div.innerHTML = `
            <strong>${m.denumireComerciala || ""}</strong><br>
            <small>${m.ambalaj || "—"} · ${m.firmaScurta || "N/A"}</small>
          `;

          div.onclick = () => {
            inputEl.value = m.denumireComerciala || "";
            onSelect?.(m);
            box.innerHTML = "";
          };

          box.appendChild(div);
        });
    });

    document.addEventListener("click", (e) => {
      if (!inputEl.contains(e.target) && !box.contains(e.target)) {
        box.innerHTML = "";
      }
    });
  }

  atasaAutocomplete(inputNumeProdus, suggestionBox, (m) => {
    produsSelectat = m;
    if (inputConcentratieAdauga) inputConcentratieAdauga.value = m.concentratie || "";
  });

  atasaAutocomplete(editNumeInput, suggestionBoxEdit, (m) => {
    if (editConcentratieInput) editConcentratieInput.value = m.concentratie || "";
  });

  // ============================================================
  // 13. TABEL
  // ============================================================
  function construiesteRand(item) {
    const row = document.createElement("tr");
    row.dataset.id = item.id;
    row.dataset.codCim = item.codCim || "";   // ← adaugă asta
    row.dataset.denumire = item.denumireComerciala || "";
    row.dataset.concentratie = item.concentratie || "";
    row.dataset.cantitate = item.cantitate ?? 0;
    row.dataset.urgenta = item.urgenta || "SCAZUT";
    row.dataset.status = item.statusComanda || "NECOMANDAT";

    row.innerHTML = `
      <td class="td-produs">
        <span class="produs-nume">${item.denumireComerciala || ""}</span>
        <span class="produs-detalii">${item.ambalaj || "—"} · ${item.firmaScurta || "N/A"}</span>
      </td>
      <td style="text-align:center;">${item.cantitate ?? 0} buc</td>
      <td class="ai-cell" style="text-align:center;">${item.cantitateAi ?? "—"}</td>
      <td style="text-align:center;">
        <span class="priority ${getUrgentaClass(item.urgenta)}">${item.urgenta || "SCAZUT"}</span>
      </td>
      <td style="text-align:center;">
        <select class="status-select ${getStatusClass(item.statusComanda)}" data-id="${item.id}">
          <option value="NECOMANDAT" ${item.statusComanda === "NECOMANDAT" ? "selected" : ""}>NECOMANDAT</option>
          <option value="COMANDAT" ${item.statusComanda === "COMANDAT" ? "selected" : ""}>COMANDAT</option>
          <option value="RECEPTIONAT" ${item.statusComanda === "RECEPTIONAT" ? "selected" : ""}>RECEPTIONAT</option>
        </select>
      </td>
      <td class="actions-cell">
        <button class="btn-edit" data-id="${item.id}">✏️ Editează</button>
        <button class="btn-delete" data-id="${item.id}">🗑️ Șterge</button>
      </td>
    `;

    return row;
  }

  async function incarcaDateTabel() {
    const gestiuneVal = selectGestiune?.value ?? "cumulat";
    const indexGestiune = selectGestiune?.selectedIndex ?? 0;

    const url =
      gestiuneVal === "cumulat"
        ? `${API_BASE}/comenzi-normale`
        : `${API_BASE}/comenzi-normale/user/${indexGestiune + 1}`;

    try {
      const res = await fetch(url);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);

      const date = await res.json();
      tableBody.innerHTML = "";

      if (!Array.isArray(date) || !date.length) {
        tableBody.innerHTML =
          '<tr><td colspan="6" style="text-align:center;color:#888;">Nu există înregistrări.</td></tr>';
        updateUIBasedOnPermissions();
        return;
      }

      date.slice().reverse().forEach((item) => {
        tableBody.appendChild(construiesteRand(item));
      });

      originalRows = Array.from(tableBody.querySelectorAll("tr"));

      updateUIBasedOnPermissions();
      initializeStatusPreviousValues();
      sorteazaTabel();
      aplicaFiltre();
    } catch (err) {
      console.error("❌ Eroare tabel:", err);
      tableBody.innerHTML =
        '<tr><td colspan="6" style="text-align:center;color:red;">Eroare la conectarea cu serverul.</td></tr>';
    }
  }

  // ============================================================
  // 14. SORTARE
  // ============================================================
  function sorteazaTabel() {
    if (!sortField?.value) {
      originalRows.forEach((row) => tableBody.appendChild(row));
      aplicaFiltre();
      return;
    }

    const rows = Array.from(tableBody.querySelectorAll("tr"));
    const camp = sortField.value;
    const dir = sortOrder?.value || "asc";

    rows.sort((a, b) => {
      if (camp === "name") {
        const valA = a.querySelector(".produs-nume")?.innerText.toLowerCase() || "";
        const valB = b.querySelector(".produs-nume")?.innerText.toLowerCase() || "";
        return dir === "asc"
          ? valA.localeCompare(valB)
          : valB.localeCompare(valA);
      }

      if (camp === "qty") {
        const valA = parseInt(a.cells[1]?.innerText, 10) || 0;
        const valB = parseInt(b.cells[1]?.innerText, 10) || 0;
        return dir === "asc" ? valA - valB : valB - valA;
      }

      return 0;
    });

    rows.forEach((row) => tableBody.appendChild(row));
    aplicaFiltre();
  }

  sortField?.addEventListener("change", sorteazaTabel);
  sortOrder?.addEventListener("change", sorteazaTabel);

  // ============================================================
  // 15. FILTRARE
  // ============================================================
  function aplicaFiltre() {
    const query = searchInput?.value.toLowerCase().trim() ?? "";
    const minQty = parseInt(minQtyInput?.value, 10) || 0;

    const urgenteBifate = getUrgentaFilterSelection();
    const statusBifate = getStatusFilterSelection();

    const activeTableId = currentView === "normal" ? "tableBody" : "tableBodySpecial";
    const rows = document.querySelectorAll(`#${activeTableId} tr`);

    rows.forEach((row) => {
      const numeText = row.querySelector(".produs-nume")?.innerText.toLowerCase() ?? "";
      const cantitate = parseInt(row.cells[1]?.innerText, 10) || 0;
      const urgentaText = row.querySelector(".priority")?.innerText.trim().toUpperCase() ?? "";
      const statusText = row.querySelector(".status-select")?.value.trim().toUpperCase() ?? "";

      const treceSearch = query === "" || numeText.includes(query);
      const treceQty = cantitate >= minQty;
      const treceUrgenta =
        urgenteBifate.length === 0 || urgenteBifate.includes(urgentaText);

      let treceStatus = false;

      if (statusBifate.length === 0) {
        treceStatus = statusText !== "RECEPTIONAT";
      } else {
        treceStatus = statusBifate.includes(statusText);
      }

      row.style.display = treceSearch && treceQty && treceUrgenta && treceStatus ? "" : "none";
    });
  }

  searchInput?.addEventListener("keyup", aplicaFiltre);
  minQtyInput?.addEventListener("input", aplicaFiltre);

  document
    .querySelectorAll('#filterMenu input[type="checkbox"]')
    .forEach((cb) => cb.addEventListener("change", aplicaFiltre));

  // ============================================================
  // 16. ADĂUGARE
  // ============================================================
btnSalveazaAdauga?.addEventListener("click", async (e) => {
  e.preventDefault();

  const payload = getCampuriAdauga();
  const endpoint = `${API_BASE}/comenzi-normale`;

  if (!payload.denumireComerciala) {
    alert("⚠️ Completați denumirea medicamentului.");
    return;
  }

  // Verificare duplicat după codCim
  if (produsSelectat?.codCim) {
    const duplicat = Array.from(tableBody.querySelectorAll('tr'))
      .find(row => row.dataset.codCim === produsSelectat.codCim);

    if (duplicat) {
      alert(`⚠️ "${produsSelectat.denumireComerciala}" este deja în listă!`);
      return;
    }
  }

  try {
    setBtnLoading(btnSalveazaAdauga, true, "Salvează");

    const res = await fetch(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });

    const text = await res.text();
    console.log("RĂSPUNS ADĂUGARE:", res.status, text);

    if (!res.ok) {
      const data = safeJsonParse(text);
      throw new Error(data?.message || data?.error || `HTTP ${res.status}`);
    }

    inchideToatePopupurile();
    await incarcaDateTabel();
  } catch (err) {
    console.error("❌ Eroare adăugare:", err);
    alert(`Eroare la salvare: ${err.message}`);
  } finally {
    setBtnLoading(btnSalveazaAdauga, false, "Salvează");
  }
});

  // ============================================================
  // 17. DESCHIDERE POPUP EDITARE
  // ============================================================
  function deschidePopupEditare(id) {
    idActiv = id;

    const row = tableBody.querySelector(`tr[data-id="${id}"]`);
    if (!row) return;

    const denumire = row.dataset.denumire || row.querySelector(".produs-nume")?.innerText?.trim() || "";
    const concentratie = row.dataset.concentratie || "";
    const cantitate = row.dataset.cantitate || row.cells[1]?.innerText.replace(" buc", "").trim() || "";
    const urgentaBackend = row.dataset.urgenta || row.querySelector(".priority")?.innerText?.trim() || "SCAZUT";
    const urgentaPopup = backendUrgentaToPopup[urgentaBackend] || "p-3";

    if (editNumeInput) editNumeInput.value = denumire;
    if (editConcentratieInput) editConcentratieInput.value = concentratie;
    if (editCantitateInput) editCantitateInput.value = cantitate;
    if (editUrgentaSelect) editUrgentaSelect.value = urgentaPopup;
    if (editStatusSelect) editStatusSelect.value = "s-necomandat";

    popups.editare.style.display = "flex";
  }

  // ============================================================
  // 18. UPDATE DIN POPUP — PATCH
  // ============================================================
  btnSalveazaEditare?.addEventListener("click", async (e) => {
    e.preventDefault();
    e.stopPropagation();

    if (!idActiv) {
      alert("Nu există ID activ pentru editare.");
      return;
    }

    const payload = getCampuriEditare();
    const endpoint = `${API_BASE}/comenzi-normale/${idActiv}`;

    if (
      !payload.numeProdus &&
      !payload.concentratie &&
      payload.cantitate == null &&
      !payload.nivelUrgenta
    ) {
      alert("⚠️ Nu există modificări de trimis.");
      return;
    }

    try {
      setBtnLoading(btnSalveazaEditare, true, "Salvează Modificările");

      const res = await fetch(endpoint, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      const text = await res.text();
      console.log("RĂSPUNS EDITARE:", res.status, text);

      if (!res.ok) {
        const data = safeJsonParse(text);
        throw new Error(data?.message || data?.error || `HTTP ${res.status}`);
      }

      inchideToatePopupurile();
      await incarcaDateTabel();
    } catch (err) {
      console.error("❌ Eroare editare:", err);
      alert(`Eroare la salvare: ${err.message}`);
    } finally {
      setBtnLoading(btnSalveazaEditare, false, "Salvează Modificările");
    }
  });

  // ============================================================
  // 19. ȘTERGERE
  // ============================================================
  btnConfirmaStergere?.addEventListener("click", async () => {
    if (!idActiv) return;

    try {
      setBtnLoading(btnConfirmaStergere, true, "Da, șterge");

      const res = await fetch(`${API_BASE}/comenzi-normale/${idActiv}`, {
        method: "DELETE",
      });

      const text = await res.text();
      console.log("RĂSPUNS ȘTERGERE:", res.status, text);

      if (!res.ok) throw new Error(`HTTP ${res.status}`);

      inchideToatePopupurile();
      await incarcaDateTabel();
    } catch (err) {
      console.error("❌ Eroare ștergere:", err);
      alert("Eroare la ștergere. Verificați conexiunea cu serverul.");
    } finally {
      setBtnLoading(btnConfirmaStergere, false, "Da, șterge");
    }
  });

  // ============================================================
  // 20. UPDATE STATUS DIN TABEL
  // ============================================================
  tableBody.addEventListener("change", async (e) => {
    const select = e.target.closest(".status-select");
    if (!select) return;

    const id = select.dataset.id;
    const statusNou = select.value;
    const statusVechi = select.dataset.previousValue || "NECOMANDAT";

    select.className = `status-select ${getStatusClass(statusNou)}`;

    const payload = {
      idUser: parseInt(localStorage.getItem("user_id"), 10),
      statusComanda: statusNou,
    };

    const endpoint = `${API_BASE}/comenzi-normale/${id}/status`;

    try {

      const res = await fetch(endpoint, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      const text = await res.text();
      console.log("RĂSPUNS STATUS:", res.status, text);

      if (!res.ok) {
        const data = safeJsonParse(text);
        throw new Error(data?.message || data?.error || `HTTP ${res.status}`);
      }

      select.dataset.previousValue = statusNou;
      await incarcaDateTabel();
    } catch (err) {
      console.error("❌ Eroare actualizare status:", err);
      alert(`Eroare la salvarea statusului: ${err.message}`);
      select.value = statusVechi;
      select.className = `status-select ${getStatusClass(statusVechi)}`;
    }
  });

  // ============================================================
  // 21. OBSERVAȚII
  // ============================================================
  document.getElementById("btnSalveazaObs")?.addEventListener("click", () => {
    if (!randActiv) return;

    const text = obsTextarea?.value.trim() ?? "";
    randActiv.setAttribute("data-nota", text);

    const btn = randActiv.querySelector(".btn-obs-trigger");
    if (btn) {
      btn.style.background = text ? "#6b21a8" : "";
      btn.style.color = text ? "white" : "";
    }

    inchideToatePopupurile();
  });

  // ============================================================
  // 22. SWITCH VIEW
  // ============================================================
  window.switchView = function (viewType) {
    currentView = viewType;

    const normalView = document.getElementById("view-normal");
    const specialView = document.getElementById("view-special");

    if (normalView) normalView.style.display = viewType === "normal" ? "block" : "none";
    if (specialView) specialView.style.display = viewType === "special" ? "block" : "none";

    if (pageGroupUrgenta) pageGroupUrgenta.style.display = viewType === "normal" ? "flex" : "none";
    if (pageGroupStatus) pageGroupStatus.style.display = viewType === "special" ? "flex" : "none";

    if (btnDeschideAdauga) {
      btnDeschideAdauga.textContent =
        viewType === "normal" ? "+ Adaugă Medicament" : "+ Comandă Specială";
    }

    document.querySelectorAll(".view-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("onclick")?.includes(viewType));
    });

    incarcaDateTabel();
  };

  // ============================================================
  // 23. CLICK DELEGATION
  // ============================================================
  document.addEventListener("click", (e) => {
    const btnEdit = e.target.closest(".btn-edit");
    if (btnEdit) {
      deschidePopupEditare(btnEdit.dataset.id);
      return;
    }

    const btnDel = e.target.closest(".btn-delete");
    if (btnDel) {
      idActiv = btnDel.dataset.id;
      randActiv = btnDel.closest("tr");
      popups.stergere.style.display = "flex";
      return;
    }

    const btnObs = e.target.closest(".btn-obs-trigger");
    if (btnObs) {
      randActiv = btnObs.closest("tr");
      const numeProdus = randActiv.querySelector(".produs-nume")?.innerText || "";
      if (obsTitle) obsTitle.innerText = `Observații: ${numeProdus}`;
      if (obsTextarea) obsTextarea.value = randActiv.getAttribute("data-nota") || "";
      popups.observatii.style.display = "flex";
      return;
    }

    if (e.target.closest(".btn-add")) {
      popups.adauga.style.display = "flex";
      return;
    }

    if (e.target.classList.contains("popup-overlay")) {
      e.target.style.display = "none";
    }
  });

  // ============================================================
  // 24. ÎNCHIDERE POPUPURI
  // ============================================================
  document
    .querySelectorAll(
      ".btn-close, .btn-secondary, #btnInchideObs, #btnAnuleaza, #btnAnuleazaEdit, #btnAnuleazaStergere"
    )
    .forEach((btn) => btn.addEventListener("click", inchideToatePopupurile));

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") inchideToatePopupurile();
  });

  // ============================================================
  // 25. DROPDOWN FILTRU
  // ============================================================
  if (filterBtn && filterMenu) {
    filterBtn.addEventListener("click", (e) => {
      e.stopPropagation();
      const isVisible = filterMenu.style.display === "block";
      filterMenu.style.display = isVisible ? "none" : "block";
      filterBtn.parentElement?.classList.toggle("active", !isVisible);
    });

    filterMenu.addEventListener("click", (e) => e.stopPropagation());

    window.addEventListener("click", () => {
      filterMenu.style.display = "none";
      filterBtn.parentElement?.classList.remove("active");
    });
  }

  // ============================================================
  // 26. SCHIMBARE GESTIUNE
  // ============================================================
  selectGestiune?.addEventListener("change", async () => {
    await incarcaDateTabel();
  });

  // ============================================================
  // 27. INIT
  // ============================================================
  (async function init() {
    await initNomenclator();

    const gestiuneSalvata = localStorage.getItem("user_name") || "cumulat";
    if (selectGestiune) selectGestiune.value = gestiuneSalvata;

    await incarcaDateTabel();
  })();
});