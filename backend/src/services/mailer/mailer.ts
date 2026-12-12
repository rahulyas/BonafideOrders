export interface MailAttachment {
  filename: string;
  content: string;
}

export interface MailMessage {
  to: string[];
  subject: string;
  html: string;
  attachments?: MailAttachment[];
}

export interface Mailer {
  readonly name: string;
  send(message: MailMessage): Promise<void>;
}
