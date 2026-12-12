import { z } from 'zod';

export const reportEmailsSchema = z.object({
  emails: z.array(z.string().trim().email().max(120)).max(10),
});
