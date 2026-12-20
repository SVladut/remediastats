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

  // Afișare conectare utilizator
  const connectedUserElement = document.getElementById("connectedUserGestiune");

  function updateUserDisplayColor() {
    if (!connectedUserElement || !userName) return;

    // Culoarea badge-ului utilizatorului este MEREU din gestiunea lui (userId),
    // indiferent pe ce gestiune se uită în dropdown
    const displayColor = getGestiuneColorFromId(userId) || { bg: "#f0f0f0", text: "#333" };

    connectedUserElement.textContent = userName;
    connectedUserElement.style.backgroundColor = displayColor.bg;
    connectedUserElement.style.color = displayColor.text;
  }

  // ============================================================
  // 1B. MAPARE GESTIUNI (ID -> Nume + Culoare)
  // ============================================================
  const gestiuniMap = {
    1: { name: "Corni", color: "#FF6B6B", textColor: "#fff" },
    2: { name: "Suharau", color: "#4ECDC4", textColor: "#fff" },
    3: { name: "Sulita", color: "#FFE66D", textColor: "#333" },
    4: { name: "Ungureni", color: "#95E1D3", textColor: "#333" },
    5: { name: "Mihalaseni", color: "#C7CEEA", textColor: "#333" },
  };

  function getGestiuneColorFromId(idUser) {
    const gestiune = gestiuniMap[idUser];
    return gestiune ? { bg: gestiune.color, text: gestiune.textColor } : { bg: "#e0e0e0", text: "#333" };
  }

  function getGestiuneNameFromId(idUser) {
    const gestiune = gestiuniMap[idUser];
    return gestiune ? gestiune.name : `Gestiune ${idUser}`;
  }

if (!userRol || !userId) {
  window.location.href = "../login/login.html"; // CORECT
  return;
}

  // ============================================================
  // 2. CONFIG
  // ============================================================
  const API_BASE = window.remediaApiBase;

  // ============================================================
  // 3. STARE
  // ============================================================
  let idActiv = null;
  let randActiv = null;

  // ============================================================
  // 4. ELEMENTE PRINCIPALE
  // ============================================================
  const tableBody = document.getElementById("tableBodySpecial");
  const selectGestiune = document.getElementById("selectGestiune");
  const searchInput = document.getElementById("searchInput");
  const filterBtn = document.getElementById("filterBtn");
  const filterMenu = document.getElementById("filterMenu");
  const btnDeschideAdauga = document.getElementById("btnDeschideAdauga");
  const sortField = document.getElementById("sortField");
  const sortOrder = document.getElementById("sortOrder");

  // ============================================================
  // 5. POPUPURI
  // ============================================================
  const popups = {
    adauga: document.getElementById("popupAdauga"),
    editare: document.getElementById("popupEditare"),
    stergere: document.getElementById("popupStergere"),
    observatii: document.getElementById("popupObs"),
  };

  // ============================================================
  // 6. MAPĂRI STATUS
  // ============================================================
  const statusClass = {
    NECOMANDAT: "s-necomandat",
    COMANDAT: "s-comandat",
    RECEPTIONAT: "s-farmacie",
    RIDICAT: "s-receptionat",
  };

  // ============================================================
  // 7. HELPERS
  // ============================================================
  function formatDateTime(value) {
    if (!value) return "—";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;

    const zi = String(date.getDate()).padStart(2, "0");
    const luna = String(date.getMonth() + 1).padStart(2, "0");
    const an = date.getFullYear();
    const ora = String(date.getHours()).padStart(2, "0");
    const min = String(date.getMinutes()).padStart(2, "0");
    return `${zi}.${luna}.${an} ${ora}:${min}`;
  }

  function safeJsonParse(text) {
    try { return text ? JSON.parse(text) : null; }
    catch { return null; }
  }

  function setBtnLoading(btn, loading, textNormal) {
    if (!btn) return;
    btn.disabled = loading;
    btn.textContent = loading ? "Se procesează..." : textNormal;
  }

  function inchideToatePopupurile() {
    Object.values(popups).forEach((p) => { if (p) p.style.display = "none"; });
    idActiv = null;
    randActiv = null;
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
    const selectedOption = selectGestiune?.selectedOptions?.[0];
    const gestiuneVal = selectGestiune?.value ?? "";

    if (gestiuneVal && gestiuneVal.toLowerCase() === (userName || "").toLowerCase()) {
      return Number(userId);
    }

    const idUser = Number(
      selectedOption?.dataset?.userId ?? selectGestiune?.selectedIndex
    );

    return Number.isInteger(idUser) && idUser > 0 ? idUser : null;
  }

  function parsePositiveInteger(value) {
    const numericValue = Number(value);
    return Number.isInteger(numericValue) && numericValue > 0 ? numericValue : null;
  }

  function updateUIBasedOnPermissions() {
    const ok = arePermisiune();

    if (btnDeschideAdauga) btnDeschideAdauga.style.display = ok ? "" : "none";

    document.querySelectorAll(".actions-cell").forEach((el) => {
      el.style.display = ok ? "" : "none";
    });

    document.querySelectorAll(".status-select-special").forEach((el) => {
      el.disabled = !ok;
    });

    const actionsHeader = document.getElementById("actionsHeader");
    if (actionsHeader) actionsHeader.style.display = ok ? "" : "none";
  }

  function getStatusFilterSelection() {
    return [...document.querySelectorAll('#filterMenu input[type="checkbox"]')]
      .filter((cb) => cb.checked)
      .map((cb) => cb.dataset.value);
  }

  function clearAddForm() {
    ["addNumePacient", "addTelefon", "addMedicament", "addCantitate", "addObservatii"].forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.value = "";
    });
    const addStatus = document.getElementById("addStatus");
    if (addStatus) addStatus.value = "NECOMANDAT";
  }

  // ============================================================
  // 8. CONSTRUIRE RÂND TABEL
  // ============================================================
  function construiesteRand(item) {
    const row = document.createElement("tr");

    row.dataset.id = item.id;
    row.dataset.pacient = item.numePacient || "";
    row.dataset.telefon = item.telefon || "";
    row.dataset.medicament = item.denumireComerciala || "";
    row.dataset.cantitate = item.cantitate || "";
    row.dataset.status = item.statusComanda || "NECOMANDAT";
    row.dataset.observatii = item.observatii || "";
    row.dataset.dataAdaugare = item.dataPropunere || "";
    row.dataset.dataRidicare = item.dataReceptionare || "";

    const cls = statusClass[item.statusComanda || "NECOMANDAT"] || "s-necomandat";
    row.innerHTML = `
      <td>
        <strong>${item.numePacient || "—"}</strong><br>
        <small style="color:#64748b;">${item.telefon || ""}</small>
      </td>

      <td>${item.denumireComerciala || "—"}</td>

      <td style="text-align:center;">${item.cantitate || "—"}</td>

      <td>${item.telefon || "—"}</td>

      <td style="text-align:center;">
        <select class="status-select-special ${cls}" data-id="${item.id}" data-previous="${item.statusComanda || "NECOMANDAT"}">
          <option value="NECOMANDAT" ${item.statusComanda === "NECOMANDAT" ? "selected" : ""}>Necomandat</option>
          <option value="COMANDAT"  ${item.statusComanda === "COMANDAT"  ? "selected" : ""}>Comandat</option>
          <option value="RECEPTIONAT" ${item.statusComanda === "RECEPTIONAT" ? "selected" : ""}>Receptionat</option>
          <option value="RIDICAT"   ${item.statusComanda === "RIDICAT"   ? "selected" : ""}>Ridicat</option>
        </select>
      </td>

      <td style="text-align:center;">
        <button class="btn-obs-trigger" data-id="${item.id}">
          ${item.observatii ? "📝 Vezi" : "💬 Adaugă"}
        </button>
      </td>

      <td class="actions-cell">
        <button class="btn-edit" data-id="${item.id}">✏️ Editează</button>
        <button class="btn-delete" data-id="${item.id}">🗑️ Șterge</button>
      </td>
    `;

    return row;
  }

  // ============================================================
  // 9. ÎNCĂRCARE DATE
  // ============================================================
  const tabel = window.createOrderTable({
    tableBody,
    buildRow: construiesteRand,
    filterAndSort: getComenziFiltrateSiSortate,
    updatePermissions: updateUIBasedOnPermissions,
  });

  function incarcaDateTabel(reset = true) {
    const id = getSelectedUserId();
    const url = selectGestiune.value === "cumulat" || id === null
      ? `${API_BASE}/comenzi-speciale`
      : `${API_BASE}/comenzi-speciale/user/${id}`;
    return tabel.load(url, reset);
  }

  async function aplicaRaspuns(res, lista) {
    const data = safeJsonParse(await res.text());
    const item = data?.data || data;
    if (lista !== tabel.items) return;
    if (item?.id) tabel.upsert(item);
    else await incarcaDateTabel(false);
  }

  function getComenziFiltrateSiSortate(comenzi) {
    const query = searchInput.value.toLowerCase().trim();
    const statusBifate = getStatusFilterSelection();
    const rezultate = comenzi.filter((item) => {
      const status = item.statusComanda || "NECOMANDAT";
      const treceStatus = statusBifate.length ? statusBifate.includes(status) : status !== "RIDICAT";
      return treceStatus && (!query ||
        (item.numePacient || "").toLowerCase().includes(query) ||
        (item.denumireComerciala || "").toLowerCase().includes(query));
    });

    const camp = sortField.value;
    if (!camp) return rezultate;
    const directie = sortOrder.value === "desc" ? -1 : 1;
    const rang = { NECOMANDAT: 0, COMANDAT: 1, RECEPTIONAT: 2, RIDICAT: 3 };
    const cheie = camp === "pacient" ? "numePacient" : "denumireComerciala";
    return rezultate.sort((a, b) => {
      if (camp === "status") {
        return directie * ((rang[a.statusComanda] ?? 0) - (rang[b.statusComanda] ?? 0));
      }
      return directie * (a[cheie] || "").toLowerCase().localeCompare((b[cheie] || "").toLowerCase());
    });
  }

  sortField.addEventListener("change", tabel.refreshResults);
  sortOrder.addEventListener("change", tabel.refreshResults);
  searchInput.addEventListener("input", tabel.refreshResults);
  filterMenu.addEventListener("change", tabel.refreshResults);

  // ============================================================
  // 12. ADĂUGARE
  // ============================================================
  document.getElementById("btnSalveazaAdauga")?.addEventListener("click", async () => {
    const numePacient = document.getElementById("addNumePacient")?.value.trim();
    const telefon = document.getElementById("addTelefon")?.value.trim();
    const medicament = document.getElementById("addMedicament")?.value.trim();
    const cantitateRaw = document.getElementById("addCantitate")?.value.trim();
    const cantitate = parsePositiveInteger(cantitateRaw);
    const status = document.getElementById("addStatus")?.value || "NECOMANDAT";
    const observatii = document.getElementById("addObservatii")?.value.trim();

    if (!numePacient) { alert("⚠️ Completați numele pacientului."); return; }
    if (!medicament) { alert("⚠️ Completați medicamentul."); return; }
    if (!telefon) {
      alert("Completati numarul de telefon.");
      return;
    }
    if (cantitate === null) {
      alert("Cantitatea trebuie sa fie un numar intreg mai mare decat 0.");
      return;
    }
    if ((selectGestiune?.value ?? "cumulat") === "cumulat") {
      alert("⚠️ Selectați o gestiune din dropdown înainte de adăugare.");
      return;
    }

    const payload = {
      idUser: getSelectedUserId(),
      numePacient,
      telefon,
      denumireComerciala: medicament,
      cantitate,
      statusComanda: status,
      urgenta: "SCAZUT",
      observatii: observatii || "",
    };

    const btn = document.getElementById("btnSalveazaAdauga");

    const lista = tabel.items;
    try {
      setBtnLoading(btn, true, "Salvează");

      const res = await fetch(`${API_BASE}/comenzi-speciale`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (!res.ok) {
        const text = await res.text();
        const data = safeJsonParse(text);
        throw new Error(data?.message || `HTTP ${res.status}`);
      }

      clearAddForm();
      inchideToatePopupurile();
      await aplicaRaspuns(res, lista);
    } catch (err) {
      console.error("❌ Eroare adăugare:", err);
      alert(`Eroare la salvare: ${err.message}`);
    } finally {
      setBtnLoading(btn, false, "Salvează");
    }
  });

  // ============================================================
  // 13. DESCHIDERE POPUP EDITARE
  // ============================================================
  function deschidePopupEditare(id) {
    idActiv = id;
    const row = tableBody.querySelector(`tr[data-id="${id}"]`);
    if (!row) return;

    document.getElementById("editNumePacient").value = row.dataset.pacient || "";
    document.getElementById("editTelefon").value = row.dataset.telefon || "";
    document.getElementById("editMedicament").value = row.dataset.medicament || "";
    document.getElementById("editCantitate").value = row.dataset.cantitate || "";
    // Citeşte status din select, nu din dataset (care nu se actualizeaza)
    document.getElementById("editStatus").value = row.querySelector(".status-select-special")?.value || row.dataset.status || "NECOMANDAT";
    document.getElementById("editObservatii").value = row.dataset.observatii || "";
    document.getElementById("editDataAdaugare").value = formatDateTime(row.dataset.dataAdaugare);
    document.getElementById("editDataRidicare").value = formatDateTime(row.dataset.dataRidicare);

    popups.editare.style.display = "flex";
  }

  // ============================================================
  // 14. SALVARE EDITARE
  // ============================================================
  document.getElementById("btnSalveazaEditare")?.addEventListener("click", async (e) => {
    e.preventDefault();
    if (!idActiv) return;

    const row = tableBody.querySelector(`tr[data-id="${idActiv}"]`);
    if (!row) return;

    const payload = {};

    const campos = [
      ["numePacient", "editNumePacient", "pacient"],
      ["telefon", "editTelefon", "telefon"],
      ["denumireComerciala", "editMedicament", "medicament"],
      ["cantitate", "editCantitate", "cantitate"],
      ["observatii", "editObservatii", "observatii"],
    ];

    campos.forEach(([key, inputId, dataKey]) => {
      const val = document.getElementById(inputId)?.value.trim() || "";
      if (val !== (row.dataset[dataKey] || "")) {
        payload[key] = key === "cantitate" ? parsePositiveInteger(val) : val;
      }
    });

    const statusVal = document.getElementById("editStatus")?.value;
    // Compara cu valoarea curenta din select, nu din dataset
    const currentStatus = row.querySelector(".status-select-special")?.value || row.dataset.status || "";
    const statusChanged = statusVal && statusVal !== currentStatus;

    if (!Object.keys(payload).length && !statusChanged) {
      alert("Nu exista modificari de trimis.");
      return;
    }

    if (payload.cantitate !== undefined && payload.cantitate === null) {
      alert("Cantitatea trebuie sa fie un numar intreg mai mare decat 0.");
      return;
    }
    const lista = tabel.items;
    const id = idActiv;
    const btn = document.getElementById("btnSalveazaEditare");

    try {
      setBtnLoading(btn, true, "Salvează Modificările");

      if (Object.keys(payload).length) {
        const res = await fetch(`${API_BASE}/comenzi-speciale/${id}`, {
          method: "PATCH",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        });

        if (!res.ok) {
          const text = await res.text();
          const data = safeJsonParse(text);
          throw new Error(data?.message || `HTTP ${res.status}`);
        }
        await aplicaRaspuns(res, lista);
      }

      if (statusChanged) {
        const resStatus = await fetch(`${API_BASE}/comenzi-speciale/${id}/status`, {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ statusComanda: statusVal }),
        });

        if (!resStatus.ok) {
          const text = await resStatus.text();
          const data = safeJsonParse(text);
          throw new Error(data?.message || `HTTP ${resStatus.status}`);
        }
        await aplicaRaspuns(resStatus, lista);
      }
      inchideToatePopupurile();
    } catch (err) {
      console.error("❌ Eroare editare:", err);
      alert(`Eroare la salvare: ${err.message}`);
    } finally {
      setBtnLoading(btn, false, "Salvează Modificările");
    }
  });

  document.getElementById("formEditare")?.addEventListener("submit", (e) => {
    e.preventDefault();
    e.stopPropagation();
  });

  // ============================================================
  // 15. ȘTERGERE
  // ============================================================
  document.getElementById("btnConfirmaStergere")?.addEventListener("click", async () => {
    if (!idActiv) return;

    const lista = tabel.items;
    const id = idActiv;
    const btn = document.getElementById("btnConfirmaStergere");

    try {
      setBtnLoading(btn, true, "Da, Șterge");

      const res = await fetch(`${API_BASE}/comenzi-speciale/${id}`, {
        method: "DELETE",
      });

      if (!res.ok) throw new Error(`HTTP ${res.status}`);

      inchideToatePopupurile();
      if (lista === tabel.items) tabel.remove(id);
    } catch (err) {
      console.error("❌ Eroare ștergere:", err);
      alert("Eroare la ștergere. Verificați conexiunea cu serverul.");
    } finally {
      setBtnLoading(btn, false, "Da, Șterge");
    }
  });

  // ============================================================
  // 16. UPDATE STATUS DIN TABEL
  // ============================================================
  tableBody?.addEventListener("change", async (e) => {
    const select = e.target.closest(".status-select-special");
    if (!select) return;

    const lista = tabel.items;
    const id = select.dataset.id;
    const statusNou = select.value;
    const statusVechi = select.dataset.previous || "NECOMANDAT";

    select.className = `status-select-special ${statusClass[statusNou] || "s-necomandat"}`;

    try {
      const res = await fetch(`${API_BASE}/comenzi-speciale/${id}/status`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ statusComanda: statusNou }),
      });

      if (!res.ok) {
        const text = await res.text();
        const data = safeJsonParse(text);
        throw new Error(data?.message || `HTTP ${res.status}`);
      }

      select.dataset.previous = statusNou;
      await aplicaRaspuns(res, lista);
    } catch (err) {
      console.error("❌ Eroare status:", err);
      alert(`Eroare la salvarea statusului: ${err.message}`);
      select.value = statusVechi;
      select.className = `status-select-special ${statusClass[statusVechi] || "s-necomandat"}`;
    }
  });

  // ============================================================
  // 17. OBSERVAȚII
  // ============================================================
  document.getElementById("btnSalveazaObs")?.addEventListener("click", async () => {
    if (!idActiv) return;

    const lista = tabel.items;
    const id = idActiv;
    const text = document.getElementById("obsTextarea")?.value.trim() ?? "";

    try {
      const res = await fetch(`${API_BASE}/comenzi-speciale/${id}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ observatii: text }),
      });

      if (!res.ok) throw new Error(`HTTP ${res.status}`);

      inchideToatePopupurile();
      await aplicaRaspuns(res, lista);
    } catch (err) {
      console.error("❌ Eroare salvare observații:", err);
      alert("Eroare la salvarea observațiilor.");
    }
  });

  // ============================================================
  // 18. CLICK DELEGATION
  // ============================================================
  document.addEventListener("click", (e) => {
    // Buton editare
    const btnEdit = e.target.closest(".btn-edit");
    if (btnEdit) {
      deschidePopupEditare(btnEdit.dataset.id);
      return;
    }

    // Buton ștergere
    const btnDel = e.target.closest(".btn-delete");
    if (btnDel) {
      idActiv = btnDel.dataset.id;
      randActiv = btnDel.closest("tr");
      popups.stergere.style.display = "flex";
      return;
    }

    // Buton observații
    const btnObs = e.target.closest(".btn-obs-trigger");
    if (btnObs) {
      idActiv = btnObs.dataset.id;
      randActiv = btnObs.closest("tr");
      const pacient = randActiv?.dataset.pacient || "";
      document.getElementById("obsTitle").textContent = `Observații: ${pacient}`;
      document.getElementById("obsTextarea").value = randActiv?.dataset.observatii || "";
      popups.observatii.style.display = "flex";
      return;
    }

    // Buton adăugare
    if (e.target.closest("#btnDeschideAdauga")) {
      clearAddForm();
      popups.adauga.style.display = "flex";
      return;
    }

    // Click pe overlay = închide
    if (e.target.classList.contains("popup-overlay")) {
      e.target.style.display = "none";
    }
  });

  // ============================================================
  // 19. ÎNCHIDERE POPUPURI
  // ============================================================
  document
    .querySelectorAll(
      ".btn-close, #btnAnuleazaAdauga, #btnAnuleazaEdit, #btnAnuleazaStergere, #btnInchideObs"
    )
    .forEach((btn) => btn.addEventListener("click", inchideToatePopupurile));

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") inchideToatePopupurile();
  });

  // ============================================================
  // 18. SCHIMBARE GESTIUNE
  // ============================================================
  selectGestiune?.addEventListener("change", () => {
    // Salvează selecția curentă în localStorage pentru persistență între pagini
    localStorage.setItem("selectedGestiune", selectGestiune.value);
    updateUserDisplayColor();
    incarcaDateTabel();
  });

  // ============================================================
  // 20. DROPDOWN FILTRU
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
  // 22. INIT
  // ============================================================
  (async function init() {
    // Adminul nu are o gestiune proprie (id-ul lui poate fi -1), deci vede cumulat.
    const esteAdmin = String(userRol || "").toUpperCase() === "ADMIN";
    const userGestiune = esteAdmin
      ? "cumulat"
      : (userName || getGestiuneNameFromId(parseInt(userId, 10))).toLowerCase();
    const gestiuneSalvata = localStorage.getItem("selectedGestiune") || userGestiune || "cumulat";

    if (selectGestiune) {
      const optiuneGestiune = [...selectGestiune.options].find(
        (opt) => opt.value.toLowerCase() === gestiuneSalvata.toLowerCase()
      );
      const optiuneImplicita = [...selectGestiune.options].find(
        (opt) => opt.value.toLowerCase() === userGestiune
      ) || [...selectGestiune.options].find((opt) => opt.value === "cumulat");

      selectGestiune.value = (optiuneGestiune || optiuneImplicita)?.value || "cumulat";
      localStorage.setItem("selectedGestiune", selectGestiune.value);
    }

    // Actualizeaza culoarea badge-ului DUPA ce sunt definite functiile
    updateUserDisplayColor();
    await incarcaDateTabel();
  })();
});
