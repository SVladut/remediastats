import { AuthService } from '../services/auth';
import { renderStats } from './stats-panel';
import { refreshBlog } from './blog-panel';
import { renderMessages } from './messages-panel';

const login = document.querySelector<HTMLElement>('#login-view')!;
const dashboard = document.querySelector<HTMLElement>('#dashboard')!;
const form = document.querySelector<HTMLFormElement>('#login-form')!;
const password = document.querySelector<HTMLInputElement>('#admin-password')!;
const submit = form.querySelector<HTMLButtonElement>('button')!;
const status = document.querySelector<HTMLElement>('#login-status')!;
const tabs = Array.from(document.querySelectorAll<HTMLButtonElement>('[data-tab]'));
let timer: ReturnType<typeof setTimeout>;
let busy = false;

function selectTab(name: string) {
  tabs.forEach(tab => {
    if (tab.dataset.tab === name) tab.setAttribute('aria-current','true');
    else tab.removeAttribute('aria-current');
  });
  document.querySelectorAll<HTMLElement>('[data-panel]').forEach(panel => {
    panel.hidden = panel.dataset.panel !== name;
  });
  const heading = document.querySelector<HTMLElement>('[data-panel="' + name + '"] h1');
  if (heading) {
    heading.tabIndex = -1;
    heading.focus();
  }
  if (name === 'stats') void renderStats();
  else if (name === 'messages') void renderMessages();
  else void refreshBlog();
}

function showDashboard() {
  clearTimeout(timer);
  login.hidden = true;
  dashboard.hidden = false;
  selectTab('stats');
}

function showLogin() {
  dashboard.hidden = true;
  login.hidden = false;
  form.reset();
}

function updateLock(until: number) {
  clearTimeout(timer);
  const remaining = Math.ceil((until - Date.now()) / 1000);
  submit.disabled = remaining > 0;
  password.disabled = remaining > 0;
  status.textContent = remaining > 0 ? 'Prea multe încercări. Încearcă din nou peste ' + remaining + ' s.' : '';
  if (remaining > 0) timer = setTimeout(() => updateLock(until), 250);
}

async function start() {
  submit.disabled = true;
  try {
    const session = await AuthService.session();
    if (!session.configured) {
      status.textContent = 'Autentificarea nu este încă configurată.';
      return;
    }
    if (session.authenticated) {
      showDashboard();
      return;
    }
    updateLock(session.lockUntil);
  } catch {
    status.textContent = 'Sesiunea nu a putut fi deschisă. Reîncarcă pagina.';
  }
}

form.addEventListener('submit', async event => {
  event.preventDefault();
  if (busy) return;
  busy = true;
  submit.disabled = true;
  status.textContent = 'Se verifică parola…';
  try {
    const result = await AuthService.login(password.value);
    form.reset();
    if (result.authenticated) showDashboard();
    else if (result.lockUntil) updateLock(result.lockUntil);
    else {
      status.textContent = 'Parolă incorectă. Încercări rămase: ' + result.remaining + '.';
      submit.disabled = false;
      password.focus();
    }
  } catch {
    status.textContent = 'Autentificarea nu este disponibilă în acest browser.';
    submit.disabled = false;
  } finally {
    busy = false;
  }
});

tabs.forEach(tab => tab.addEventListener('click', () => selectTab(tab.dataset.tab!)));
document.querySelector('#logout')!.addEventListener('click', async () => {
  try {
    await AuthService.logout();
    showLogin();
    updateLock(0);
    status.textContent = 'Te-ai delogat.';
    password.focus();
  } catch {
    document.querySelector('#admin-status')!.textContent = 'Delogarea nu a putut fi finalizată.';
  }
});
void start();
