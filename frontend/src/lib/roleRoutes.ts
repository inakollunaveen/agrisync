import type { RoleName } from '../types/api';

export function homeRouteForRole(role: RoleName): string {
  switch (role) {
    case 'FARMER':
      return '/farmer/dashboard';
    case 'MACHINERY_OWNER':
      return '/machinery-owner/dashboard';
    case 'VEHICLE_OWNER':
      return '/vehicle-owner/dashboard';
    case 'ADMIN':
      return '/admin/dashboard';
  }
}

export function roleLabel(role: RoleName): string {
  switch (role) {
    case 'FARMER':
      return 'Farmer';
    case 'MACHINERY_OWNER':
      return 'Machinery Owner';
    case 'VEHICLE_OWNER':
      return 'Vehicle Owner';
    case 'ADMIN':
      return 'Administrator';
  }
}
