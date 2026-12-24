// Mirrors Order.getItemsSummary() on the backend - same logic, same
// output shape, so an order reads the same whether it's rendered by
// the customer's order list, admin's order list, or a notification.
export function orderItemsSummary(items) {
  if (!items || items.length === 0) return '';

  const first = items[0];
  let summary = first.productName;

  const attrs = [];
  if (first.color) attrs.push(`رنگ: ${first.color}`);
  if (first.size) attrs.push(`سایز: ${first.size}`);
  if (attrs.length > 0) summary += ` (${attrs.join('، ')})`;

  if (items.length > 1) {
    summary += ` و ${items.length - 1} کالای دیگر`;
  }

  return summary;
}
