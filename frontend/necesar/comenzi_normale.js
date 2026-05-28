window.toggleSidebar = function toggleSidebar() {
  const sideMenu = document.getElementById("sideMenu");
  if (sideMenu) {
    sideMenu.classList.toggle("closed");
  }
};

window.handleLogout = function handleLogout() {
  localStorage.removeItem("user_id");
  localStorage.removeItem("user_name");
  localStorage.removeItem("user_rol");
  window.location.href = "../login/login.html";
};

document.addEventListener("DOMContentLoaded", () => {
  // ============================================================
  // 1. AUTENTIFICARE
  // ============================================================
  const userRol = localStorage.getItem("user_rol");
  const userId = localStorage.getItem("user_id");
  const userName = localStorage.getItem("user_name");
  const badgeGestiuneTop = document.getElementById("badgeGestiuneTop");
  const numeGestiuneTop = document.getElementById("numeGestiuneTop");

  if (userName && userName !== "admin") {
    if (badgeGestiuneTop) {
      badgeGestiuneTop.style.display = "flex";
    }

    if (numeGestiuneTop) {
      numeGestiuneTop.textContent = userName;
    }
  }

if (!userRol || !userId) {
  window.location.href = "../login/login.html"; // CORECT
  return;
}

  // ============================================================
  // 2. CONFIG
  // ============================================================
  const API_BASE = "https://remediastats.onrender.com/api";
    //const API_BASE = "http://localhost:8090/api";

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
  const minQtyInput = document.getElementById("minQty");
  const btnDeschideAdauga = document.querySelector(".btn-add");
  const sortField = document.getElementById("sortField");
  const sortOrder = document.getElementById("sortOrder");

  const popups = {
    adauga: document.getElementById("popupOverlay"),
    editare: document.getElementById("popupEditare"),
    stergere: document.getElementById("popupStergere"),
    observatii: document.getElementById("popupObs"),
  };

  // ============================================================
  // 5. ELEMENTE POPUP ADĂUGARE
  // ============================================================
  const btnSalveazaAdauga = document.getElementById("btnSalveazaAdauga");
  const addNumeInput = document.getElementById("addNume");
  const addCimInput = document.getElementById("addCim");
  const addConcentratieInput = document.getElementById("addConcentratie");
  const addCantitateInput = document.getElementById("addCantitate");
  const addUrgentaSelect = document.getElementById("popupUrgenta");

  // ============================================================
  // 6. ELEMENTE POPUP EDITARE
  // ============================================================
  const formEditare = document.getElementById("formEditare");
  const btnSalveazaEditare = document.getElementById("btnSalveazaEditare");
  const editNumeInput = document.getElementById("editNume");
  const editCimInput = document.getElementById("editCim");
  const editConcentratieInput = document.getElementById("editConcentratie");
  const editCantitateInput = document.getElementById("editCantitate");
  const editUrgentaSelect = document.getElementById("editUrgenta");

  const editDataPropunereInput = document.getElementById("editDataPropunere");
  const editDataComandaInput = document.getElementById("editDataComanda");
  const editDataReceptionareInput = document.getElementById("editDataReceptionare");

  // ============================================================
  // 7. ELEMENTE POPUP ȘTERGERE / OBS
  // ============================================================
  const btnConfirmaStergere = document.getElementById("btnConfirmaStergere");
  const obsTextarea = document.getElementById("obsTextarea");
  const obsTitle = document.getElementById("obsTitle");

  // ============================================================
  // 8. AUTOCOMPLETE BOXES
  // ============================================================
  const suggestionBox = document.createElement("div");
  suggestionBox.className = "suggestion-box";

  if (addNumeInput?.parentNode) {
    addNumeInput.parentNode.style.position = "relative";
    addNumeInput.parentNode.appendChild(suggestionBox);
  }

  const suggestionBoxEdit = document.createElement("div");
  suggestionBoxEdit.className = "suggestion-box";

  if (editNumeInput?.parentNode) {
    editNumeInput.parentNode.style.position = "relative";
    editNumeInput.parentNode.appendChild(suggestionBoxEdit);
  }

  // ============================================================
  // 9. MAPĂRI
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
  // 10. HELPERS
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

  function extractCim(obj) {
    return (
      obj?.cim ||
      obj?.codCim ||
      obj?.cod_cim ||
      obj?.cod ||
      ""
    );
  }

  function formatDateTime(value) {
    if (!value) return "—";

    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
      return value;
    }

    const zi = String(date.getDate()).padStart(2, "0");
    const luna = String(date.getMonth() + 1).padStart(2, "0");
    const an = date.getFullYear();
    const ora = String(date.getHours()).padStart(2, "0");
    const minute = String(date.getMinutes()).padStart(2, "0");

    return `${zi}.${luna}.${an} ${ora}:${minute}`;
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

  function insereazaRandInTabel(item) {
    if (!item?.id || !tableBody) return;

    const mesajGol = tableBody.querySelector('td[colspan="8"]');
    if (mesajGol) {
      tableBody.innerHTML = "";
    }

    const existent = tableBody.querySelector(`tr[data-id="${item.id}"]`);
    if (existent) {
      existent.replaceWith(construiesteRand(item));
    } else {
      tableBody.prepend(construiesteRand(item));
    }

    originalRows = Array.from(tableBody.querySelectorAll("tr"));
    updateUIBasedOnPermissions();
    initializeStatusPreviousValues();
    sorteazaTabel();
    aplicaFiltre();
  }

  function arePermisiune() {
    if (userRol === "ADMIN") return true;

    const gestiuneVal = selectGestiune?.value ?? "";
    return !!(
      userName &&
      gestiuneVal &&
      gestiuneVal !== "cumulat" &&
      userName.toLowerCase() === gestiuneVal.toLowerCase()
    );
  }

  function getSelectedUserId() {
    const indexGestiune = selectGestiune?.selectedIndex ?? 0;
    return indexGestiune;
  }

  function updateUIBasedOnPermissions() {
    const ok = arePermisiune();
    const esteCumulat = (selectGestiune?.value ?? "cumulat") === "cumulat";

    if (btnDeschideAdauga) {
      btnDeschideAdauga.style.display = ok && !esteCumulat ? "" : "none";
    }

    document.querySelectorAll(".actions-cell").forEach((el) => {
      el.style.display = ok ? "" : "none";
    });

    document.querySelectorAll(".status-select").forEach((el) => {
      el.disabled = !ok;
    });

    const actionsHeader = document.getElementById("actionsHeader");
    if (actionsHeader) {
      actionsHeader.style.display = ok ? "" : "none";
    }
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

  function clearAddForm() {
    if (addNumeInput) addNumeInput.value = "";
    if (addCimInput) addCimInput.value = "";
    if (addConcentratieInput) addConcentratieInput.value = "";
    if (addCantitateInput) addCantitateInput.value = "";
    if (addUrgentaSelect) addUrgentaSelect.value = "p-3";
    produsSelectat = null;
  }

  function existaComandaNecomandataCuAcelasiCim(payload) {
    if ((selectGestiune?.value ?? "cumulat") === "cumulat") {
      return false;
    }

    const rows = originalRows.length
      ? originalRows
      : Array.from(tableBody?.querySelectorAll("tr") || []);

    const cimNou = (payload.cim || "").trim().toLowerCase();

    return rows.some((row) => {
      if (!row?.dataset?.id) return false;

      const cimExistent = (row.dataset.cim || "").trim().toLowerCase();
      const statusExistent = (
        row.querySelector(".status-select")?.value ||
        row.dataset.status ||
        "NECOMANDAT"
      ).trim().toUpperCase();

      return (
        cimNou !== "" &&
        cimExistent === cimNou &&
        statusExistent === "NECOMANDAT"
      );
    });
  }

  function getCampuriAdauga() {
    const urgentaVal = addUrgentaSelect?.value || "p-3";

    return {
      idUser: getSelectedUserId(),
      cim: (addCimInput?.value || extractCim(produsSelectat) || "").trim(),
      denumireComerciala: (
        produsSelectat?.denumireComerciala ||
        addNumeInput?.value ||
        ""
      ).trim(),
      concentratie: (
        produsSelectat?.concentratie ||
        addConcentratieInput?.value ||
        ""
      ).trim(),
      formaFarmaceutica: (produsSelectat?.formaFarmaceutica || "").trim(),
      firmaTaraDetinatoareApp: (
        produsSelectat?.firmaTaraDetinatoareApp ||
        ""
      ).trim(),
      ambalaj: (produsSelectat?.ambalaj || "").trim(),
      cantitate: parseInt(addCantitateInput?.value, 10) || 0,
      cantitateAi: 0,
      urgenta: popupUrgentaToBackend[urgentaVal] || "SCAZUT",
      statusComanda: "NECOMANDAT",
    };
  }

  function getCampuriEditare() {
    const payload = {};
    const row = tableBody.querySelector(`tr[data-id="${idActiv}"]`);
    if (!row) return payload;

    const original = {
      cim: row.dataset.cim || "",
      denumireComerciala: row.dataset.denumire || "",
      concentratie: row.dataset.concentratie || "",
      cantitate: parseInt(row.dataset.cantitate || "0", 10) || 0,
      urgenta: row.dataset.urgenta || "SCAZUT",
    };

    const current = {
      cim: (editCimInput?.value || "").trim(),
      denumireComerciala: (editNumeInput?.value || "").trim(),
      concentratie: (editConcentratieInput?.value || "").trim(),
      cantitate: parseInt(editCantitateInput?.value || "0", 10) || 0,
      urgenta: popupUrgentaToBackend[editUrgentaSelect?.value || "p-3"] || "SCAZUT",
    };

    if (current.cim !== original.cim) {
      payload.cim = current.cim;
    }

    if (current.denumireComerciala !== original.denumireComerciala) {
      payload.denumireComerciala = current.denumireComerciala;
    }

    if (current.concentratie !== original.concentratie) {
      payload.concentratie = current.concentratie;
    }

    if (current.cantitate !== original.cantitate) {
      payload.cantitate = current.cantitate;
    }

    if (current.urgenta !== original.urgenta) {
      payload.urgenta = current.urgenta;
    }

    return payload;
  }

  // ============================================================
  // 11. BLOCARE SUBMIT FORM EDITARE
  // ============================================================
  formEditare?.addEventListener("submit", (e) => {
    e.preventDefault();
    e.stopPropagation();
  });

  // ============================================================
  // 12. NOMENCLATOR
  // ============================================================
  async function initNomenclator() {
    try {
      console.log("🔄 Fetch:", `${API_BASE}/nomenclator`);
      const res = await fetch(`${API_BASE}/nomenclator`);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const data = await res.json();
      nomenclatorComplet = Array.isArray(data) ? data : (data.data || data.content || data.items || []);
      console.log(`✅ Nomenclator: ${nomenclatorComplet.length} înregistrări`, nomenclatorComplet[0]);
    } catch (err) {
      console.error("❌ Eroare nomenclator:", err);
      nomenclatorComplet = [];
    }
  }


  // ============================================================
  // 13. AUTOCOMPLETE
  // ============================================================
  function atasaAutocomplete(inputEl, box, onSelect) {
    if (!inputEl) return;

    inputEl.addEventListener("input", () => {
      const text = inputEl.value.toLowerCase().trim();
      box.innerHTML = "";

      if (text.length < 2) return;

      nomenclatorComplet
        .filter((m) => {
          const nume = (m.denumireComerciala || "").toLowerCase();
          return text.startsWith("%")
            ? nume.includes(text.slice(1))
            : nume.startsWith(text);
        })
        .slice(0, 30)
        .forEach((m) => {
          const div = document.createElement("div");
          div.className = "suggestion-item";

          div.innerHTML = `
            <strong>${m.denumireComerciala || ""}</strong><br>
            <small>
              CIM: ${extractCim(m) || "—"} ·
              ${m.concentratie || "—"} ·
              ${m.ambalaj || "Ambalaj indisponibil"}
            </small><br>
            <small>
              ${m.firmaScurta || m.firmaTaraDetinatoareApp || "N/A"}
            </small>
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

  atasaAutocomplete(addNumeInput, suggestionBox, (m) => {
    produsSelectat = m;

    if (addCimInput) addCimInput.value = extractCim(m);
    if (addConcentratieInput) addConcentratieInput.value = m.concentratie || "";
  });

  atasaAutocomplete(editNumeInput, suggestionBoxEdit, (m) => {
    if (editCimInput) editCimInput.value = extractCim(m);
    if (editConcentratieInput) editConcentratieInput.value = m.concentratie || "";
  });

  // ============================================================
  // 14. TABEL
  // ============================================================
  function construiesteRand(item) {
    const row = document.createElement("tr");

    row.dataset.id = item.id;
    row.dataset.cim = item.cim || "";
    row.dataset.denumire = item.denumireComerciala || "";
    row.dataset.concentratie = item.concentratie || "";
    row.dataset.cantitate = item.cantitate ?? 0;
    row.dataset.urgenta = item.urgenta || "SCAZUT";
    row.dataset.status = item.statusComanda || "NECOMANDAT";
    row.dataset.dataPropunere = item.dataPropunere || "";
    row.dataset.dataComanda = item.dataComanda || "";
    row.dataset.dataReceptionare = item.dataReceptionare || "";

    row.innerHTML = `
      <td class="td-produs">
        <span class="produs-nume">${item.denumireComerciala || ""}</span>
        <span class="produs-detalii">
          ${(item.ambalaj || "—")} · ${(item.formaFarmaceutica || "—")} · ${(item.firmaTaraDetinatoareApp || "—")}
        </span>
      </td>

      <td style="text-align:center;">${item.cim || "—"}</td>

      <td style="text-align:center;">${item.cantitate ?? 0} buc</td>

      <td class="ai-cell" style="text-align:center;">${item.cantitateAi ?? "—"}</td>

      <td style="text-align:center;">
        <span class="priority ${getUrgentaClass(item.urgenta)}">${item.urgenta || "SCAZUT"}</span>
      </td>

      <td style="text-align:center;">
        <select class="status-select ${getStatusClass(item.statusComanda)}" data-id="${item.id}">
          <option value="NECOMANDAT" ${item.statusComanda === "NECOMANDAT" ? "selected" : ""}>NECOMANDAT</option>
          <option value="COMANDAT" ${item.statusComanda === "COMANDAT" ? "selected" : ""}>COMANDAT</option>
          <option value="RECEPTIONAT" ${item.statusComanda === "RECEPTIONAT" ? "selected" : ""}>RECEPȚIONAT</option>
        </select>
      </td>

      <td class="dates-cell">
        <div><strong>Propusă:</strong> ${formatDateTime(item.dataPropunere)}</div>
        <div><strong>Comandată:</strong> ${formatDateTime(item.dataComanda)}</div>
        <div><strong>Recepționată:</strong> ${formatDateTime(item.dataReceptionare)}</div>
      </td>

      <td class="actions-cell">
        <button class="btn-edit" data-id="${item.id}">✏️ Editează</button>
        <button class="btn-delete" data-id="${item.id}">🗑️ Șterge</button>
      </td>
    `;

    return row;
  }

  function extrageItemDinRand(row) {
    if (!row) return null;

    return {
      id: row.dataset.id,
      cim: row.dataset.cim || "",
      denumireComerciala: row.dataset.denumire || "",
      concentratie: row.dataset.concentratie || "",
      cantitate: parseInt(row.dataset.cantitate || "0", 10) || 0,
      urgenta: row.dataset.urgenta || "SCAZUT",
      statusComanda: row.dataset.status || "NECOMANDAT",
      dataPropunere: row.dataset.dataPropunere || "",
      dataComanda: row.dataset.dataComanda || "",
      dataReceptionare: row.dataset.dataReceptionare || "",
      cantitateAi: row.querySelector(".ai-cell")?.innerText.trim() ?? "—",
      formaFarmaceutica:
        row.querySelector(".produs-detalii")?.innerText.split(" · ")[1] || "",
      firmaTaraDetinatoareApp:
        row.querySelector(".produs-detalii")?.innerText.split(" · ")[2] || "",
      ambalaj:
        row.querySelector(".produs-detalii")?.innerText.split(" · ")[0] || "",
    };
  }

  async function incarcaDateTabel() {
    if (currentView !== "normal") return;

    const gestiuneVal = selectGestiune?.value ?? "cumulat";

    const url =
      gestiuneVal === "cumulat"
        ? `${API_BASE}/comenzi-normale`
        : `${API_BASE}/comenzi-normale/user/${getSelectedUserId()}`;

    try {
      const res = await fetch(url);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);

      const responseData = await res.json();
      const date = Array.isArray(responseData)
        ? responseData
        : (responseData?.data || responseData?.content || responseData?.items || []);
      tableBody.innerHTML = "";

      if (!Array.isArray(date) || !date.length) {
        tableBody.innerHTML =
          '<tr><td colspan="8" style="text-align:center;color:#888;">Nu există înregistrări.</td></tr>';
        updateUIBasedOnPermissions();
        return;
      }

      date
        .slice()
        .reverse()
        .forEach((item) => tableBody.appendChild(construiesteRand(item)));

      originalRows = Array.from(tableBody.querySelectorAll("tr"));

      updateUIBasedOnPermissions();
      initializeStatusPreviousValues();
      sorteazaTabel();
      aplicaFiltre();
    } catch (err) {
      console.error("❌ Eroare tabel:", err);
      tableBody.innerHTML =
        '<tr><td colspan="8" style="text-align:center;color:red;">Eroare la conectarea cu serverul.</td></tr>';
    }
  }

  // ============================================================
  // 15. SORTARE
  // ============================================================
 function sorteazaTabel() {
  if (currentView !== "normal") return;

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
      const valA = parseInt(a.dataset.cantitate || "0", 10) || 0;
      const valB = parseInt(b.dataset.cantitate || "0", 10) || 0;
      return dir === "asc" ? valA - valB : valB - valA;
    }

    if (camp === "priority") {
      const statusA = a.querySelector(".status-select")?.value || a.dataset.status || "";
      const statusB = b.querySelector(".status-select")?.value || b.dataset.status || "";

      const urgentaA = a.dataset.urgenta || "";
      const urgentaB = b.dataset.urgenta || "";

      const statusRankA = getStatusRankForPrioritySort(statusA);
      const statusRankB = getStatusRankForPrioritySort(statusB);

      if (statusRankA !== statusRankB) {
        return statusRankA - statusRankB;
      }

      const urgentaRankA = getUrgentaRank(urgentaA);
      const urgentaRankB = getUrgentaRank(urgentaB);

      if (urgentaRankA !== urgentaRankB) {
        return urgentaRankA - urgentaRankB;
      }

      const numeA = a.querySelector(".produs-nume")?.innerText.toLowerCase() || "";
      const numeB = b.querySelector(".produs-nume")?.innerText.toLowerCase() || "";
      return numeA.localeCompare(numeB);
    }

    return 0;
  });

 
    rows.forEach((row) => tableBody.appendChild(row));
    aplicaFiltre();
  }

  sortField?.addEventListener("change", sorteazaTabel);
  sortOrder?.addEventListener("change", sorteazaTabel);

  // ============================================================
  // 16. FILTRARE
  // ============================================================
  function aplicaFiltre() {
    if (currentView !== "normal") return;

    const query = searchInput?.value.toLowerCase().trim() ?? "";
    const minQty = parseInt(minQtyInput?.value, 10) || 0;

    const urgenteBifate = getUrgentaFilterSelection();
    const statusBifate = getStatusFilterSelection();

    const rows = document.querySelectorAll("#tableBody tr");

    rows.forEach((row) => {
      const numeText = row.querySelector(".produs-nume")?.innerText.toLowerCase() ?? "";
      const cimText = row.dataset.cim?.toLowerCase() ?? "";
      const cantitate = parseInt(row.dataset.cantitate || "0", 10) || 0;
      const urgentaText = row.querySelector(".priority")?.innerText.trim().toUpperCase() ?? "";
      const statusText = (row.dataset.status || row.querySelector(".status-select")?.value || "")
        .trim()
        .toUpperCase();

      const treceSearch =
        query === "" || numeText.includes(query) || cimText.includes(query);

      const treceQty = cantitate >= minQty;

      const treceUrgenta =
        urgenteBifate.length === 0 || urgenteBifate.includes(urgentaText);

      const treceStatus =
        statusBifate.length === 0
          ? statusText !== "RECEPTIONAT"
          : statusBifate.includes(statusText);

      row.style.display =
        treceSearch && treceQty && treceUrgenta && treceStatus ? "" : "none";
    });
  }

  searchInput?.addEventListener("keyup", aplicaFiltre);
  minQtyInput?.addEventListener("input", aplicaFiltre);

  document
    .querySelectorAll('#filterMenu input[type="checkbox"]')
    .forEach((cb) => cb.addEventListener("change", aplicaFiltre));

  // ============================================================
  // 17. ADĂUGARE
  // ============================================================
  btnSalveazaAdauga?.addEventListener("click", async (e) => {
    e.preventDefault();

    const payload = getCampuriAdauga();
    const endpoint = `${API_BASE}/comenzi-normale`;

    if (!payload.denumireComerciala) {
      alert("⚠️ Completați denumirea medicamentului.");
      return;
    }

    if (!payload.cim) {
      alert("⚠️ Completați codul CIM.");
      return;
    }

    if (!payload.cantitate || payload.cantitate <= 0) {
      alert("⚠️ Cantitatea trebuie să fie mai mare decât 0.");
      return;
    }

    if (existaComandaNecomandataCuAcelasiCim(payload)) {
      alert(`⚠️ Există deja o comandă necomandată cu CIM ${payload.cim} pe această gestiune. Editați poziția existentă.`);
      return;
    }

    if ((selectGestiune?.value ?? "cumulat") === "cumulat") {
      alert("âš ï¸ SelectaÈ›i o gestiune din dropdown Ã®nainte de adÄƒugare.");
      return;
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
      const data = safeJsonParse(text);

      if (!res.ok) {
        throw new Error(data?.message || data?.error || `HTTP ${res.status}`);
      }

      clearAddForm();
      inchideToatePopupurile();

      const comandaCreata = data?.data || data;
      if (comandaCreata?.id && !tableBody.querySelector(`tr[data-id="${comandaCreata.id}"]`)) {
        insereazaRandInTabel(comandaCreata);
      }
    } catch (err) {
      console.error("❌ Eroare adăugare:", err);
      alert(`Eroare la salvare: ${err.message}`);
    } finally {
      setBtnLoading(btnSalveazaAdauga, false, "Salvează");
    }
  });

  // ============================================================
  // 18. DESCHIDERE POPUP EDITARE
  // ============================================================
  function deschidePopupEditare(id) {
    idActiv = id;

    const row = tableBody.querySelector(`tr[data-id="${id}"]`);
    if (!row) return;

    const denumire = row.dataset.denumire || "";
    const cim = row.dataset.cim || "";
    const concentratie = row.dataset.concentratie || "";
    const cantitate = row.dataset.cantitate || "0";
    const urgentaBackend = row.dataset.urgenta || "SCAZUT";
    const urgentaPopup = backendUrgentaToPopup[urgentaBackend] || "p-3";

    if (editNumeInput) editNumeInput.value = denumire;
    if (editCimInput) editCimInput.value = cim;
    if (editConcentratieInput) editConcentratieInput.value = concentratie;
    if (editCantitateInput) editCantitateInput.value = cantitate;
    if (editUrgentaSelect) editUrgentaSelect.value = urgentaPopup;

    if (editDataPropunereInput) {
      editDataPropunereInput.value = formatDateTime(row.dataset.dataPropunere);
    }

    if (editDataComandaInput) {
      editDataComandaInput.value = formatDateTime(row.dataset.dataComanda);
    }

    if (editDataReceptionareInput) {
      editDataReceptionareInput.value = formatDateTime(row.dataset.dataReceptionare);
    }

    popups.editare.style.display = "flex";
  }

  // ============================================================
  // 19. UPDATE DIN POPUP — PATCH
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
    const row = tableBody.querySelector(`tr[data-id="${idActiv}"]`);

    if (Object.keys(payload).length === 0) {
      alert("⚠️ Nu există modificări de trimis.");
      return;
    }

    if (payload.cim !== undefined && !payload.cim.trim()) {
      alert("⚠️ Codul CIM nu poate fi gol.");
      return;
    }

    if (
      payload.denumireComerciala !== undefined &&
      !payload.denumireComerciala.trim()
    ) {
      alert("⚠️ Denumirea medicamentului nu poate fi goală.");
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
      const data = safeJsonParse(text);

      if (!res.ok) {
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
  // 20. ȘTERGERE
  // ============================================================
  btnConfirmaStergere?.addEventListener("click", async () => {
    if (!idActiv) return;

    try {
      setBtnLoading(btnConfirmaStergere, true, "Da, Șterge");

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
      setBtnLoading(btnConfirmaStergere, false, "Da, Șterge");
    }
  });

  // ============================================================
  // 21. UPDATE STATUS DIN TABEL
  // ============================================================
  tableBody?.addEventListener("change", async (e) => {
    const select = e.target.closest(".status-select");
    if (!select) return;

    const id = select.dataset.id;
    const statusNou = select.value;
    const statusVechi = select.dataset.previousValue || "NECOMANDAT";
    const row = select.closest("tr");

    select.className = `status-select ${getStatusClass(statusNou)}`;

    const payload = {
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
  // 22. OBSERVAȚII
  // ============================================================
  document.getElementById("btnSalveazaObs")?.addEventListener("click", () => {
    if (!randActiv) return;

    const text = obsTextarea?.value.trim() ?? "";
    randActiv.setAttribute("data-nota", text);
    inchideToatePopupurile();
  });

  // ============================================================
  // 23. SWITCH VIEW
  // ============================================================
  window.switchView = function (viewType) {
    currentView = viewType;

    const normalView = document.getElementById("view-normal");
    const specialView = document.getElementById("view-special");

    if (normalView) normalView.style.display = viewType === "normal" ? "block" : "none";
    if (specialView) specialView.style.display = viewType === "special" ? "block" : "none";

    if (btnDeschideAdauga) {
      const esteCumulat = (selectGestiune?.value ?? "cumulat") === "cumulat";
      btnDeschideAdauga.style.display =
        viewType === "normal" && arePermisiune() && !esteCumulat ? "" : "none";
      btnDeschideAdauga.textContent =
        viewType === "normal" ? "+ Adaugă Medicament" : "+ Comandă Specială";
    }

    document.querySelectorAll(".view-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("onclick")?.includes(viewType));
    });

    if (viewType === "normal") {
      incarcaDateTabel();
    }
  };

  // ============================================================
  // 24. CLICK DELEGATION
  // ============================================================
  document.addEventListener("click", (e) => {
    const btnEdit = e.target.closest(".btn-edit");
    if (btnEdit && currentView === "normal") {
      deschidePopupEditare(btnEdit.dataset.id);
      return;
    }

    const btnDel = e.target.closest(".btn-delete");
    if (btnDel && currentView === "normal") {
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

    if (e.target.closest(".btn-add") && currentView === "normal") {
      clearAddForm();
      popups.adauga.style.display = "flex";
      return;
    }

    if (e.target.classList.contains("popup-overlay")) {
      e.target.style.display = "none";
    }
  });

  // ============================================================
  // 25. ÎNCHIDERE POPUPURI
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
  // 26. DROPDOWN FILTRU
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
  // 27. SCHIMBARE GESTIUNE
  // ============================================================
  selectGestiune?.addEventListener("change", async () => {
    await incarcaDateTabel();
  });

  // ============================================================
  // 28. INIT
  // ============================================================
  (async function init() {
    await initNomenclator();

    const gestiuneSalvata = localStorage.getItem("user_name") || "cumulat";
    if (selectGestiune) {
      const optiuneGestiune = [...selectGestiune.options].find(
        (opt) => opt.value.toLowerCase() === gestiuneSalvata.toLowerCase()
      );
      selectGestiune.value = optiuneGestiune ? optiuneGestiune.value : "cumulat";
    }

    if (sortField) sortField.value = "priority";
    if (sortOrder) sortOrder.value = "desc";

    await incarcaDateTabel();
    sorteazaTabel();
  })();


  function getUrgentaRank(urgenta) {
  return {
    CRITIC: 0,
    MEDIU: 1,
    SCAZUT: 2,
  }[urgenta] ?? 99;
}

function getStatusRankForPrioritySort(status) {
  return {
    NECOMANDAT: 0,
    COMANDAT: 1,
    RECEPTIONAT: 2,
  }[status] ?? 99;
}

}); 
