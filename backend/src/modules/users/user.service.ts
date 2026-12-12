import bcrypt from 'bcryptjs';
import { Prisma, Role } from '@prisma/client';
import { conflict, notFound } from '../../lib/errors';
import { userRepository } from './user.repository';
import { z } from 'zod';
import { createStaffSchema, permissionsSchema } from './user.schemas';

type CreateStaffInput = z.infer<typeof createStaffSchema>;
type Permissions = z.infer<typeof permissionsSchema>;

export const userService = {
  listStaff: () => userRepository.listStaff(),

  async createStaff(input: CreateStaffInput) {
    try {
      return await userRepository.create({
        name: input.name,
        email: input.email,
        passwordHash: await bcrypt.hash(input.password, 10),
        role: Role.STAFF,
        ...input.permissions,
      });
    } catch (e) {
      if (e instanceof Prisma.PrismaClientKnownRequestError && e.code === 'P2002') {
        throw conflict('This email is already registered', 'EMAIL_IN_USE');
      }
      throw e;
    }
  },

  async updatePermissions(id: string, permissions: Permissions) {
    await this.requireStaff(id);
    return userRepository.update(id, permissions);
  },

  async setActive(id: string, active: boolean) {
    await this.requireStaff(id);
    return userRepository.update(id, { active });
  },

  async requireStaff(id: string) {
    const user = await userRepository.findById(id);
    if (!user || user.role !== Role.STAFF) throw notFound('Staff member not found');
    return user;
  },

  /** Creates the first admin from ADMIN_* env vars when the database has none. */
  async ensureAdmin(opts: { name: string; email?: string; password?: string }): Promise<'exists' | 'created' | 'skipped'> {
    if ((await userRepository.countAdmins()) > 0) return 'exists';
    if (!opts.email || !opts.password) return 'skipped';
    await userRepository.create({
      name: opts.name,
      email: opts.email.toLowerCase(),
      passwordHash: await bcrypt.hash(opts.password, 10),
      role: Role.ADMIN,
      cancelOrders: true,
      viewReports: true,
    });
    return 'created';
  },
};
