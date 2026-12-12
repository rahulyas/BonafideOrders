import { prisma } from '../../lib/prisma';

const REPORT_EMAILS = 'reportEmails';

export const settingService = {
  async getReportEmails(): Promise<string[]> {
    const row = await prisma.setting.findUnique({ where: { key: REPORT_EMAILS } });
    return Array.isArray(row?.value) ? (row!.value as string[]) : [];
  },

  async setReportEmails(emails: string[]): Promise<string[]> {
    const unique = [...new Set(emails.map((e) => e.trim().toLowerCase()))];
    await prisma.setting.upsert({
      where: { key: REPORT_EMAILS },
      create: { key: REPORT_EMAILS, value: unique },
      update: { value: unique },
    });
    return unique;
  },
};
