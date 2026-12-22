import { StatsService, dayOffset } from '../services/stats';
import { formatDate } from '../services/dates';

const form = document.querySelector<HTMLFormElement>('#stats-filters')!;
const status = document.querySelector<HTMLElement>('#stats-status')!;
const results = document.querySelector<HTMLElement>('#stats-results')!;
const days = document.querySelector('#stats-days')!;
const stores = Array.from(document.querySelectorAll<HTMLTableRowElement>('#stats-pharmacies tr'));
const chart = document.querySelector('#stats-chart')!;
const metrics = Array.from(document.querySelectorAll<HTMLElement>('[data-metric]'));
const formatter = new Intl.NumberFormat('ro-RO');
let request = 0;

export async function renderStats() {
  const snapshot = ++request;
  status.textContent = 'Se încarcă statisticile…';
  results.hidden = true;
  const values = new FormData(form);
  const preset = values.get('range');
  const custom = preset === 'custom';
  form.querySelectorAll<HTMLElement>('[data-custom-date]').forEach(label => { label.hidden = !custom; });
  const from = custom ? String(values.get('from')) : dayOffset(preset === 'today' ? 0 : 1 - Number(preset));
  const to = custom ? String(values.get('to')) : dayOffset(0);
  if (!from || !to || from > to) {
    status.textContent = 'Alege o perioadă validă.';
    return;
  }
  if (new Date(to).getTime() - new Date(from).getTime() >= 366 * 86400000) {
    status.textContent = 'Alege un interval de cel mult 366 de zile.';
    return;
  }
  try {
    const report = await StatsService.report({ from,to });
    if (snapshot !== request) return;
    status.textContent = report.total.accesses || report.total.clicks
      ? 'Date colectate după acord.'
      : 'Nu există activitate înregistrată pentru intervalul ales.';
    results.hidden = false;
    for (const element of metrics) {
      element.textContent = formatter.format(report.total[element.dataset.metric as keyof typeof report.total]);
    }
    for (const [index, item] of report.pharmacies.entries()) {
      stores[index].cells[1].textContent = formatter.format(item.callers);
      stores[index].cells[2].textContent = formatter.format(item.clicks);
    }
    const max = Math.max(1, ...report.daily.flatMap(day => [day.accesses, day.clicks]));
    const rows = [], bars = [];
    for (const day of report.daily) {
      const row = document.createElement('tr');
      for (const value of [formatDate(day.day), day.accesses, day.visitors, day.callers, day.clicks]) {
        row.insertCell().textContent = typeof value === 'number' ? formatter.format(value) : value;
      }
      rows.push(row);
      const group = document.createElement('div');
      group.className = 'chart-day';
      group.title = formatDate(day.day) + ' · ' + day.accesses + ' accesări · ' + day.clicks + ' apăsări';
      for (const value of [day.accesses, day.clicks]) {
        const bar = document.createElement('i');
        bar.style.height = 100 * value / max + '%';
        group.append(bar);
      }
      const label = document.createElement('small');
      label.textContent = formatDate(day.day).slice(0,5);
      group.append(label);
      bars.push(group);
    }
    days.replaceChildren(...rows);
    chart.replaceChildren(...bars);
  } catch {
    if (snapshot === request) status.textContent = 'Statisticile nu au putut fi încărcate.';
  }
}

(form.elements.namedItem('from') as HTMLInputElement).value = dayOffset(-6);
(form.elements.namedItem('to') as HTMLInputElement).value = dayOffset(0);
form.addEventListener('change', () => void renderStats());
form.addEventListener('submit', event => { event.preventDefault(); void renderStats(); });
