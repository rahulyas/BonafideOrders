import type { Order, OrderItem } from '@prisma/client';

export type OrderWithItems = Order & { items: OrderItem[] };

export const toOrderDto = (o: OrderWithItems) => ({
  id: o.id,
  orderNumber: o.orderNumber,
  customerName: o.customerName,
  status: o.status,
  createdBy: o.createdBy,
  createdByName: o.createdByName,
  createdAt: o.createdAt.getTime(),
  updatedAt: o.updatedAt.getTime(),
  items: o.items.map((i) => ({
    menuItemId: i.menuItemId,
    name: i.name,
    unitPrice: i.unitPrice,
    quantity: i.quantity,
    bowlSize: i.bowlSize,
  })),
});

export const orderTotal = (items: { unitPrice: number; quantity: number }[]): number =>
  items.reduce((sum, i) => sum + i.unitPrice * i.quantity, 0);
