import { Prisma, Role } from '@prisma/client';
import { prisma } from '../../lib/prisma';

export const userRepository = {
  findById: (id: string) => prisma.user.findUnique({ where: { id } }),
  findByEmail: (email: string) => prisma.user.findUnique({ where: { email } }),
  listStaff: () => prisma.user.findMany({ where: { role: Role.STAFF }, orderBy: { name: 'asc' } }),
  countAdmins: () => prisma.user.count({ where: { role: Role.ADMIN } }),
  create: (data: Prisma.UserCreateInput) => prisma.user.create({ data }),
  update: (id: string, data: Prisma.UserUpdateInput) => prisma.user.update({ where: { id }, data }),
};
