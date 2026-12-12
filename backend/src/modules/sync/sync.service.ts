import { toBatchDto } from '../bowls/bowl.mapper';
import { bowlRepository } from '../bowls/bowl.repository';
import { toOrderDto } from '../orders/order.mapper';
import { orderRepository } from '../orders/order.repository';

export const syncService = {
  /**
   * Returns everything that changed on the server since `since` (a server-clock cursor in ms).
   * Orders are paged; bowl batches are few, so they are always returned whole.
   * The phone repeats the call while hasMore is true, then stores `cursor` for next time.
   */
  async pull(since: number, limit: number) {
    const sinceDate = new Date(since);
    const [orders, batches] = await Promise.all([
      orderRepository.changedSince(sinceDate, limit),
      bowlRepository.changedSince(sinceDate),
    ]);

    const hasMore = orders.length === limit;
    const lastOrder = orders.length ? orders[orders.length - 1].syncedAt.getTime() : since;
    const lastBatch = batches.length ? batches[batches.length - 1].syncedAt.getTime() : since;
    const cursor = hasMore ? lastOrder : Math.max(since, lastOrder, lastBatch);

    return {
      orders: orders.map(toOrderDto),
      batches: batches.map(toBatchDto),
      cursor,
      hasMore,
    };
  },
};
