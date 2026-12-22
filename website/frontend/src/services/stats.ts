import { api, ApiError } from './api';
import { dateKey } from './dates';
import { createUuid } from './ids';

type Counts = { accesses:number; visitors:number; clicks:number; callers:number };
type Report = { total:Counts; daily:(Counts & {day:string})[]; pharmacies:(Counts & {id:string})[] };
export const consentKey = 'remedia-analytics-consent-v2';
const visitorKey = 'remedia-analytics-visitor';
const websitePreview = document.documentElement.hasAttribute('data-website-preview');

export function dayOffset(offset: number) {
  const date = new Date(dateKey() + 'T12:00:00Z');
  date.setUTCDate(date.getUTCDate() + offset);
  return date.toISOString().slice(0,10);
}

export const StatsService = {
  consent() {
    try { return localStorage.getItem(consentKey); } catch { return null; }
  },
  async setConsent(accepted: boolean) {
    if (!accepted) {
      localStorage.setItem(consentKey,'declined');
      localStorage.removeItem(visitorKey);
    }
    if (!websitePreview) await api('/analytics/consent','POST',{ accepted });
    if (accepted) localStorage.setItem(consentKey,'accepted');
  },
  async record(type: 'view' | 'call', pharmacy?: string) {
    if (websitePreview || this.consent() !== 'accepted') return;
    let visitor = localStorage.getItem(visitorKey);
    if (!visitor) {
      visitor = createUuid();
      localStorage.setItem(visitorKey,visitor);
    }
    const event = { type,visitor,pharmacy };
    try {
      await api('/analytics/events','POST',event);
    } catch (error) {
      if (!(error instanceof ApiError) || error.details.code !== 'consent_required') throw error;
      if (this.consent() === 'accepted') {
        await this.setConsent(true);
        if (this.consent() === 'accepted') await api('/analytics/events','POST',event);
      }
    }
  },
  report({ from,to }: { from:string; to:string }) {
    return api<Report>('/admin/stats?' + new URLSearchParams({ from,to }));
  },
};
