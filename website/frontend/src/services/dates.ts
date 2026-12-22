export function dateKey(date = new Date()) {
  return new Intl.DateTimeFormat("sv-SE", { timeZone: "Europe/Bucharest", year: "numeric", month: "2-digit", day: "2-digit" }).format(date);
}

export function formatDate(key: string) {
  return key.split('-').reverse().join('/');
}
