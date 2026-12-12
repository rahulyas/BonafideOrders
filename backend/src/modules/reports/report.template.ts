import { istTime, prettyDate } from '../../lib/time';
import { orderTotal } from '../orders/order.mapper';
import { DailyReport } from './report.service';

const esc = (s: string) =>
  s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

const csvCell = (v: string | number) => `"${String(v).replace(/"/g, '""')}"`;

export const reportSubject = (date: string) => `Bonafide Daily Sales Report – ${prettyDate(date)}`;

export function reportHtml(r: DailyReport): string {
  const rows = r.items
    .map(
      (i) =>
        `<tr><td>${esc(i.name)}</td><td style="text-align:right">${i.quantity}</td><td style="text-align:right">₹${i.revenue}</td></tr>`,
    )
    .join('');
  const left = (n: number | null) => (n === null ? '-' : String(n));
  return `
<div style="font-family:Arial,sans-serif;max-width:560px">
  <h2 style="color:#1E6FD9;margin-bottom:4px">Bonafide - Daily Sales Report</h2>
  <p style="margin-top:0;color:#555">${prettyDate(r.date)}</p>
  <table cellpadding="6" style="border-collapse:collapse;width:100%;background:#FFF8EC">
    <tr><td>Orders (excluding cancelled)</td><td style="text-align:right"><b>${r.validOrders.length}</b></td></tr>
    <tr><td>Revenue</td><td style="text-align:right"><b>₹${r.revenue}</b></td></tr>
    <tr><td>Big bowls sold</td><td style="text-align:right">${r.bigSold}</td></tr>
    <tr><td>Small bowls sold</td><td style="text-align:right">${r.smallSold}</td></tr>
    <tr><td>Big bowls remaining</td><td style="text-align:right">${left(r.bigRemaining)}</td></tr>
    <tr><td>Small bowls remaining</td><td style="text-align:right">${left(r.smallRemaining)}</td></tr>
  </table>
  <h3>Item sales</h3>
  <table cellpadding="6" style="border-collapse:collapse;width:100%" border="1" bordercolor="#ddd">
    <tr style="background:#eee"><th align="left">Item</th><th>Qty</th><th>Revenue</th></tr>
    ${rows || '<tr><td colspan="3">No sales</td></tr>'}
  </table>
  <p style="color:#777">The full order list is attached as a CSV file (opens in Excel).</p>
</div>`;
}

export function reportCsv(r: DailyReport): string {
  const lines = [['Order #', 'Time (IST)', 'Customer', 'Taken by', 'Status', 'Items', 'Total'].map(csvCell).join(',')];
  for (const o of r.orders) {
    lines.push(
      [
        o.orderNumber,
        istTime(o.createdAt),
        o.customerName || 'Walk-in',
        o.createdByName,
        o.status,
        o.items.map((i) => `${i.quantity}x ${i.name}`).join('; '),
        orderTotal(o.items),
      ]
        .map(csvCell)
        .join(','),
    );
  }
  lines.push('', ['Item', 'Quantity', 'Revenue'].map(csvCell).join(','));
  for (const i of r.items) lines.push([i.name, i.quantity, i.revenue].map(csvCell).join(','));
  return lines.join('\n');
}
