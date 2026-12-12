import type { User } from '@prisma/client';

export const toUserDto = (u: User) => ({
  id: u.id,
  name: u.name,
  email: u.email,
  role: u.role,
  active: u.active,
  permissions: {
    createOrders: u.createOrders,
    editOrders: u.editOrders,
    changeStatus: u.changeStatus,
    cancelOrders: u.cancelOrders,
    viewBowlStock: u.viewBowlStock,
    viewReports: u.viewReports,
  },
});

export type UserDto = ReturnType<typeof toUserDto>;
