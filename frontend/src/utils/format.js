export function formatDateTime(value) {
  if (!value) return '-';
  return new Intl.DateTimeFormat(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short'
  }).format(new Date(value));
}

export function formatDate(value) {
  if (!value) return '-';
  return new Intl.DateTimeFormat(undefined, { dateStyle: 'medium' }).format(new Date(value));
}

export function statusColor(status) {
  switch (status) {
    case 'CONFIRMED':
    case 'RECOVERED':
      return 'success';
    case 'CALLBACK_REQUESTED':
      return 'warning';
    case 'BOOKED':
    case 'WHATSAPP_SENT':
      return 'info';
    case 'CANCELLED':
    case 'NO_SHOW':
      return 'error';
    case 'COMPLETED':
      return 'secondary';
    default:
      return 'default';
  }
}

export function toOffsetDateTime(date, time) {
  if (!date || !time) return null;
  return new Date(`${date}T${time}:00`).toISOString();
}
