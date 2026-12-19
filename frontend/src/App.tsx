import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import { PublicLayout } from './components/PublicLayout';
import { WorkspaceLayout } from './components/WorkspaceLayout';
import { ProtectedRoute } from './components/ProtectedRoute';

import { LandingPage } from './pages/public/LandingPage';
import { AboutPage } from './pages/public/AboutPage';
import { LoginPage } from './pages/public/LoginPage';
import { RegisterPage } from './pages/public/RegisterPage';
import { ContactPage } from './pages/public/ContactPage';
import { SystemStatusPage } from './pages/public/SystemStatusPage';

import { NotificationsPage } from './pages/shared/NotificationsPage';
import { ProfilePage } from './pages/shared/ProfilePage';
import { BookingsManagerPage } from './pages/shared/BookingsManagerPage';

import { FarmerDashboardPage } from './pages/farmer/FarmerDashboardPage';
import { MyFarmsPage } from './pages/farmer/MyFarmsPage';
import { FindMachineryPage } from './pages/farmer/FindMachineryPage';
import { NearbyFarmersPage } from './pages/farmer/NearbyFarmersPage';
import { MachineryRequestsPage } from './pages/farmer/MachineryRequestsPage';
import { TransportRequestsPage } from './pages/farmer/TransportRequestsPage';
import { CooperativeProposalsPage } from './pages/farmer/CooperativeProposalsPage';
import { SavingsPage } from './pages/farmer/SavingsPage';

import { OwnerDashboardPage } from './pages/owner/OwnerDashboardPage';
import { MyMachineryPage } from './pages/owner/MyMachineryPage';
import { AddMachineryPage } from './pages/owner/AddMachineryPage';
import { ResourceAvailabilityPage } from './pages/owner/ResourceAvailabilityPage';
import { MyVehiclesPage } from './pages/owner/MyVehiclesPage';
import { AddVehiclePage } from './pages/owner/AddVehiclePage';
import { OpenTransportRequestsPage, OwnerReviewsPage } from './pages/owner/OwnerReviewsPage';

import { AdminDashboardPage } from './pages/admin/AdminDashboardPage';
import { AdminUsersPage } from './pages/admin/AdminUsersPage';
import { AdminVerificationPage } from './pages/admin/AdminVerificationPage';
import { AdminConnectivityPage, AdminLocationsPage, AdminMarketsPage } from './pages/admin/AdminGeographyPages';
import { AdminComplaintsPage } from './pages/admin/AdminComplaintsPage';

export default function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <BrowserRouter>
          <Routes>
            {/* Public Routes */}
            <Route element={<PublicLayout />}>
              <Route path="/" element={<LandingPage />} />
              <Route path="/about" element={<AboutPage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
              <Route path="/contact" element={<ContactPage />} />
              <Route path="/system-status" element={<SystemStatusPage />} />
            </Route>

            {/* Shared Authenticated Routes */}
            <Route element={<ProtectedRoute />}>
              <Route element={<WorkspaceLayout />}>
                <Route path="/notifications" element={<NotificationsPage />} />
                <Route path="/profile" element={<ProfilePage />} />
              </Route>
            </Route>

            {/* Farmer Workspace */}
            <Route element={<ProtectedRoute allowedRoles={['FARMER', 'ADMIN']} />}>
              <Route element={<WorkspaceLayout />}>
                <Route path="/farmer/dashboard" element={<FarmerDashboardPage />} />
                <Route path="/farmer/farms" element={<MyFarmsPage />} />
                <Route path="/farmer/find-machinery" element={<FindMachineryPage />} />
                <Route path="/farmer/nearby-farmers" element={<NearbyFarmersPage />} />
                <Route path="/farmer/machinery-requests" element={<MachineryRequestsPage />} />
                <Route path="/farmer/transport-requests" element={<TransportRequestsPage />} />
                <Route path="/farmer/proposals" element={<CooperativeProposalsPage />} />
                <Route
                  path="/farmer/bookings"
                  element={<BookingsManagerPage title="My Bookings" description="Track approvals, schedules, cost breakdowns, and service history." />}
                />
                <Route path="/farmer/savings" element={<SavingsPage />} />
              </Route>
            </Route>

            {/* Machinery Owner Workspace */}
            <Route element={<ProtectedRoute allowedRoles={['MACHINERY_OWNER', 'ADMIN']} />}>
              <Route element={<WorkspaceLayout />}>
                <Route
                  path="/machinery-owner/dashboard"
                  element={
                    <OwnerDashboardPage
                      endpoint="/dashboard/machinery-owner"
                      title="Machinery Owner Dashboard"
                      description="Overview of verified machinery, booking requests, earnings, and farmer reviews."
                      addLink="/machinery-owner/add-machinery"
                      addLabel="Add Machinery"
                      resourceLabel="machines"
                    />
                  }
                />
                <Route path="/machinery-owner/machinery" element={<MyMachineryPage />} />
                <Route path="/machinery-owner/add-machinery" element={<AddMachineryPage />} />
                <Route path="/machinery-owner/availability" element={<ResourceAvailabilityPage kind="machinery" />} />
                <Route
                  path="/machinery-owner/bookings"
                  element={<BookingsManagerPage title="Booking Requests" description="Approve incoming proposals, start work, and mark jobs completed." />}
                />
                <Route
                  path="/machinery-owner/earnings"
                  element={
                    <OwnerDashboardPage
                      endpoint="/dashboard/machinery-owner"
                      title="Earnings Summary"
                      description="Totals calculated strictly from completed machinery bookings."
                      addLink="/machinery-owner/add-machinery"
                      addLabel="Add Machinery"
                      resourceLabel="machines"
                    />
                  }
                />
                <Route path="/machinery-owner/reviews" element={<OwnerReviewsPage />} />
              </Route>
            </Route>

            {/* Vehicle Owner Workspace */}
            <Route element={<ProtectedRoute allowedRoles={['VEHICLE_OWNER', 'ADMIN']} />}>
              <Route element={<WorkspaceLayout />}>
                <Route
                  path="/vehicle-owner/dashboard"
                  element={
                    <OwnerDashboardPage
                      endpoint="/dashboard/vehicle-owner"
                      title="Vehicle Owner Dashboard"
                      description="Overview of verified vehicles, trip requests, completed hauls, and earnings."
                      addLink="/vehicle-owner/add-vehicle"
                      addLabel="Add Vehicle"
                      resourceLabel="vehicles"
                    />
                  }
                />
                <Route path="/vehicle-owner/vehicles" element={<MyVehiclesPage />} />
                <Route path="/vehicle-owner/add-vehicle" element={<AddVehiclePage />} />
                <Route path="/vehicle-owner/availability" element={<ResourceAvailabilityPage kind="vehicles" />} />
                <Route path="/vehicle-owner/transport-requests" element={<OpenTransportRequestsPage />} />
                <Route
                  path="/vehicle-owner/trips"
                  element={<BookingsManagerPage title="Trip Management" description="Approve shared trips, dispatch pickups, and complete deliveries." />}
                />
                <Route
                  path="/vehicle-owner/earnings"
                  element={
                    <OwnerDashboardPage
                      endpoint="/dashboard/vehicle-owner"
                      title="Transport Earnings"
                      description="Totals calculated strictly from completed market trips."
                      addLink="/vehicle-owner/add-vehicle"
                      addLabel="Add Vehicle"
                      resourceLabel="vehicles"
                    />
                  }
                />
              </Route>
            </Route>

            {/* Admin Workspace */}
            <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
              <Route element={<WorkspaceLayout />}>
                <Route path="/admin/dashboard" element={<AdminDashboardPage />} />
                <Route path="/admin/users" element={<AdminUsersPage />} />
                <Route path="/admin/verification" element={<AdminVerificationPage />} />
                <Route path="/admin/locations" element={<AdminLocationsPage />} />
                <Route path="/admin/connectivity" element={<AdminConnectivityPage />} />
                <Route path="/admin/markets" element={<AdminMarketsPage />} />
                <Route
                  path="/admin/bookings"
                  element={<BookingsManagerPage title="Booking Monitoring" description="Search, inspect, and audit all cooperative and direct bookings across the platform." />}
                />
                <Route path="/admin/complaints" element={<AdminComplaintsPage />} />
                <Route path="/admin/analytics" element={<AdminDashboardPage title="Platform Analytics" />} />
              </Route>
            </Route>

            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </ToastProvider>
    </AuthProvider>
  );
}
