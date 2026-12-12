import { Mailer, MailMessage } from './mailer';

/** Brevo (free: 300 mails/day) over HTTPS port 443, which free hosts do not block (unlike SMTP). */
export class BrevoMailer implements Mailer {
  readonly name = 'brevo';

  constructor(
    private readonly apiKey: string,
    private readonly from: { email: string; name: string },
  ) {}

  async send(message: MailMessage): Promise<void> {
    const res = await fetch('https://api.brevo.com/v3/smtp/email', {
      method: 'POST',
      headers: { 'api-key': this.apiKey, 'content-type': 'application/json', accept: 'application/json' },
      body: JSON.stringify({
        sender: this.from,
        to: message.to.map((email) => ({ email })),
        subject: message.subject,
        htmlContent: message.html,
        attachment: message.attachments?.map((a) => ({
          name: a.filename,
          content: Buffer.from(a.content, 'utf8').toString('base64'),
        })),
      }),
    });
    if (!res.ok) throw new Error(`Brevo responded ${res.status}: ${await res.text()}`);
  }
}
