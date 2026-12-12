import { OrderStatus } from '@prisma/client';
import { prisma } from '../../lib/prisma';
import { istDayRange } from '../../lib/time';
import { bowlRepository } from '../bowls/bowl.repository';
import { OrderWithItems, orderTotal } from '../orders/order.mapper';

export interface ItemRow {
  name: string;
  quantity: number;
  revenue: number;
}

export interface DailyReport {
  date: string;
  orders: OrderWithItems[];
  validOrders: OrderWithItems[];
  revenue: number;
  items: ItemRow[];
  bigSold: number;
  smallSold: number;
  bigRemaining: number | null;
  smallRemaining: number | null;
}

export const reportService = {
  async buildDaily(date: string): Promise<DailyReport> {
    const { start, end } = istDayRange(date);
    const orders = await prisma.order.findMany({
      where: { createdAt: { gte: start, lt: end } },
      include: { items: true },
      orderBy: { createdAt: 'asc' },
    });
    const validOrders = orders.filter((o) => o.status !== OrderStatus.CANCELLED);

    const byName = new Map<string, ItemRow>();
    let bigSold = 0;
    let smallSold = 0;
    for (const o of validOrders) {
      for (const i of o.items) {
        const row = byName.get(i.name) ?? { name: i.name, quantity: 0, revenue: 0 };
        row.quantity += i.quantity;
        row.revenue += i.quantity * i.unitPrice;
        byName.set(i.name, row);
        if (i.bowlSize === 'BIG') bigSold += i.quantity;
        if (i.bowlSize === 'SMALL') smallSold += i.quantity;
      }
    }

    const batch = await bowlRepository.activeBatch();
    let bigRemaining: number | null = null;
    let smallRemaining: number | null = null;
    if (batch) {
      const used = await bowlRepository.usage(batch);
      bigRemaining = Math.max(0, batch.bigTotal - used.big);
      smallRemaining = Math.max(0, batch.smallTotal - used.small);
    }

    return {
      date,
      orders,
      validOrders,
      revenue: validOrders.reduce((s, o) => s + orderTotal(o.items), 0),
      items: [...byName.values()].sort((a, b) => b.quantity - a.quantity || a.name.localeCompare(b.name)),
      bigSold,
      smallSold,
      bigRemaining,
      smallRemaining,
    };
  },
};
