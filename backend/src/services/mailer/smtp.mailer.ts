import nodemailer, { Transporter } from 'nodemailer';
import { Mailer, MailMessage } from './mailer';

/** Plain SMTP, e.g. Gmail with an App Password. Works on a VPS or your own PC; most free hosts block it. */
export class SmtpMailer implements Mailer {
  readonly name = 'smtp';
  private readonly transporter: Transporter;

  constructor(
    opts: { host: string; port: number; user: string; pass: string },
    private readonly from: { email: string; name: string },
  ) {
    this.transporter = nodemailer.createTransport({
      host: opts.host,
      port: opts.port,
      secure: opts.port === 465,
      auth: { user: opts.user, pass: opts.pass },
    });
  }

  async send(message: MailMessage): Promise<void> {
    await this.transporter.sendMail({
      from: `${this.from.name} <${this.from.email}>`,
      to: message.to.join(','),
      subject: message.subject,
      html: message.html,
      attachments: message.attachments?.map((a) => ({ filename: a.filename, content: a.content })),
    });
  }
}
