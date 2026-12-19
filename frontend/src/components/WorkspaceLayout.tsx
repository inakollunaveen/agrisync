import { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  BarChart3, Bell, CalendarDays, ClipboardList, Compass, Home, LayoutDashboard,
  LogOut, MapPin, Menu, MessageSquareWarning, Route, Search, ShieldCheck,
  Star, Store, Tractor, Truck, User, Users, Wallet, X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { BackendBanner } from './BackendBanner';
import { roleLabel } from '../lib/roleRoutes';
import type { RoleName } from '../types/api';

interface NavEntry {
  to: string;
  label: string;
  icon: typeof Home;
}

const MENU_BY_ROLE: Record<RoleName, NavEntry[]> = {
  FARMER: [
    { to: '/farmer/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/farmer/farms', label: 'My Farms', icon: Home },
    { to: '/farmer/find-machinery', label: 'Find Machinery', icon: Search },
    { to: '/farmer/nearby-farmers', label: 'Find Nearby Farmers', icon: Compass },
    { to: '/farmer/machinery-requests', label: 'Machinery Requests', icon: Tractor },
    { to: '/farmer/transport-requests', label: 'Transportation Requests', icon: Truck },
    { to: '/farmer/proposals', label: 'Cooperative Proposals', icon: Users },
    { to: '/farmer/bookings', label: 'My Bookings', icon: ClipboardList },
    { to: '/farmer/savings', label: 'Savings', icon: Wallet },
    { to: '/notifications', label: 'Notifications', icon: Bell },
    { to: '/profile', label: 'Profile', icon: User },
  ],
  MACHINERY_OWNER: [
    { to: '/machinery-owner/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/machinery-owner/machinery', label: 'My Machinery', icon: Tractor },
    { to: '/machinery-owner/add-machinery', label: 'Add Machinery', icon: CalendarDays },
    { to: '/machinery-owner/availability', label: 'Availability', icon: CalendarDays },
    { to: '/machinery-owner/bookings', label: 'Booking Requests', icon: ClipboardList },
    { to: '/machinery-owner/earnings', label: 'Earnings', icon: Wallet },
    { to: '/machinery-owner/reviews', label: 'Reviews', icon: Star },
    { to: '/notifications', label: 'Notifications', icon: Bell },
    { to: '/profile', label: 'Profile', icon: User },
  ],
  VEHICLE_OWNER: [
    { to: '/vehicle-owner/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/vehicle-owner/vehicles', label: 'My Vehicles', icon: Truck },
    { to: '/vehicle-owner/add-vehicle', label: 'Add Vehicle', icon: CalendarDays },
    { to: '/vehicle-owner/availability', label: 'Availability', icon: CalendarDays },
    { to: '/vehicle-owner/transport-requests', label: 'Transportation Requests', icon: ClipboardList },
    { to: '/vehicle-owner/trips', label: 'Trip Management', icon: Route },
    { to: '/vehicle-owner/earnings', label: 'Earnings', icon: Wallet },
    { to: '/notifications', label: 'Notifications', icon: Bell },
    { to: '/profile', label: 'Profile', icon: User },
  ],
  ADMIN: [
    { to: '/admin/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/admin/users', label: 'User Management', icon: Users },
    { to: '/admin/verification', label: 'Resource Verification', icon: ShieldCheck },
    { to: '/admin/locations', label: 'Location Management', icon: MapPin },
    { to: '/admin/connectivity', label: 'Road Connectivity', icon: Route },
    { to: '/admin/markets', label: 'Agricultural Markets', icon: Store },
    { to: '/admin/bookings', label: 'Booking Monitoring', icon: ClipboardList },
    { to: '/admin/complaints', label: 'Complaints', icon: MessageSquareWarning },
    { to: '/admin/analytics', label: 'Analytics', icon: BarChart3 },
    { to: '/notifications', label: 'Notifications', icon: Bell },
    { to: '/profile', label: 'Profile', icon: User },
  ],
};

export function WorkspaceLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  if (!user) return null;
  const items = MENU_BY_ROLE[user.role];

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <div className="min-h-screen flex flex-col bg-[#F7F6F1] text-[#1A211D]">
      <BackendBanner />
      <div className="flex-1 flex">
        {sidebarOpen && (
          <div
            className="fixed inset-0 z-40 bg-black/30 lg:hidden"
            onClick={() => setSidebarOpen(false)}
          />
        )}

        <aside
          className={`fixed lg:sticky top-0 left-0 z-50 lg:z-20 h-screen w-64 bg-[#143D2B] text-[#E9F0EC] flex flex-col transition-transform duration-200 ${
            sidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
          }`}
        >
          <div className="h-16 px-5 flex items-center justify-between border-b border-white/10">
            <Link to="/" className="font-display text-xl font-semibold tracking-tight text-white">
              AgriSync
            </Link>
            <button
              type="button"
              onClick={() => setSidebarOpen(false)}
              className="lg:hidden text-white/80 hover:text-white"
              aria-label="Close navigation menu"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          <div className="px-5 py-3 border-b border-white/10">
            <p className="text-xs text-white/65">{roleLabel(user.role)}</p>
            <p className="text-sm font-medium text-white truncate">{user.fullName}</p>
          </div>

          <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-1">
            {items.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  onClick={() => setSidebarOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-3 px-3 py-2 rounded text-sm transition-colors ${
                      isActive
                        ? 'bg-white/15 text-white font-medium'
                        : 'text-white/75 hover:bg-white/10 hover:text-white'
                    }`
                  }
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  <span className="truncate">{item.label}</span>
                </NavLink>
              );
            })}
          </nav>

          <div className="p-3 border-t border-white/10">
            <button
              type="button"
              onClick={() => void handleLogout()}
              className="w-full flex items-center gap-3 px-3 py-2 rounded text-sm text-white/80 hover:bg-white/10 hover:text-white transition-colors"
            >
              <LogOut className="w-4 h-4 shrink-0" />
              <span>Sign out</span>
            </button>
          </div>
        </aside>

        <div className="flex-1 min-w-0 flex flex-col">
          <header className="sticky top-0 z-10 h-16 bg-white border-b border-[#DDD9CC] px-4 sm:px-6 flex items-center justify-between gap-4">
            <div className="flex items-center gap-3 min-w-0">
              <button
                type="button"
                onClick={() => setSidebarOpen(true)}
                className="lg:hidden p-2 rounded hover:bg-[#EFECE3]"
                aria-label="Open navigation menu"
              >
                <Menu className="w-5 h-5" />
              </button>
              <span className="text-sm text-[#4E5A52] truncate">
                {user.villageName ? `${user.villageName}, ${user.districtName}` : roleLabel(user.role)}
              </span>
            </div>

            <div className="flex items-center gap-3 shrink-0">
              <Link
                to="/notifications"
                className="p-2 rounded text-[#4E5A52] hover:bg-[#EFECE3] hover:text-[#143D2B]"
                aria-label="Notifications"
              >
                <Bell className="w-4 h-4" />
              </Link>
              <Link
                to="/profile"
                className="text-xs font-medium text-[#1A211D] hover:text-[#143D2B] whitespace-nowrap shrink-0"
              >
                {user.email}
              </Link>
            </div>
          </header>

          <main className="flex-1 p-4 sm:p-6 lg:p-8 max-w-7xl w-full mx-auto">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  );
}
