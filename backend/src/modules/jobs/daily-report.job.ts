import { Prisma } from '@prisma/client';
import { logger } from '../../lib/logger';
import { prisma } from '../../lib/prisma';
import { addDays, istDate, reportDueAt } from '../../lib/time';
import { mailer } from '../../services/mailer';
import { reportService } from '../reports/report.service';
import { reportCsv, reportHtml, reportSubject } from '../reports/report.template';
import { settingService } from '../settings/setting.service';

export type DailyReportResult =
  | 'SENT'
  | 'ALREADY_DONE'
  | 'SKIPPED_EMPTY'
  | 'NO_RECIPIENTS'
  | 'MAIL_NOT_CONFIGURED'
  | 'IN_PROGRESS'
  | 'FAILED';

const STALE_LOCK_MS = 10 * 60 * 1000;

/** The unique `date` row in DailyReportLog doubles as a lock, so two triggers can never send twice. */
async function acquire(date: string, force: boolean): Promise<boolean> {
  try {
    await prisma.dailyReportLog.create({ data: { date, status: 'SENDING' } });
    return true;
  } catch (e) {
    if (!(e instanceof Prisma.PrismaClientKnownRequestError && e.code === 'P2002')) throw e;
  }
  const existing = await prisma.dailyReportLog.findUniqueOrThrow({ where: { date } });
  const staleLock = existing.status === 'SENDING' && Date.now() - existing.updatedAt.getTime() > STALE_LOCK_MS;
  const retry = existing.status === 'FAILED';
  if (force || staleLock || retry) {
    await prisma.dailyReportLog.update({ where: { date }, data: { status: 'SENDING' } });
    return true;
  }
  return false;
}

export const dailyReportJob = {
  /** Sends the report for one IST date (yyyy-mm-dd). */
  async run(date: string, force = false): Promise<DailyReportResult> {
    const emails = await settingService.getReportEmails();
    if (emails.length === 0) return 'NO_RECIPIENTS';
    if (!mailer) return 'MAIL_NOT_CONFIGURED';

    const locked = await acquire(date, force);
    if (!locked) {
      const log = await prisma.dailyReportLog.findUnique({ where: { date } });
      return log?.status === 'SENDING' ? 'IN_PROGRESS' : 'ALREADY_DONE';
    }

    try {
      const report = await reportService.buildDaily(date);
      if (report.orders.length === 0 && !force) {
        await prisma.dailyReportLog.update({ where: { date }, data: { status: 'SKIPPED_EMPTY' } });
        return 'SKIPPED_EMPTY';
      }
      await mailer.send({
        to: emails,
        subject: reportSubject(date),
        html: reportHtml(report),
        attachments: [{ filename: `Bonafide_${date}.csv`, content: reportCsv(report) }],
      });
      await prisma.dailyReportLog.update({ where: { date }, data: { status: 'SENT', recipients: emails.length } });
      logger.info({ date, recipients: emails.length }, 'Daily report sent');
      return 'SENT';
    } catch (err) {
      logger.error({ err, date }, 'Daily report failed');
      await prisma.dailyReportLog.update({ where: { date }, data: { status: 'FAILED' } });
      return 'FAILED';
    }
  },

  /**
   * Sends every report that is due and not yet sent (today after 23:30 IST, and yesterday in case the
   * server was asleep at 23:30). Safe to call as often as you like.
   */
  async runDue(now = new Date()): Promise<Record<string, DailyReportResult>> {
    const today = istDate(now);
    const results: Record<string, DailyReportResult> = {};
    for (const date of [addDays(today, -1), today]) {
      if (now >= reportDueAt(date)) results[date] = await this.run(date);
    }
    return results;
  },
};
