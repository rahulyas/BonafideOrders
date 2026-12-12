import cron from 'node-cron';
import { logger } from '../../lib/logger';
import { dailyReportJob } from './daily-report.job';

const safeRunDue = () =>
  dailyReportJob.runDue().catch((err) => logger.error({ err }, 'Scheduled daily report check failed'));

/**
 * In-process timers. On a free host the process may be asleep at 23:30, so we also
 * (a) re-check every 30 minutes and on start-up, and (b) expose POST /jobs/daily-report for an external cron.
 */
export function startScheduler() {
  cron.schedule('30 23 * * *', safeRunDue, { timezone: 'Asia/Kolkata' });
  setInterval(safeRunDue, 30 * 60 * 1000).unref();
  setTimeout(safeRunDue, 20 * 1000).unref();
  logger.info('Scheduler started (daily report 23:30 IST)');
}
