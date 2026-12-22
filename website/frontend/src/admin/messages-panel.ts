import { api } from '../services/api';

type Message = { id: number; name: string; email: string; message: string; receivedAt: string };
const list = document.querySelector('#messages-list')!;
const status = document.querySelector('#messages-status')!;
const next = document.querySelector<HTMLButtonElement>('#messages-next')!;
const previous = document.querySelector<HTMLButtonElement>('#messages-prev')!;
const date = new Intl.DateTimeFormat('ro-RO',{ dateStyle:'medium',timeStyle:'short',timeZone:'Europe/Bucharest' });
let page = 0;
let version = 0;

export async function renderMessages() {
  const request = ++version;
  status.textContent = 'Se încarcă mesajele…';
  previous.disabled = next.disabled = true;
  try {
    const messages = await api<Message[]>('/admin/messages?page=' + page);
    if (request !== version) return;
    if (!messages.length && page > 0) { page--; return renderMessages(); }
    status.textContent = messages.length ? 'Pagina ' + (page + 1) : 'Nu există mesaje.';
    previous.disabled = page === 0;
    next.disabled = messages.length < 30;
    list.replaceChildren(...messages.map(item => {
      const row = document.createElement('article');
      row.className = 'admin-card contact-message';
      const name = document.createElement('h2');
      name.textContent = item.name;
      const meta = document.createElement('p');
      meta.textContent = item.email + ' · ' + date.format(new Date(item.receivedAt));
      const body = document.createElement('p');
      body.className = 'message-body';
      body.textContent = item.message;
      const remove = document.createElement('button');
      remove.type = 'button';
      remove.className = 'admin-action';
      remove.textContent = 'Șterge';
      remove.setAttribute('aria-label','Șterge mesajul de la ' + item.name);
      remove.addEventListener('click',async () => {
        if (!window.confirm('Ștergi mesajul de la „' + item.name + '”?')) return;
        remove.disabled = true;
        try {
          await api('/admin/messages/' + item.id,'DELETE');
          await renderMessages();
        } catch (error) {
          status.textContent = error instanceof Error ? error.message : 'Mesajul nu a putut fi șters.';
          remove.disabled = false;
        }
      });
      row.append(name,meta,body,remove);
      return row;
    }));
  } catch (error) {
    if (version === request) status.textContent = error instanceof Error ? error.message : 'Mesajele nu au putut fi încărcate.';
  }
}

previous.addEventListener('click',() => { page--; void renderMessages(); });
next.addEventListener('click',() => { page++; void renderMessages(); });
