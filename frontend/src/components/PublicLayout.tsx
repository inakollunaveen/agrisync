import { Link, Outlet } from 'react-router-dom';
import { BackendBanner } from './BackendBanner';
import { useAuth } from '../context/AuthContext';
import { homeRouteForRole } from '../lib/roleRoutes';

export function PublicLayout() {
  const { user, isAuthenticated } = useAuth();

  return (
    <div className="min-h-screen flex flex-col bg-[#F7F6F1] text-[#1A211D]">
      <BackendBanner />
      <header className="sticky top-0 z-30 bg-[#F7F6F1]/95 backdrop-blur-sm border-b border-[#DDD9CC]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-8">
          <Link
            to="/"
            className="font-display text-xl font-semibold tracking-tight text-[#143D2B] whitespace-nowrap shrink-0"
          >
            AgriSync
          </Link>

          <nav className="hidden md:flex items-center gap-7 text-sm font-medium text-[#4E5A52]">
            <Link to="/about" className="hover:text-[#143D2B] transition-colors whitespace-nowrap shrink-0">About</Link>
            <Link to="/#machinery" className="hover:text-[#143D2B] transition-colors whitespace-nowrap shrink-0">Machinery</Link>
            <Link to="/#transport" className="hover:text-[#143D2B] transition-colors whitespace-nowrap shrink-0">Transport</Link>
            <Link to="/contact" className="hover:text-[#143D2B] transition-colors whitespace-nowrap shrink-0">Contact</Link>
            <Link to="/system-status" className="hover:text-[#143D2B] transition-colors whitespace-nowrap shrink-0">System Status</Link>
            {!isAuthenticated && (
              <Link to="/login" className="hover:text-[#143D2B] transition-colors whitespace-nowrap shrink-0">Sign in</Link>
            )}
          </nav>

          <div className="flex items-center gap-3 shrink-0">
            {isAuthenticated && user ? (
              <Link
                to={homeRouteForRole(user.role)}
                className="px-4 py-2 text-xs font-medium text-white bg-[#143D2B] rounded hover:bg-[#1D533B] transition-colors whitespace-nowrap shrink-0"
              >
                Open Workspace
              </Link>
            ) : (
              <Link
                to="/register"
                className="px-4 py-2 text-xs font-medium text-white bg-[#143D2B] rounded hover:bg-[#1D533B] transition-colors whitespace-nowrap shrink-0"
              >
                Get Started
              </Link>
            )}
          </div>
        </div>
      </header>

      <main className="flex-1">
        <Outlet />
      </main>

      <footer className="border-t border-[#DDD9CC] bg-[#EFECE3] mt-16">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 py-10 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-6">
          <div>
            <p className="font-display text-lg font-semibold text-[#143D2B]">AgriSync</p>
            <p className="text-xs text-[#4E5A52] mt-1">
              Cooperative agricultural machinery scheduling and shared market transport.
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-6 text-xs text-[#4E5A52]">
            <Link to="/about" className="hover:text-[#143D2B]">About</Link>
            <Link to="/contact" className="hover:text-[#143D2B]">Contact</Link>
            <Link to="/system-status" className="hover:text-[#143D2B]">System Status</Link>
            <Link to="/login" className="hover:text-[#143D2B]">Sign in</Link>
            <Link to="/register" className="hover:text-[#143D2B]">Register</Link>
          </div>
        </div>
      </footer>
    </div>
  );
}
