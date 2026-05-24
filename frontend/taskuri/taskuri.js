// ============================================================
// 0. CONFIG SI AUTENTIFICARE
// ============================================================
const API_BASE = "https://remediastats.onrender.com/api";

const userIdRaw = localStorage.getItem("user_id");
const userRole = localStorage.getItem("user_rol");
const currentUser = localStorage.getItem("user_name") || "Necunoscut";
const currentUserId = Number(userIdRaw);

if (!userIdRaw) {
  window.location.href = "../login/login.html";
}

// ============================================================
// 1. STARE
// ============================================================
let taskToDelete = null;
let taskToEdit = null;
let tasks = [];
let gestiuni = [];
let currentTaskView = "mine";
let currentSort = {
  field: "deadline",
  direction: "asc",
};

const priorityToBackend = {
  low: "SCAZUTA",
  med: "MEDIE",
  high: "RIDICATA",
};

const backendToPriority = {
  SCAZUTA: "low",
  MEDIE: "med",
  RIDICATA: "high",
  CRITICA: "high",
};

const priorityLabels = {
  low: "Scazut",
  med: "Mediu",
  high: "Ridicat",
};

const backendPriorityRank = {
  CRITICA: 0,
  RIDICATA: 1,
  MEDIE: 2,
  SCAZUTA: 3,
};

// ============================================================
// 2. HELPERS
// ============================================================
function unwrapResponse(responseData) {
  if (Array.isArray(responseData)) return responseData;
  return responseData?.data || responseData?.content || responseData?.items || [];
}

function getCurrentGestiune() {
  return gestiuni.find(
    (g) => (g.nume || "").toLowerCase() === currentUser.toLowerCase()
  );
}

function getGestiuneName(id) {
  const gestiune = gestiuni.find((g) => String(g.id) === String(id));
  return gestiune?.nume || (id ? `Gestiune #${id}` : "-");
}

function getInitials(name) {
  return (name || "-").slice(0, 2).toUpperCase();
}

function escapeHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;");
}

function isDone(task) {
  return task.status === "FINALIZAT" || task.finalizat === true;
}

function isAdmin() {
  return String(userRole || "").toUpperCase() === "ADMIN";
}

function isTaskCreator(task) {
  return String(task?.createdBy || "") === String(currentUserId);
}

function isTaskAssignedHere(task) {
  const currentGestiune = getCurrentGestiune();
  return Boolean(
    String(task?.assignedTo || "") === String(currentUserId) ||
      (currentGestiune && String(task?.gestiuneId || "") === String(currentGestiune.id))
  );
}

function canManageTask(task) {
  return isAdmin() || isTaskCreator(task);
}

function canUpdateTaskStatus(task) {
  return canManageTask(task) || isTaskAssignedHere(task);
}

function normalizeDate(value) {
  if (!value) return "";
  return String(value).slice(0, 10);
}

function formatDate(value) {
  const iso = normalizeDate(value);
  if (!iso) return "-";

  const [year, month, day] = iso.split("-").map(Number);
  const date = new Date(year, month - 1, day);

  if (Number.isNaN(date.getTime())) return iso;

  return new Intl.DateTimeFormat("ro-RO", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  }).format(date);
}

function formatDateTimeDate(value) {
  return formatDate(value);
}

function getDeadlineClass(dueDate, done) {
  if (!dueDate || done) return "";

  const today = new Date();
  today.setHours(0, 0, 0, 0);

  const [year, month, day] = normalizeDate(dueDate).split("-").map(Number);
  const deadline = new Date(year, month - 1, day);

  if (Number.isNaN(deadline.getTime())) return "";
  if (deadline < today) return "overdue";

  const diffDays = Math.ceil((deadline - today) / (1000 * 60 * 60 * 24));
  return diffDays <= 3 ? "soon" : "";
}

function setBtnLoading(btn, loading, textNormal) {
  if (!btn) return;
  btn.disabled = loading;
  btn.textContent = loading ? "Se proceseaza..." : textNormal;
}

function notify(message) {
  if (typeof window.showAppToast === "function") {
    window.showAppToast(message);
  } else {
    console.warn(message);
  }
}

function getCategoryFromDescription(description) {
  const match = String(description || "").match(/^Categorie:\s*(.+)$/i);
  return match ? match[1].trim() : "General";
}

async function requestJson(url, options = {}) {
  const res = await fetch(url, options);
  const text = await res.text();
  let data = null;

  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = null;
  }

  if (!res.ok) {
    throw new Error(data?.message || data?.error || `HTTP ${res.status}`);
  }

  return data;
}

// ============================================================
// 3. FUNCTII INTERFATA
// ============================================================
function toggleSidebar() {
  document.getElementById("sideMenu")?.classList.toggle("closed");
}

function handleLogout() {
  localStorage.removeItem("user_id");
  localStorage.removeItem("user_name");
  localStorage.removeItem("user_rol");
  window.location.href = "../login/login.html";
}

function togglePopup(id) {
  document.getElementById(id)?.classList.toggle("open");
}

function populateGestiuneSelects() {
  const filterPerson = document.getElementById("filterPerson");
  const assigneeSelect = document.getElementById("taskAssignee");
  const editAssigneeSelect = document.getElementById("editTaskAssignee");

  if (filterPerson) {
    filterPerson.innerHTML = '<option value="all">Toate gestiunile</option>';
  }

  if (assigneeSelect) {
    assigneeSelect.innerHTML = '<option value="">Selecteaza gestiunea...</option>';
  }

  if (editAssigneeSelect) {
    editAssigneeSelect.innerHTML = '<option value="">Selecteaza gestiunea...</option>';
  }

  gestiuni.forEach((gestiune) => {
    if (filterPerson) {
      const opt = document.createElement("option");
      opt.value = String(gestiune.id);
      opt.textContent = gestiune.nume || `Gestiune #${gestiune.id}`;
      filterPerson.appendChild(opt);
    }

    if (assigneeSelect) {
      const opt = document.createElement("option");
      opt.value = String(gestiune.id);
      opt.textContent = gestiune.nume || `Gestiune #${gestiune.id}`;
      assigneeSelect.appendChild(opt);
    }

    if (editAssigneeSelect) {
      const opt = document.createElement("option");
      opt.value = String(gestiune.id);
      opt.textContent = gestiune.nume || `Gestiune #${gestiune.id}`;
      editAssigneeSelect.appendChild(opt);
    }
  });
}

// ============================================================
// 4. API
// ============================================================
async function loadGestiuni() {
  const data = await requestJson(`${API_BASE}/gestiuni/active`);
  gestiuni = unwrapResponse(data);
  populateGestiuneSelects();
}

async function loadTasks() {
  const tbody = document.getElementById("taskTableBody");
  if (tbody) {
    tbody.innerHTML =
      '<tr><td colspan="7" style="text-align:center;color:#64748b;">Se incarca taskurile...</td></tr>';
  }

  const data = await requestJson(`${API_BASE}/taskuri?sortBy=dueDate&sortOrder=asc`);
  tasks = unwrapResponse(data);
  renderTasks();
}

async function refreshTasks() {
  try {
    await loadTasks();
  } catch (err) {
    console.error("Eroare incarcare taskuri:", err);
    const tbody = document.getElementById("taskTableBody");
    if (tbody) {
      tbody.innerHTML =
        '<tr><td colspan="7" style="text-align:center;color:red;">Eroare la conectarea cu serverul.</td></tr>';
    }
  }
}

// ============================================================
// 5. RANDARE
// ============================================================
function buildTaskRow(task) {
  const row = document.createElement("tr");
  const id = String(task.id);
  const done = isDone(task);
  const priorityKey = backendToPriority[task.priority] || "med";
  const gestiuneName = getGestiuneName(task.gestiuneId);
  const dueDate = normalizeDate(task.dueDate);
  const createdDate = normalizeDate(task.createdAt);
  const canManage = canManageTask(task);
  const canToggleStatus = canUpdateTaskStatus(task);

  row.className = `task-row${done ? " task-completed" : ""}`;
  row.id = `task-${id}`;
  row.dataset.id = id;
  row.dataset.done = done ? "true" : "false";
  row.dataset.category = "";
  row.dataset.person = String(task.gestiuneId || "");
  row.dataset.assigner = String(task.createdBy || "");
  row.dataset.assignedTo = String(task.assignedTo || "");
  row.dataset.urgency = priorityKey;
  row.dataset.priority = task.priority || "MEDIE";
  row.dataset.deadline = dueDate;
  row.dataset.created = createdDate;
  row.dataset.title = task.title || "";
  row.dataset.status = task.status || "DE_FACUT";

  const details = [task.description, task.observatii]
    .filter(Boolean)
    .map((text) => `<label class="sub-item">${escapeHtml(text)}</label>`)
    .join("");

  row.innerHTML = `
    <td style="text-align:center;">
      <input type="checkbox" class="task-check" ${done ? "checked" : ""} ${canToggleStatus ? "" : "disabled"} onchange="markComplete('${id}', this)">
    </td>
    <td>
      <div class="task-info">
        <span class="task-title">${escapeHtml(task.title || "-")}</span>
        ${details ? `<div class="subtask-list">${details}</div>` : ""}
      </div>
    </td>
    <td>
      <div class="person-cell">
        <div class="avatar">${escapeHtml(getInitials(gestiuneName))}</div>
        <span class="person-name">${escapeHtml(gestiuneName)}</span>
      </div>
    </td>
    <td><span class="date-cell" style="color:#64748b;font-size:0.85rem;">${formatDateTimeDate(task.createdAt)}</span></td>
    <td><span class="date-cell ${getDeadlineClass(dueDate, done)}">${formatDate(dueDate)}</span></td>
    <td><span class="badge b-${priorityKey}">${priorityLabels[priorityKey]}</span></td>
    <td>
      <div class="actions-cell">
        ${canManage ? `<button class="btn-icon" onclick="editTask('${id}')" title="Editeaza">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/>
            <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
          </svg>
        </button>
        <button class="btn-icon btn-del" onclick="confirmDelete('${id}')" title="Sterge">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="3 6 5 6 21 6"/>
            <path d="M19 6l-1 14a2 2 0 01-2 2H8a2 2 0 01-2-2L5 6"/>
            <path d="M10 11v6M14 11v6"/>
            <path d="M9 6V4a1 1 0 011-1h4a1 1 0 011 1v2"/>
          </svg>
        </button>` : `<span class="muted-action">-</span>`}
      </div>
    </td>
  `;

  return row;
}

function renderTasks() {
  const tbody = document.getElementById("taskTableBody");
  if (!tbody) return;

  tbody.innerHTML = "";

  if (!tasks.length) {
    tbody.innerHTML =
      '<tr><td colspan="7" style="text-align:center;color:#64748b;">Nu exista taskuri.</td></tr>';
    updateCount();
    return;
  }

  tasks.forEach((task) => tbody.appendChild(buildTaskRow(task)));
  sortTable(currentSort.field, true);
  filterTasks();
}

// ============================================================
// 6. BIFARE & CHECKBOX-URI
// ============================================================
async function markComplete(id, checkbox) {
  const task = tasks.find((item) => String(item.id) === String(id));
  if (!task) return;
  if (!canUpdateTaskStatus(task)) {
    checkbox.checked = isDone(task);
    notify("Nu ai permisiune sa modifici statusul acestui task.");
    return;
  }

  const previousChecked = !checkbox.checked;
  const nextStatus = checkbox.checked ? "FINALIZAT" : "DE_FACUT";

  try {
    await requestJson(`${API_BASE}/taskuri/${id}/status`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        status: nextStatus,
        updatedBy: Number.isFinite(currentUserId) ? currentUserId : null,
      }),
    });

    await refreshTasks();
  } catch (err) {
    checkbox.checked = previousChecked;
    console.error("Eroare actualizare status task:", err);
    notify(`Eroare la actualizarea statusului: ${err.message}`);
  }
}

function toggleSubtask(cb) {
  cb.closest(".sub-item")?.classList.toggle("done", cb.checked);
}

async function toggleAllCheckboxes(source) {
  const visibleCheckboxes = Array.from(document.querySelectorAll(".task-check"))
    .filter((cb) => !cb.disabled && cb.closest(".task-row")?.style.display !== "none");

  for (const cb of visibleCheckboxes) {
    if (cb.checked !== source.checked) {
      cb.checked = source.checked;
      await markComplete(cb.closest(".task-row")?.dataset.id, cb);
    }
  }
}

// ============================================================
// 7. STERGERE / EDITARE
// ============================================================
function confirmDelete(id) {
  const task = tasks.find((item) => String(item.id) === String(id));
  if (!canManageTask(task)) {
    notify("Doar creatorul taskului sau un admin poate sterge taskul.");
    return;
  }

  taskToDelete = id;
  togglePopup("popupDelete");
}

async function executeDelete() {
  if (!taskToDelete) {
    togglePopup("popupDelete");
    return;
  }

  try {
    const task = tasks.find((item) => String(item.id) === String(taskToDelete));
    if (!canManageTask(task)) {
      throw new Error("Nu ai permisiune sa stergi acest task.");
    }

    await requestJson(`${API_BASE}/taskuri/${taskToDelete}`, {
      method: "DELETE",
    });

    taskToDelete = null;
    togglePopup("popupDelete");
    await refreshTasks();
  } catch (err) {
    console.error("Eroare stergere task:", err);
    notify(`Eroare la stergere: ${err.message}`);
  }
}

function editTask(id) {
  const task = tasks.find((item) => String(item.id) === String(id));
  if (!task) return;
  if (!canManageTask(task)) {
    notify("Doar creatorul taskului sau un admin poate edita taskul.");
    return;
  }

  taskToEdit = task;

  const idInput = document.getElementById("editTaskId");
  const titleInput = document.getElementById("editTaskTitle");
  const categorySelect = document.getElementById("editTaskCategory");
  const prioritySelect = document.getElementById("editTaskPriority");
  const assigneeSelect = document.getElementById("editTaskAssignee");
  const deadlineInput = document.getElementById("editTaskDeadline");

  if (idInput) idInput.value = String(task.id);
  if (titleInput) titleInput.value = task.title || "";
  if (categorySelect) {
    const category = getCategoryFromDescription(task.description);
    categorySelect.value = [...categorySelect.options].some((opt) => opt.value === category)
      ? category
      : "General";
  }
  if (prioritySelect) prioritySelect.value = backendToPriority[task.priority] || "med";
  if (assigneeSelect) assigneeSelect.value = String(task.gestiuneId || "");
  if (deadlineInput) deadlineInput.value = normalizeDate(task.dueDate);

  document.getElementById("popupEditTask")?.classList.add("open");
  setTimeout(() => titleInput?.focus(), 80);
}

function closeEditTaskPopup() {
  document.getElementById("popupEditTask")?.classList.remove("open");
  taskToEdit = null;
}

async function saveEditedTask(e) {
  e.preventDefault();

  if (!taskToEdit || !canManageTask(taskToEdit)) {
    notify("Nu ai permisiune sa editezi acest task.");
    return;
  }

  const btn = document.getElementById("btnSaveEditTask");
  const id = document.getElementById("editTaskId")?.value;
  const title = document.getElementById("editTaskTitle")?.value || "";
  const category = document.getElementById("editTaskCategory")?.value || "";
  const priority = document.getElementById("editTaskPriority")?.value || "med";
  const gestiuneId = Number(document.getElementById("editTaskAssignee")?.value);
  const dueDate = document.getElementById("editTaskDeadline")?.value || "";

  const trimmedTitle = title.trim();
  if (!trimmedTitle) {
    notify("Descrierea taskului este obligatorie.");
    return;
  }

  if (!dueDate || !Number.isFinite(gestiuneId) || gestiuneId <= 0) {
    notify("Completeaza gestiunea si deadline-ul.");
    return;
  }

  try {
    setBtnLoading(btn, true, "Salveaza Modificarile");

    await requestJson(`${API_BASE}/taskuri/${id}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        title: trimmedTitle,
        description: category ? `Categorie: ${category}` : null,
        priority: priorityToBackend[priority] || "MEDIE",
        gestiuneId,
        dueDate,
        updatedBy: Number.isFinite(currentUserId) ? currentUserId : null,
      }),
    });

    closeEditTaskPopup();
    notify("Task actualizat.");
    await refreshTasks();
  } catch (err) {
    console.error("Eroare editare task:", err);
    notify(`Eroare la editare: ${err.message}`);
  } finally {
    setBtnLoading(btn, false, "Salveaza Modificarile");
  }
}

// ============================================================
// 8. CREARE TASK NOU
// ============================================================
async function saveTask(e) {
  e.preventDefault();

  const form = e.target;
  const btn = form.querySelector(".btn-save");
  const desc = form.querySelector("textarea")?.value.trim();
  const category = document.getElementById("taskCategory")?.value || "";
  const urgency = document.getElementById("taskPriority")?.value || "med";
  const gestiuneId = Number(document.getElementById("taskAssignee")?.value);
  const deadlineDate = document.getElementById("taskDeadline")?.value || "";

  if (!desc || !deadlineDate || !Number.isFinite(gestiuneId) || gestiuneId <= 0) {
    notify("Completeaza descrierea, gestiunea si deadline-ul.");
    return;
  }

  const payload = {
    title: desc,
    description: category ? `Categorie: ${category}` : null,
    status: "DE_FACUT",
    priority: priorityToBackend[urgency] || "MEDIE",
    dueDate: deadlineDate,
    gestiuneId,
    createdBy: Number.isFinite(currentUserId) ? currentUserId : null,
  };

  try {
    setBtnLoading(btn, true, "Salveaza Task");

    await requestJson(`${API_BASE}/taskuri`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });

    form.reset();
    togglePopup("popupTask");
    setTaskView("delegated");
    notify("Task creat.");
    await refreshTasks();
  } catch (err) {
    console.error("Eroare creare task:", err);
    notify(`Eroare la salvare: ${err.message}`);
  } finally {
    setBtnLoading(btn, false, "Salveaza Task");
  }
}

// ============================================================
// 9. VIEW & FILTRARE
// ============================================================
function setTaskView(view) {
  currentTaskView = view;

  document.querySelectorAll(".view-btn").forEach((btn) => btn.classList.remove("active"));
  if (view === "all") document.getElementById("btnViewAll")?.classList.add("active");
  if (view === "mine") document.getElementById("btnViewMine")?.classList.add("active");
  if (view === "delegated") document.getElementById("btnViewDelegated")?.classList.add("active");

  filterTasks();
}

function filterTasks() {
  const search = document.getElementById("taskSearch")?.value.toLowerCase() || "";
  const status = document.getElementById("filterStatus")?.value || "all";
  const person = document.getElementById("filterPerson")?.value || "all";
  const currentGestiune = getCurrentGestiune();
  let visibleCount = 0;

  document.querySelectorAll(".task-row").forEach((row) => {
    const title = row.querySelector(".task-title")?.textContent.toLowerCase() || "";
    const pName = row.querySelector(".person-name")?.textContent.toLowerCase() || "";
    const done = row.dataset.done === "true";
    const gestiuneId = row.dataset.person;
    const assignedTo = row.dataset.assignedTo;
    const createdBy = row.dataset.assigner;

    const matchSearch = !search || title.includes(search) || pName.includes(search);
    const matchStatus =
      status === "all" ||
      (status === "done" && done) ||
      (status === "pending" && !done);
    const matchPerson = person === "all" || gestiuneId === person;

    let matchOwnership = true;
    if (currentTaskView === "mine") {
      matchOwnership =
        (currentGestiune && gestiuneId === String(currentGestiune.id)) ||
        assignedTo === String(currentUserId);
    } else if (currentTaskView === "delegated") {
      matchOwnership = createdBy === String(currentUserId);
    }

    const shouldShow = matchSearch && matchStatus && matchPerson && matchOwnership;
    row.style.display = shouldShow ? "" : "none";
    if (shouldShow) visibleCount++;
  });

  const txtTask = visibleCount === 1 ? " task" : " task-uri";
  const tasksCount = document.getElementById("tasksCount");
  if (tasksCount) tasksCount.textContent = visibleCount + txtTask;

  const menuCounter = document.getElementById("menuTaskCount");
  if (menuCounter) menuCounter.textContent = visibleCount;
}

// ============================================================
// 10. SORTARE TABEL
// ============================================================
function updateSortIcons() {
  document.querySelectorAll('th[onclick^="sortTable"]').forEach((th) => {
    const icon = th.querySelector(".sort-icon");
    if (!icon) return;

    icon.textContent = "-";
    const fieldMatch = th.getAttribute("onclick").match(/'([^']+)'/);
    if (fieldMatch && fieldMatch[1] === currentSort.field) {
      icon.textContent = currentSort.direction === "asc" ? "^" : "v";
    }
  });
}

function sortTable(field, keepDirection = false) {
  if (!keepDirection) {
    if (currentSort.field === field) {
      currentSort.direction = currentSort.direction === "asc" ? "desc" : "asc";
    } else {
      currentSort.field = field;
      currentSort.direction = "asc";
    }
  }

  updateSortIcons();

  const tbody = document.getElementById("taskTableBody");
  const rows = Array.from(tbody?.querySelectorAll(".task-row") || []);

  rows.sort((a, b) => {
    let va = "";
    let vb = "";

    if (field === "created") {
      va = a.dataset.created || "";
      vb = b.dataset.created || "";
    } else if (field === "deadline") {
      va = a.dataset.deadline || "";
      vb = b.dataset.deadline || "";
    } else if (field === "urgency") {
      va = backendPriorityRank[a.dataset.priority] ?? 99;
      vb = backendPriorityRank[b.dataset.priority] ?? 99;
    } else if (field === "person") {
      va = a.querySelector(".person-name")?.textContent.toLowerCase() || "";
      vb = b.querySelector(".person-name")?.textContent.toLowerCase() || "";
    } else if (field === "title") {
      va = a.dataset.title.toLowerCase();
      vb = b.dataset.title.toLowerCase();
    }

    let result = 0;
    if (typeof va === "number" && typeof vb === "number") {
      result = va - vb;
    } else {
      result = String(va).localeCompare(String(vb), "ro");
    }

    return currentSort.direction === "asc" ? result : -result;
  });

  rows.forEach((row) => tbody.appendChild(row));
}

function updateCount() {
  filterTasks();
}

// ============================================================
// 11. PORNIRE APLICATIE
// ============================================================
window.addEventListener("DOMContentLoaded", async () => {
  document.querySelectorAll(".popup-overlay").forEach((overlay) => {
    overlay.addEventListener("click", (event) => {
      if (event.target !== overlay) return;

      if (overlay.id === "popupEditTask") {
        closeEditTaskPopup();
      } else {
        overlay.classList.remove("open");
      }
    });
  });

  document.addEventListener("keydown", (event) => {
    if (event.key !== "Escape") return;
    document.querySelectorAll(".popup-overlay.open").forEach((overlay) => {
      overlay.classList.remove("open");
    });
    taskToEdit = null;
  });

  try {
    await loadGestiuni();
    await loadTasks();
  } catch (err) {
    console.error("Eroare initializare taskuri:", err);
    const tbody = document.getElementById("taskTableBody");
    if (tbody) {
      tbody.innerHTML =
        '<tr><td colspan="7" style="text-align:center;color:red;">Eroare la conectarea cu serverul.</td></tr>';
    }
  }

  setTaskView(userRole === "ADMIN" ? "all" : "mine");
});
