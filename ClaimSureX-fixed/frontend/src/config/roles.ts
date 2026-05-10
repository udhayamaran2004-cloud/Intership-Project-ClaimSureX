// Role-based access configuration for ClaimSureX
import {
  LayoutDashboard, Bell, ClipboardList, FilePlus, Shield,
  Search, CheckSquare, Scale, Banknote, ShieldAlert,
  Eye, CreditCard, RefreshCw, BarChart2, ShieldCheck, Users,
  LucideIcon,
} from 'lucide-react';

export type UserRole = 'ADMIN' | 'MANAGER' | 'ADJUSTER' | 'INVESTIGATOR' | 'AGENT' | 'CUSTOMER';

export interface NavItem {
  to: string;
  label: string;
  icon: LucideIcon;
  roles: UserRole[];
}

export const ALL_ROLES: UserRole[] = ['ADMIN', 'MANAGER', 'ADJUSTER', 'INVESTIGATOR', 'AGENT', 'CUSTOMER'];
export const STAFF_ROLES: UserRole[] = ['ADMIN', 'MANAGER', 'ADJUSTER', 'INVESTIGATOR', 'AGENT'];

export const NAV_ITEMS: NavItem[] = [
  // ── Everyone ──────────────────────────────────────────────────────────────
  { to: '/',               label: 'Dashboard',       icon: LayoutDashboard, roles: ALL_ROLES },
  { to: '/notifications',  label: 'Notifications',   icon: Bell,            roles: ALL_ROLES },

  // ── Customer + filing staff ───────────────────────────────────────────────
  { to: '/claims',         label: 'Claims',          icon: ClipboardList,   roles: ['ADMIN', 'MANAGER', 'AGENT', 'ADJUSTER', 'CUSTOMER'] },
  { to: '/claims/new',     label: 'File Claim',      icon: FilePlus,        roles: ['ADMIN', 'MANAGER', 'AGENT', 'CUSTOMER'] },
  { to: '/policies',       label: 'Policies',        icon: Shield,          roles: ['ADMIN', 'MANAGER', 'AGENT', 'CUSTOMER'] },

  // ── Adjuster / Claims workflow ────────────────────────────────────────────
  { to: '/assessments',    label: 'Assessments',     icon: Search,          roles: ['ADMIN', 'MANAGER', 'ADJUSTER', 'INVESTIGATOR'] },
  { to: '/adjuster-tasks', label: 'My Tasks',        icon: CheckSquare,     roles: ['ADMIN', 'MANAGER', 'ADJUSTER'] },
  { to: '/adjudications',  label: 'Adjudications',   icon: Scale,           roles: ['ADMIN', 'MANAGER', 'ADJUSTER'] },
  { to: '/settlements',    label: 'Settlements',     icon: Banknote,        roles: ['ADMIN', 'MANAGER', 'ADJUSTER'] },

  // ── Investigator ──────────────────────────────────────────────────────────
  { to: '/fraud-checks',   label: 'Fraud Checks',    icon: ShieldAlert,     roles: ['ADMIN', 'MANAGER', 'INVESTIGATOR'] },
  { to: '/investigations', label: 'Investigations',  icon: Eye,             roles: ['ADMIN', 'MANAGER', 'INVESTIGATOR'] },

  // ── Manager / Admin ───────────────────────────────────────────────────────
  { to: '/payments',       label: 'Payments',        icon: CreditCard,      roles: ['ADMIN', 'MANAGER'] },
  { to: '/recoveries',     label: 'Recoveries',      icon: RefreshCw,       roles: ['ADMIN', 'MANAGER'] },
  { to: '/analytics',      label: 'Analytics',       icon: BarChart2,       roles: ['ADMIN', 'MANAGER'] },
  { to: '/compliance',     label: 'Compliance',      icon: ShieldCheck,     roles: ['ADMIN', 'MANAGER', 'INVESTIGATOR'] },

  // ── Admin only ────────────────────────────────────────────────────────────
  { to: '/users',          label: 'Audit & Users',   icon: Users,           roles: ['ADMIN'] },
];

export const canAccess = (role: string | null, allowedRoles: UserRole[]): boolean => {
  if (!role) return false;
  return allowedRoles.includes(role.replace('ROLE_', '') as UserRole);
};
