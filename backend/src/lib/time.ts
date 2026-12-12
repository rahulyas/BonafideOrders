/** The shop works in Indian Standard Time (UTC+05:30, no daylight saving). */
const IST_MS = 330 * 60 * 1000;
const DAY_MS = 24 * 60 * 60 * 1000;
export const REPORT_HOUR = 23;
export const REPORT_MINUTE = 30;

/** yyyy-mm-dd of the given instant, in IST. */
export const istDate = (d: Date): string => new Date(d.getTime() + IST_MS).toISOString().slice(0, 10);

/** HH:mm of the given instant, in IST. */
export const istTime = (d: Date): string => new Date(d.getTime() + IST_MS).toISOString().slice(11, 16);

export const addDays = (ymd: string, days: number): string =>
  new Date(Date.parse(`${ymd}T00:00:00Z`) + days * DAY_MS).toISOString().slice(0, 10);

/** [start, end) of an IST calendar day as real instants. */
export const istDayRange = (ymd: string): { start: Date; end: Date } => {
  const start = Date.parse(`${ymd}T00:00:00Z`) - IST_MS;
  return { start: new Date(start), end: new Date(start + DAY_MS) };
};

/** The moment the daily report for that IST date becomes due (23:30 IST). */
export const reportDueAt = (ymd: string): Date =>
  new Date(istDayRange(ymd).start.getTime() + (REPORT_HOUR * 60 + REPORT_MINUTE) * 60 * 1000);

export const prettyDate = (ymd: string): string =>
  new Date(`${ymd}T00:00:00Z`).toLocaleDateString('en-GB', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    timeZone: 'UTC',
  });
