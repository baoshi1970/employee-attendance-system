import { type ClassValue, clsx } from "clsx"
import { twMerge } from "tailwind-merge"

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}

export function formatDate(date: Date | string): string {
  return new Intl.DateTimeFormat('en-US', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  }).format(new Date(date))
}

export function formatTime(date: Date | string): string {
  return new Intl.DateTimeFormat('en-US', {
    hour: '2-digit',
    minute: '2-digit'
  }).format(new Date(date))
}

export function formatDateTime(date: Date | string): string {
  return new Intl.DateTimeFormat('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  }).format(new Date(date))
}

export function calculateWorkHours(checkIn: Date, checkOut: Date): number {
  const diffMs = checkOut.getTime() - checkIn.getTime()
  const diffHours = diffMs / (1000 * 60 * 60)
  return Math.round(diffHours * 100) / 100
}

export function getAttendanceStatus(status: string): {
  label: string;
  color: string;
} {
  const statusMap = {
    PRESENT: { label: 'Present', color: 'bg-green-100 text-green-800' },
    LATE: { label: 'Late', color: 'bg-yellow-100 text-yellow-800' },
    EARLY_LEAVE: { label: 'Early Leave', color: 'bg-orange-100 text-orange-800' },
    ABSENT: { label: 'Absent', color: 'bg-red-100 text-red-800' },
  };

  return statusMap[status as keyof typeof statusMap] || {
    label: status,
    color: 'bg-gray-100 text-gray-800'
  };
}

export function truncateEmail(email: string): string {
  const [username, domain] = email.split('@');
  if (username.length <= 3) return email;

  const truncatedUsername = username.substring(0, 3) + '***';
  return `${truncatedUsername}@${domain}`;
}

export function getInitials(name: string): string {
  return name
    .split(' ')
    .map(word => word[0])
    .join('')
    .toUpperCase()
    .substring(0, 2);
}