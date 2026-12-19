export type RoleName = 'FARMER' | 'MACHINERY_OWNER' | 'VEHICLE_OWNER' | 'ADMIN';
export type VerificationStatus = 'PENDING' | 'VERIFIED' | 'REJECTED' | 'SUSPENDED';
export type MachineryType = 'TRACTOR' | 'HARVESTER' | 'ROTAVATOR' | 'SEED_DRILL' | 'SPRAYER' | 'THRESHER';
export type PricingUnit = 'PER_ACRE' | 'PER_HOUR';
export type VehicleType = 'MINI_TRUCK' | 'PICKUP_VAN' | 'LIGHT_TRUCK' | 'MEDIUM_TRUCK' | 'HEAVY_LORRY' | 'TRACTOR_TROLLEY';
export type RoadAccessibility = 'PAVED_ALL_WEATHER' | 'PAVED_SINGLE_LANE' | 'GRAVEL_SEASONAL' | 'UNPAVED_DRY_ONLY';
export type BookingStatus = 'PROPOSED' | 'CONFIRMED' | 'IN_PROGRESS' | 'COMPLETED' | 'REJECTED' | 'CANCELLED' | 'EXPIRED';
export type ApprovalStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
export type RequestStatus = 'OPEN' | 'MATCHED' | 'BOOKED' | 'CANCELLED' | 'EXPIRED';
export type ProposalType = 'MACHINERY' | 'TRANSPORT';
export type ComplaintStatus = 'OPEN' | 'IN_REVIEW' | 'RESOLVED' | 'DISMISSED';
export type ComplaintPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export interface ApiEnvelope<T> {
  success: boolean;
  message: string;
  data: T;
  fieldErrors?: Record<string, string>;
  timestamp: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface UserProfile {
  id: number;
  email: string;
  role: RoleName;
  active: boolean;
  suspended: boolean;
  fullName: string;
  phone: string;
  villageId?: number;
  villageName?: string;
  districtName?: string;
  stateName?: string;
  addressLine?: string;
  organizationName?: string;
  preferredLanguage: string;
  lastLoginAt?: string;
  createdAt?: string;
}

export interface AuthResponse {
  token: string;
  expiresInMs: number;
  user: UserProfile;
}

export interface StateItem { id: number; name: string; code: string; }
export interface DistrictItem { id: number; stateId: number; name: string; }
export interface MandalItem { id: number; districtId: number; name: string; }
export interface VillageItem {
  id: number;
  mandalId: number;
  mandalName: string;
  districtId: number;
  districtName: string;
  stateId: number;
  stateName: string;
  name: string;
  latitude: number;
  longitude: number;
  roadAccessibility: RoadAccessibility;
  pincode?: string;
}

export interface ConnectivityItem {
  id: number;
  fromVillageId: number;
  fromVillageName: string;
  toVillageId: number;
  toVillageName: string;
  connected: boolean;
  roadType: string;
  heavyMachineryAccessible: boolean;
  maxVehicleWeightKg?: number;
  notes?: string;
}

export interface MarketItem {
  id: number;
  name: string;
  villageId: number;
  villageName: string;
  districtName: string;
  marketType: string;
  address: string;
  latitude: number;
  longitude: number;
  operatingHours?: string;
  active: boolean;
}

export interface FarmItem {
  id: number;
  farmerId: number;
  farmerName: string;
  farmName: string;
  cropType: string;
  acreage: number;
  villageId: number;
  villageName: string;
  mandalName: string;
  districtName: string;
  roadAccessibility: RoadAccessibility;
  surveyNumber?: string;
  soilType?: string;
  irrigationSource?: string;
  sharingAllowed: boolean;
  notes?: string;
  createdAt: string;
}

export interface NearbyFarmItem {
  farmId: number;
  farmerId: number;
  farmerName: string;
  farmName: string;
  cropType: string;
  acreage: number;
  villageName: string;
  roadDistanceKm: number;
  durationMinutes: number;
  roadAccessibility: RoadAccessibility;
}

export interface AvailabilityWindow {
  id: number;
  availableFrom: string;
  availableTo: string;
  booked: boolean;
  notes?: string;
}

export interface MachineryItem {
  id: number;
  ownerId: number;
  ownerName: string;
  name: string;
  machineryType: MachineryType;
  brandModel?: string;
  registrationNumber?: string;
  workingCapacityAcresPerHour: number;
  pricePerUnit: number;
  pricingUnit: PricingUnit;
  mobilizationCharge: number;
  villageId: number;
  villageName: string;
  districtName: string;
  compatibleCrops: string[];
  description?: string;
  verificationStatus: VerificationStatus;
  verificationNotes?: string;
  active: boolean;
  createdAt: string;
}

export interface VehicleItem {
  id: number;
  ownerId: number;
  ownerName: string;
  registrationNumber: string;
  vehicleType: VehicleType;
  brandModel?: string;
  payloadCapacityKg: number;
  perTripCharge: number;
  baseVillageId: number;
  baseVillageName: string;
  districtName: string;
  verificationStatus: VerificationStatus;
  verificationNotes?: string;
  active: boolean;
  createdAt: string;
}

export interface MachineryRequestItem {
  id: number;
  farmerId: number;
  farmerName: string;
  farmId: number;
  farmName: string;
  villageName: string;
  machineryType: MachineryType;
  cropType: string;
  acreage: number;
  preferredStartDate: string;
  preferredEndDate: string;
  deadlineDate: string;
  sharingAllowed: boolean;
  status: RequestStatus;
  notes?: string;
  createdAt: string;
}

export interface TransportRequestItem {
  id: number;
  farmerId: number;
  farmerName: string;
  farmId: number;
  farmName: string;
  villageName: string;
  marketId: number;
  marketName: string;
  produceType: string;
  weightKg: number;
  pickupDate: string;
  deliveryDeadline: string;
  sharingAllowed: boolean;
  status: RequestStatus;
  notes?: string;
  createdAt: string;
}

export interface CooperativeParticipantItem {
  id: number;
  farmerId: number;
  farmerName: string;
  farmId: number;
  farmName: string;
  villageName: string;
  sequenceOrder: number;
  acreageShare?: number;
  weightShareKg?: number;
  scheduledHours?: number;
  scheduledStartAt?: string;
  scheduledEndAt?: string;
  allocatedCost: number;
  soloEstimatedCost: number;
  estimatedSavings: number;
  distanceKm?: number;
}

export interface CooperativeProposalItem {
  id: number;
  proposalCode: string;
  proposalType: ProposalType;
  machineryId?: number;
  machineryName?: string;
  vehicleId?: number;
  vehicleRegistration?: string;
  marketId?: number;
  marketName?: string;
  scheduledStartDate: string;
  scheduledEndDate: string;
  totalAcreage?: number;
  totalWorkingHours?: number;
  totalCargoWeightKg?: number;
  vehicleCapacityKg?: number;
  remainingCapacityKg?: number;
  utilizationPercent?: number;
  rentalCost: number;
  mobilizationCost: number;
  transportCost: number;
  totalCost: number;
  soloBaselineCost: number;
  estimatedSavings: number;
  status: BookingStatus;
  expiresAt?: string;
  participants: CooperativeParticipantItem[];
  createdAt: string;
}

export interface TransportTripPlanItem {
  vehicleId: number;
  vehicleRegistration: string;
  vehicleType: string;
  marketId: number;
  marketName: string;
  vehicleCapacityKg: number;
  totalCargoWeightKg: number;
  remainingCapacityKg: number;
  utilizationPercent: number;
  vehicleTripCost: number;
  soloBaselineCost: number;
  totalSavings: number;
  pickups: {
    requestId: number;
    farmerId: number;
    farmerName: string;
    farmId: number;
    farmName: string;
    villageName: string;
    produceType: string;
    weightKg: number;
    pickupSequence: number;
    costShare: number;
    soloEstimatedCost: number;
    estimatedSavings: number;
  }[];
}

export interface BookingItem {
  id: number;
  bookingCode: string;
  bookingType: ProposalType;
  proposalId?: number;
  machineryId?: number;
  machineryName?: string;
  vehicleId?: number;
  vehicleRegistration?: string;
  resourceOwnerId: number;
  resourceOwnerName: string;
  startDate: string;
  endDate: string;
  status: BookingStatus;
  totalCost: number;
  estimatedSavings: number;
  notes?: string;
  expiresAt: string;
  approvals: {
    id: number;
    userId: number;
    userName: string;
    approverRole: string;
    status: ApprovalStatus;
    remarks?: string;
    respondedAt?: string;
  }[];
  costBreakdowns: {
    id: number;
    farmerId: number;
    farmerName: string;
    farmId: number;
    farmName: string;
    lineItemType: string;
    description: string;
    quantity: number;
    unitRate: number;
    amount: number;
  }[];
  statusHistory: {
    id: number;
    fromStatus?: BookingStatus;
    toStatus: BookingStatus;
    changedByName: string;
    reason?: string;
    createdAt: string;
  }[];
  createdAt: string;
}

export interface NotificationItem {
  id: number;
  title: string;
  message: string;
  notificationType: string;
  referenceType?: string;
  referenceId?: number;
  read: boolean;
  readAt?: string;
  createdAt: string;
}

export interface ReviewItem {
  id: number;
  bookingId: number;
  bookingCode: string;
  reviewerId: number;
  reviewerName: string;
  revieweeId: number;
  machineryId?: number;
  vehicleId?: number;
  rating: number;
  comment?: string;
  createdAt: string;
}

export interface ComplaintItem {
  id: number;
  raisedByUserId: number;
  raisedByName: string;
  againstUserId?: number;
  againstUserName?: string;
  bookingId?: number;
  bookingCode?: string;
  subject: string;
  description: string;
  priority: ComplaintPriority;
  status: ComplaintStatus;
  adminResolutionNotes?: string;
  resolvedByName?: string;
  resolvedAt?: string;
  createdAt: string;
}

export interface FarmerDashboardStats {
  totalFarms: number;
  openMachineryRequests: number;
  openTransportRequests: number;
  pendingApprovals: number;
  totalConfirmedSpend: number;
  totalConfirmedSavings: number;
  unreadNotifications: number;
}

export interface OwnerDashboardStats {
  totalResources: number;
  verifiedResources: number;
  pendingVerificationResources: number;
  pendingBookingRequests: number;
  completedBookings: number;
  totalEarnings: number;
  averageRating: number;
  unreadNotifications: number;
}

export interface AdminDashboardStats {
  totalUsers: number;
  totalFarmers: number;
  totalMachineryOwners: number;
  totalVehicleOwners: number;
  pendingMachineryVerifications: number;
  pendingVehicleVerifications: number;
  activeBookings: number;
  completedBookings: number;
  openComplaints: number;
  totalPlatformSavings: number;
}
