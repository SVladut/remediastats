// ============================================================
// 0. VERIFICARE AUTENTIFICARE
// ============================================================
const userId = localStorage.getItem("user_id");
if (!userId) {
  window.location.href = "login.html";
}

// ============================================================
// 1. VARIABILE GLOBALE
// ============================================================
let taskToDelete = null;
const currentUser = localStorage.getItem("user_name") || "Necunoscut";
let currentTaskView = 'mine';
let currentSort = {
  field: 'deadline',
  direction: 'asc'
};

// ============================================================
// 2. FUNCȚII INTERFAȚĂ
// ============================================================
function toggleSidebar() {
  document.getElementById('sideMenu').classList.toggle('closed');
}

function togglePopup(id) {
  document.getElementById(id).classList.toggle('open');
}


// ============================================================
// 3. BIFARE & CHECKBOX-URI
// ============================================================
function markComplete(rowId, checkbox) {
  const row = document.getElementById(rowId);
  row.setAttribute('data-done', checkbox.checked ? 'true' : 'false');
  checkbox.checked ? row.classList.add('task-completed') : row.classList.remove('task-completed');
  updateCount();
}

function toggleSubtask(cb) {
  cb.closest('.sub-item').classList.toggle('done', cb.checked);
}

function toggleAllCheckboxes(source) {
  document.querySelectorAll('.task-check').forEach(cb => {
    const row = cb.closest('.task-row');
    if (row.style.display !== 'none') {
      cb.checked = source.checked;
      row.setAttribute('data-done', source.checked ? 'true' : 'false');
      source.checked ? row.classList.add('task-completed') : row.classList.remove('task-completed');
    }
  });
  updateCount();
}

// ============================================================
// 4. ȘTERGERE TASK
// ============================================================
function confirmDelete(id) {
  taskToDelete = id;
  togglePopup('popupDelete');
}

function executeDelete() {
  if (taskToDelete) {
    const row = document.getElementById(taskToDelete);
    if (row) row.remove();
    taskToDelete = null;
    updateCount();
  }
  togglePopup('popupDelete');
}

function editTask(id) {
  alert('Se va deschide formularul de editare pentru task-ul: ' + id);
}

// ============================================================
// 5. CREARE TASK NOU
// ============================================================
function saveTask(e) {
  e.preventDefault();

  const form = e.target;
  const desc         = form.querySelector('textarea').value;
  const category     = form.querySelectorAll('select')[0].value;
  const urgency      = form.querySelectorAll('select')[1].value;
  const assigneeName = form.querySelectorAll('select')[2].value;
  const deadlineDate = form.querySelector('input[type="date"]').value;

  if (!desc || !deadlineDate || !assigneeName) return;

  const azi = new Date();
  const luni = ['Ian','Feb','Mar','Apr','Mai','Iun','Iul','Aug','Sep','Oct','Nov','Dec'];

  const isoCreated     = `${azi.getFullYear()}-${String(azi.getMonth()+1).padStart(2,'0')}-${String(azi.getDate()).padStart(2,'0')}`;
  const displayCreated = `${String(azi.getDate()).padStart(2,'0')} ${luni[azi.getMonth()]} ${azi.getFullYear()}`;

  const [y, m, d]      = deadlineDate.split('-');
  const displayDeadline = `${d} ${luni[parseInt(m) - 1]} ${y}`;

  const urgMap = { low: 'Scăzut', med: 'Mediu', high: 'Ridicat' };
  const avatar = assigneeName.substring(0, 2).toUpperCase();
  const newId  = 'task-' + Date.now();

  const newRow = document.createElement('tr');
  newRow.className = 'task-row';
  newRow.id = newId;
  newRow.setAttribute('data-done',     'false');
  newRow.setAttribute('data-category', category);
  newRow.setAttribute('data-person',   assigneeName);
  newRow.setAttribute('data-assigner', currentUser);
  newRow.setAttribute('data-urgency',  urgency);
  newRow.setAttribute('data-deadline', deadlineDate);
  newRow.setAttribute('data-created',  isoCreated);

  newRow.innerHTML = `
    <td style="text-align:center;"><input type="checkbox" class="task-check" onchange="markComplete('${newId}', this)"></td>
    <td><div class="task-info"><span class="task-title">${desc}</span></div></td>
    <td>
      <div class="person-cell">
        <div class="avatar">${avatar}</div>
        <span class="person-name">${assigneeName}</span>
      </div>
    </td>
    <td><span class="date-cell" style="color:#64748b;font-size:0.85rem;">${displayCreated}</span></td>
    <td><span class="date-cell">${displayDeadline}</span></td>
    <td><span class="badge b-${urgency}">${urgMap[urgency]}</span></td>
    <td>
      <div class="actions-cell">
        <button class="btn-icon" onclick="editTask('${newId}')" title="Editează">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/>
            <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
          </svg>
        </button>
        <button class="btn-icon btn-del" onclick="confirmDelete('${newId}')" title="Șterge">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="3 6 5 6 21 6"/>
            <path d="M19 6l-1 14a2 2 0 01-2 2H8a2 2 0 01-2-2L5 6"/>
            <path d="M10 11v6M14 11v6"/>
            <path d="M9 6V4a1 1 0 011-1h4a1 1 0 011 1v2"/>
          </svg>
        </button>
      </div>
    </td>
  `;

  document.getElementById('taskTableBody').prepend(newRow);
  form.reset();
  togglePopup('popupTask');
  setTaskView('delegated');
  sortTable('created');
}

// ============================================================
// 6. VIEW & FILTRARE
// ============================================================
function setTaskView(view) {
  currentTaskView = view;

  document.querySelectorAll('.view-btn').forEach(btn => btn.classList.remove('active'));
  if (view === 'all')       document.getElementById('btnViewAll').classList.add('active');
  if (view === 'mine')      document.getElementById('btnViewMine').classList.add('active');
  if (view === 'delegated') document.getElementById('btnViewDelegated').classList.add('active');

  filterTasks();
}

function filterTasks() {
  const search = document.getElementById('taskSearch').value.toLowerCase();
  const status = document.getElementById('filterStatus').value;
  const person = document.getElementById('filterPerson').value;
  let visibleCount = 0;

  document.querySelectorAll('.task-row').forEach(row => {
    const title    = row.querySelector('.task-title').textContent.toLowerCase();
    const pName    = row.querySelector('.person-name').textContent.toLowerCase();
    const done     = row.getAttribute('data-done') === 'true';
    const assignee = row.getAttribute('data-person');
    const assigner = row.getAttribute('data-assigner');

    const matchSearch = !search || title.includes(search) || pName.includes(search);
    const matchStatus = status === 'all' || (status === 'done' && done) || (status === 'pending' && !done);
    const matchPerson = person === 'all' || assignee === person;

    let matchOwnership = true;
    if (currentTaskView === 'mine')      matchOwnership = (assignee === currentUser);
    else if (currentTaskView === 'delegated') matchOwnership = (assigner === currentUser);

    const shouldShow = matchSearch && matchStatus && matchPerson && matchOwnership;
    row.style.display = shouldShow ? '' : 'none';
    if (shouldShow) visibleCount++;
  });

  const txtTask = visibleCount === 1 ? ' task' : ' task-uri';
  document.getElementById('tasksCount').textContent = visibleCount + txtTask;

  const menuCounter = document.getElementById('menuTaskCount');
  if (menuCounter) menuCounter.textContent = visibleCount;
}

// ============================================================
// 7. SORTARE TABEL
// ============================================================
function updateSortIcons() {
  document.querySelectorAll('th[onclick^="sortTable"]').forEach(th => {
    const icon = th.querySelector('.sort-icon');
    if (!icon) return;
    icon.textContent = '↕';
    const fieldMatch = th.getAttribute('onclick').match(/'([^']+)'/);
    if (fieldMatch && fieldMatch[1] === currentSort.field) {
      icon.textContent = currentSort.direction === 'asc' ? '↑' : '↓';
    }
  });
}

function sortTable(field) {
  if (currentSort.field === field) {
    currentSort.direction = currentSort.direction === 'asc' ? 'desc' : 'asc';
  } else {
    currentSort.field = field;
    currentSort.direction = 'asc';
  }

  updateSortIcons();

  const tbody = document.getElementById('taskTableBody');
  const rows  = Array.from(tbody.querySelectorAll('.task-row'));
  const urgMap = { high: 0, med: 1, low: 2 };

  rows.sort((a, b) => {
    let va, vb;

    if (field === 'created')  { va = a.getAttribute('data-created');  vb = b.getAttribute('data-created'); }
    else if (field === 'deadline') { va = a.getAttribute('data-deadline'); vb = b.getAttribute('data-deadline'); }
    else if (field === 'urgency')  { va = urgMap[a.getAttribute('data-urgency')]; vb = urgMap[b.getAttribute('data-urgency')]; }
    else if (field === 'person')   { va = a.getAttribute('data-person');  vb = b.getAttribute('data-person'); }
    else if (field === 'title')    { va = a.querySelector('.task-title').textContent.toLowerCase(); vb = b.querySelector('.task-title').textContent.toLowerCase(); }

    let result = 0;
    if (va < vb) result = -1;
    else if (va > vb) result = 1;

    return currentSort.direction === 'asc' ? result : -result;
  });

  rows.forEach(r => tbody.appendChild(r));
}

function updateCount() {
  filterTasks();
}

// ============================================================
// 8. PORNIRE APLICAȚIE
// ============================================================
window.addEventListener('DOMContentLoaded', () => {
  setTaskView('mine');
  currentSort.field     = 'deadline';
  currentSort.direction = 'desc';
  sortTable('deadline');
});