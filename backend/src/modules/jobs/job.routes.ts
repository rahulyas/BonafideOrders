import { timingSafeEqual } from 'crypto';
import { RequestHandler, Router } from 'express';
import { z } from 'zod';
import { env } from '../../config/env';
import { asyncHandler } from '../../lib/asyncHandler';
import { badRequest, forbidden } from '../../lib/errors';
import { dailyReportJob } from './daily-report.job';

export const jobRoutes = Router();

const requireCronSecret: RequestHandler = (req, _res, next) => {
  const given = String(req.header('x-cron-secret') ?? '');
  const expected = env.CRON_SECRET ?? '';
  const ok = expected.length > 0 && given.length === expected.length && timingSafeEqual(Buffer.from(given), Buffer.from(expected));
  if (!ok) return next(forbidden('Invalid cron secret', 'BAD_CRON_SECRET'));
  next();
};

const bodySchema = z.object({
  date: z.string().regex(/^\d{4}-\d{2}-\d{2}$/).optional(),
  force: z.boolean().optional(),
});

/**
 * Called by an external scheduler (cron-job.org) at ~23:35 IST. Without a body it sends whatever is due;
 * with {"date":"2026-12-12","force":true} it re-sends that day's report.
 */
jobRoutes.post(
  '/daily-report',
  requireCronSecret,
  asyncHandler(async (req, res) => {
    const parsed = bodySchema.safeParse(req.body ?? {});
    if (!parsed.success) throw badRequest('Invalid body');
    const { date, force } = parsed.data;
    const result = date ? { [date]: await dailyReportJob.run(date, force ?? false) } : await dailyReportJob.runDue();
    res.json({ result });
  }),
);
