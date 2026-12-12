import { env } from '../../config/env';
import { logger } from '../../lib/logger';
import { BrevoMailer } from './brevo.mailer';
import { Mailer } from './mailer';
import { SmtpMailer } from './smtp.mailer';

function create(): Mailer | null {
  const from = { email: env.MAIL_FROM_EMAIL ?? env.SMTP_USER ?? '', name: env.MAIL_FROM_NAME };

  if (env.MAIL_PROVIDER === 'brevo') {
    if (!env.BREVO_API_KEY || !from.email) {
      logger.warn('MAIL_PROVIDER=brevo needs BREVO_API_KEY and MAIL_FROM_EMAIL: e-mail disabled');
      return null;
    }
    return new BrevoMailer(env.BREVO_API_KEY, from);
  }
  if (env.MAIL_PROVIDER === 'smtp') {
    if (!env.SMTP_USER || !env.SMTP_PASS || !from.email) {
      logger.warn('MAIL_PROVIDER=smtp needs SMTP_USER, SMTP_PASS (and MAIL_FROM_EMAIL): e-mail disabled');
      return null;
    }
    return new SmtpMailer({ host: env.SMTP_HOST, port: env.SMTP_PORT, user: env.SMTP_USER, pass: env.SMTP_PASS }, from);
  }
  return null;
}

/** null = e-mail not configured. */
export const mailer: Mailer | null = create();
