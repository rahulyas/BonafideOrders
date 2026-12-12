import { Router } from 'express';
import { asyncHandler } from '../../lib/asyncHandler';
import { authenticate, requireAdmin } from '../../middleware/auth';
import { validate } from '../../middleware/validate';
import { reportEmailsSchema } from './setting.schemas';
import { settingService } from './setting.service';

export const settingRoutes = Router();

settingRoutes.use(authenticate);

settingRoutes.get(
  '/report-emails',
  asyncHandler(async (_req, res) => {
    res.json({ emails: await settingService.getReportEmails() });
  }),
);

settingRoutes.put(
  '/report-emails',
  requireAdmin,
  validate(reportEmailsSchema),
  asyncHandler(async (req, res) => {
    res.json({ emails: await settingService.setReportEmails(req.body.emails) });
  }),
);
