import {
  Activity,
  Bell,
  Bot,
  Building2,
  ClipboardCheck,
  Droplets,
  History,
  LayoutDashboard,
  Search,
  Settings,
  Siren,
  type LucideIcon,
} from 'lucide-react';

export interface NavItem {
  id: string;
  label: string;
  path: string;
  icon: LucideIcon;
  section: 'core' | 'donor' | 'resources';
  description: string;
}

export const APP_NAV_ITEMS: NavItem[] = [
  {
    id: 'dashboard',
    label: 'Dashboard',
    path: '/',
    icon: LayoutDashboard,
    section: 'core',
    description: 'Overview and quick access to blood donation and search workflows.',
  },
  {
    id: 'find-donors',
    label: 'Find Donors',
    path: '/find-donors',
    icon: Search,
    section: 'core',
    description: 'Search compatible registered donors and view live MapLibre locations.',
  },
  {
    id: 'emergency',
    label: 'Emergency',
    path: '/emergency',
    icon: Siren,
    section: 'core',
    description: 'Broadcast urgent blood requests with geofence radius alerts.',
  },
  {
    id: 'requests',
    label: 'Blood Requests',
    path: '/requests',
    icon: Droplets,
    section: 'core',
    description: 'Track active blood requests, AI matches, and request timelines.',
  },
  {
    id: 'ai-guide',
    label: 'AI Blood Guide',
    path: '/ai-guide',
    icon: Bot,
    section: 'core',
    description: 'WHO & NBTC educational blood guidance powered by Gemini RAG.',
  },
  {
    id: 'eligibility',
    label: 'Eligibility',
    path: '/eligibility',
    icon: ClipboardCheck,
    section: 'donor',
    description: 'Assess donor readiness and medical deferral guidelines.',
  },
  {
    id: 'donations',
    label: 'Donation History',
    path: '/donations',
    icon: History,
    section: 'donor',
    description: 'View recorded blood donations and rest-period status.',
  },
  {
    id: 'facilities',
    label: 'Facilities',
    path: '/facilities',
    icon: Building2,
    section: 'resources',
    description: 'Browse verified blood banks and partner hospitals.',
  },
  {
    id: 'compatibility',
    label: 'Blood Compatibility',
    path: '/compatibility',
    icon: Activity,
    section: 'resources',
    description: 'Interactive ABO and Rh blood group compatibility reference.',
  },
  {
    id: 'notifications',
    label: 'Notifications',
    path: '/notifications',
    icon: Bell,
    section: 'resources',
    description: 'Nearby donor alerts and blood request status notifications.',
  },
  {
    id: 'settings',
    label: 'Settings',
    path: '/settings',
    icon: Settings,
    section: 'resources',
    description: 'Profile preferences, role switching, and application info.',
  },
];
