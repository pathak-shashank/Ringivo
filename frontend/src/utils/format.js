export function formatDateTime(value) {
  if (!value) return '-';
  try {
    const date = new Date(value);
    if (isNaN(date.getTime())) return '-';
    return new Intl.DateTimeFormat(undefined, {
      dateStyle: 'medium',
      timeStyle: 'short'
    }).format(date);
  } catch (e) {
    return '-';
  }
}

export function formatDate(value) {
  if (!value) return '-';
  try {
    const date = new Date(value);
    if (isNaN(date.getTime())) return '-';
    return new Intl.DateTimeFormat(undefined, { dateStyle: 'medium' }).format(date);
  } catch (e) {
    return '-';
  }
}

export function formatRelativeTime(value) {
  if (!value) return '';
  try {
    const date = new Date(value);
    if (isNaN(date.getTime())) return '';
    const now = new Date();
    const diffInSeconds = Math.floor((now - date) / 1000);

    if (diffInSeconds < 60) return 'just now';
    
    const diffInMinutes = Math.floor(diffInSeconds / 60);
    if (diffInMinutes < 60) return `${diffInMinutes}m ago`;
    
    const diffInHours = Math.floor(diffInMinutes / 60);
    if (diffInHours < 24) return `${diffInHours}h ago`;
    
    const diffInDays = Math.floor(diffInHours / 24);
    if (diffInDays < 7) return `${diffInDays}d ago`;
    
    return formatDate(value);
  } catch (e) {
    return '';
  }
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
