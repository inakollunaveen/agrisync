-- AgriSync Initial Schema (MySQL 8.0)
-- All 27 domain tables with BIGINT primary keys, strict foreign keys,
-- unique constraints, targeted indexes, DECIMAL monetary fields, and UTC timestamps.

CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(40) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_roles_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    suspended BOOLEAN NOT NULL DEFAULT FALSE,
    token_version INT NOT NULL DEFAULT 0,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id),
    INDEX idx_users_role_active (role_id, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE states (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_states_name UNIQUE (name),
    CONSTRAINT uk_states_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE districts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    state_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_districts_state FOREIGN KEY (state_id) REFERENCES states (id),
    CONSTRAINT uk_districts_state_name UNIQUE (state_id, name),
    INDEX idx_districts_state (state_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE mandals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    district_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_mandals_district FOREIGN KEY (district_id) REFERENCES districts (id),
    CONSTRAINT uk_mandals_district_name UNIQUE (district_id, name),
    INDEX idx_mandals_district (district_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE villages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    mandal_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    road_accessibility VARCHAR(30) NOT NULL DEFAULT 'PAVED_ALL_WEATHER',
    pincode VARCHAR(10) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_villages_mandal FOREIGN KEY (mandal_id) REFERENCES mandals (id),
    CONSTRAINT uk_villages_mandal_name UNIQUE (mandal_id, name),
    INDEX idx_villages_mandal (mandal_id),
    INDEX idx_villages_coords (latitude, longitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE village_road_connectivity (
    id BIGINT NOT NULL AUTO_INCREMENT,
    from_village_id BIGINT NOT NULL,
    to_village_id BIGINT NOT NULL,
    is_connected BOOLEAN NOT NULL DEFAULT TRUE,
    road_type VARCHAR(40) NOT NULL DEFAULT 'PAVED_SINGLE_LANE',
    heavy_machinery_accessible BOOLEAN NOT NULL DEFAULT TRUE,
    max_vehicle_weight_kg DECIMAL(10, 2) NULL,
    notes VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_vrc_from FOREIGN KEY (from_village_id) REFERENCES villages (id),
    CONSTRAINT fk_vrc_to FOREIGN KEY (to_village_id) REFERENCES villages (id),
    CONSTRAINT uk_vrc_pair UNIQUE (from_village_id, to_village_id),
    CONSTRAINT chk_vrc_distinct CHECK (from_village_id <> to_village_id),
    INDEX idx_vrc_from_connected (from_village_id, is_connected),
    INDEX idx_vrc_to_connected (to_village_id, is_connected)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    village_id BIGINT NULL,
    address_line VARCHAR(255) NULL,
    organization_name VARCHAR(140) NULL,
    preferred_language VARCHAR(20) NOT NULL DEFAULT 'en',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_profiles_user UNIQUE (user_id),
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_profiles_village FOREIGN KEY (village_id) REFERENCES villages (id),
    INDEX idx_user_profiles_village (village_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE agricultural_markets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(140) NOT NULL,
    village_id BIGINT NOT NULL,
    market_type VARCHAR(50) NOT NULL DEFAULT 'REGULATED_MANDI',
    address VARCHAR(255) NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    operating_hours VARCHAR(100) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_markets_village FOREIGN KEY (village_id) REFERENCES villages (id),
    CONSTRAINT uk_markets_name_village UNIQUE (name, village_id),
    INDEX idx_markets_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE farms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    farmer_id BIGINT NOT NULL,
    farm_name VARCHAR(120) NOT NULL,
    crop_type VARCHAR(80) NOT NULL,
    acreage DECIMAL(10, 2) NOT NULL,
    village_id BIGINT NOT NULL,
    road_accessibility VARCHAR(30) NOT NULL DEFAULT 'PAVED_ALL_WEATHER',
    survey_number VARCHAR(60) NULL,
    soil_type VARCHAR(60) NULL,
    irrigation_source VARCHAR(60) NULL,
    sharing_allowed BOOLEAN NOT NULL DEFAULT TRUE,
    notes VARCHAR(500) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_farms_farmer FOREIGN KEY (farmer_id) REFERENCES users (id),
    CONSTRAINT fk_farms_village FOREIGN KEY (village_id) REFERENCES villages (id),
    INDEX idx_farms_farmer (farmer_id),
    INDEX idx_farms_village_crop (village_id, crop_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE machinery (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    name VARCHAR(140) NOT NULL,
    machinery_type VARCHAR(40) NOT NULL,
    brand_model VARCHAR(120) NULL,
    registration_number VARCHAR(60) NULL,
    working_capacity_acres_per_hour DECIMAL(8, 2) NOT NULL,
    price_per_unit DECIMAL(12, 2) NOT NULL,
    pricing_unit VARCHAR(20) NOT NULL,
    mobilization_charge DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    village_id BIGINT NOT NULL,
    description VARCHAR(500) NULL,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    verification_notes VARCHAR(500) NULL,
    verified_by_user_id BIGINT NULL,
    verified_at TIMESTAMP NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_machinery_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT fk_machinery_village FOREIGN KEY (village_id) REFERENCES villages (id),
    CONSTRAINT fk_machinery_verified_by FOREIGN KEY (verified_by_user_id) REFERENCES users (id),
    CONSTRAINT uk_machinery_reg UNIQUE (registration_number),
    INDEX idx_machinery_search (machinery_type, verification_status, active, village_id),
    INDEX idx_machinery_owner (owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE machinery_crop_compatibility (
    id BIGINT NOT NULL AUTO_INCREMENT,
    machinery_id BIGINT NOT NULL,
    crop_type VARCHAR(80) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_mcc_machinery FOREIGN KEY (machinery_id) REFERENCES machinery (id) ON DELETE CASCADE,
    CONSTRAINT uk_mcc_machinery_crop UNIQUE (machinery_id, crop_type),
    INDEX idx_mcc_crop (crop_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE machinery_availability (
    id BIGINT NOT NULL AUTO_INCREMENT,
    machinery_id BIGINT NOT NULL,
    available_from DATE NOT NULL,
    available_to DATE NOT NULL,
    is_booked BOOLEAN NOT NULL DEFAULT FALSE,
    notes VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ma_machinery FOREIGN KEY (machinery_id) REFERENCES machinery (id) ON DELETE CASCADE,
    CONSTRAINT chk_ma_dates CHECK (available_to >= available_from),
    INDEX idx_ma_machinery_dates (machinery_id, available_from, available_to, is_booked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE vehicles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    registration_number VARCHAR(50) NOT NULL,
    vehicle_type VARCHAR(40) NOT NULL,
    brand_model VARCHAR(120) NULL,
    payload_capacity_kg DECIMAL(10, 2) NOT NULL,
    per_trip_charge DECIMAL(12, 2) NOT NULL,
    base_village_id BIGINT NOT NULL,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    verification_notes VARCHAR(500) NULL,
    verified_by_user_id BIGINT NULL,
    verified_at TIMESTAMP NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_vehicles_reg UNIQUE (registration_number),
    CONSTRAINT fk_vehicles_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT fk_vehicles_village FOREIGN KEY (base_village_id) REFERENCES villages (id),
    CONSTRAINT fk_vehicles_verified_by FOREIGN KEY (verified_by_user_id) REFERENCES users (id),
    INDEX idx_vehicles_search (verification_status, active, payload_capacity_kg, base_village_id),
    INDEX idx_vehicles_owner (owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE vehicle_availability (
    id BIGINT NOT NULL AUTO_INCREMENT,
    vehicle_id BIGINT NOT NULL,
    available_from DATE NOT NULL,
    available_to DATE NOT NULL,
    is_booked BOOLEAN NOT NULL DEFAULT FALSE,
    notes VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_va_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id) ON DELETE CASCADE,
    CONSTRAINT chk_va_dates CHECK (available_to >= available_from),
    INDEX idx_va_vehicle_dates (vehicle_id, available_from, available_to, is_booked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE machinery_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    farmer_id BIGINT NOT NULL,
    farm_id BIGINT NOT NULL,
    machinery_type VARCHAR(40) NOT NULL,
    crop_type VARCHAR(80) NOT NULL,
    acreage DECIMAL(10, 2) NOT NULL,
    preferred_start_date DATE NOT NULL,
    preferred_end_date DATE NOT NULL,
    deadline_date DATE NOT NULL,
    sharing_allowed BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    notes VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_mr_farmer FOREIGN KEY (farmer_id) REFERENCES users (id),
    CONSTRAINT fk_mr_farm FOREIGN KEY (farm_id) REFERENCES farms (id),
    CONSTRAINT chk_mr_dates CHECK (preferred_end_date >= preferred_start_date),
    INDEX idx_mr_status_dates (status, machinery_type, preferred_start_date, deadline_date),
    INDEX idx_mr_farmer (farmer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE transportation_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    farmer_id BIGINT NOT NULL,
    farm_id BIGINT NOT NULL,
    market_id BIGINT NOT NULL,
    produce_type VARCHAR(80) NOT NULL,
    weight_kg DECIMAL(10, 2) NOT NULL,
    pickup_date DATE NOT NULL,
    delivery_deadline DATE NOT NULL,
    sharing_allowed BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    notes VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_tr_farmer FOREIGN KEY (farmer_id) REFERENCES users (id),
    CONSTRAINT fk_tr_farm FOREIGN KEY (farm_id) REFERENCES farms (id),
    CONSTRAINT fk_tr_market FOREIGN KEY (market_id) REFERENCES agricultural_markets (id),
    CONSTRAINT chk_tr_dates CHECK (delivery_deadline >= pickup_date),
    INDEX idx_tr_status_market (status, market_id, pickup_date),
    INDEX idx_tr_farmer (farmer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cooperative_proposals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    proposal_code VARCHAR(40) NOT NULL,
    proposal_type VARCHAR(30) NOT NULL,
    machinery_id BIGINT NULL,
    vehicle_id BIGINT NULL,
    market_id BIGINT NULL,
    created_by_user_id BIGINT NOT NULL,
    scheduled_start_date DATE NOT NULL,
    scheduled_end_date DATE NOT NULL,
    total_acreage DECIMAL(10, 2) NULL,
    total_working_hours DECIMAL(10, 2) NULL,
    total_cargo_weight_kg DECIMAL(10, 2) NULL,
    vehicle_capacity_kg DECIMAL(10, 2) NULL,
    remaining_capacity_kg DECIMAL(10, 2) NULL,
    utilization_percent DECIMAL(5, 2) NULL,
    rental_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    mobilization_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    transport_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    solo_baseline_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    estimated_savings DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL DEFAULT 'PROPOSED',
    expires_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_cp_code UNIQUE (proposal_code),
    CONSTRAINT fk_cp_machinery FOREIGN KEY (machinery_id) REFERENCES machinery (id),
    CONSTRAINT fk_cp_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id),
    CONSTRAINT fk_cp_market FOREIGN KEY (market_id) REFERENCES agricultural_markets (id),
    CONSTRAINT fk_cp_created_by FOREIGN KEY (created_by_user_id) REFERENCES users (id),
    INDEX idx_cp_status_type (status, proposal_type),
    INDEX idx_cp_dates (scheduled_start_date, scheduled_end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cooperative_participants (
    id BIGINT NOT NULL AUTO_INCREMENT,
    proposal_id BIGINT NOT NULL,
    farmer_id BIGINT NOT NULL,
    farm_id BIGINT NOT NULL,
    machinery_request_id BIGINT NULL,
    transportation_request_id BIGINT NULL,
    sequence_order INT NOT NULL,
    acreage_share DECIMAL(10, 2) NULL,
    weight_share_kg DECIMAL(10, 2) NULL,
    scheduled_hours DECIMAL(10, 2) NULL,
    scheduled_start_at TIMESTAMP NULL,
    scheduled_end_at TIMESTAMP NULL,
    allocated_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    solo_estimated_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    estimated_savings DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    distance_km DECIMAL(10, 2) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_cpart_proposal FOREIGN KEY (proposal_id) REFERENCES cooperative_proposals (id) ON DELETE CASCADE,
    CONSTRAINT fk_cpart_farmer FOREIGN KEY (farmer_id) REFERENCES users (id),
    CONSTRAINT fk_cpart_farm FOREIGN KEY (farm_id) REFERENCES farms (id),
    CONSTRAINT fk_cpart_mr FOREIGN KEY (machinery_request_id) REFERENCES machinery_requests (id),
    CONSTRAINT fk_cpart_tr FOREIGN KEY (transportation_request_id) REFERENCES transportation_requests (id),
    CONSTRAINT uk_cpart_proposal_farm UNIQUE (proposal_id, farm_id),
    INDEX idx_cpart_farmer (farmer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE bookings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_code VARCHAR(40) NOT NULL,
    booking_type VARCHAR(30) NOT NULL,
    proposal_id BIGINT NULL,
    machinery_id BIGINT NULL,
    vehicle_id BIGINT NULL,
    resource_owner_id BIGINT NOT NULL,
    created_by_user_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PROPOSED',
    total_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    estimated_savings DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    notes VARCHAR(500) NULL,
    expires_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_bookings_code UNIQUE (booking_code),
    CONSTRAINT fk_bookings_proposal FOREIGN KEY (proposal_id) REFERENCES cooperative_proposals (id),
    CONSTRAINT fk_bookings_machinery FOREIGN KEY (machinery_id) REFERENCES machinery (id),
    CONSTRAINT fk_bookings_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id),
    CONSTRAINT fk_bookings_owner FOREIGN KEY (resource_owner_id) REFERENCES users (id),
    CONSTRAINT fk_bookings_created_by FOREIGN KEY (created_by_user_id) REFERENCES users (id),
    INDEX idx_bookings_status_dates (status, start_date, end_date),
    INDEX idx_bookings_machinery_dates (machinery_id, status, start_date, end_date),
    INDEX idx_bookings_vehicle_dates (vehicle_id, status, start_date, end_date),
    INDEX idx_bookings_owner (resource_owner_id),
    INDEX idx_bookings_expiry (status, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking_approvals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    approver_role VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    remarks VARCHAR(500) NULL,
    responded_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ba_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_ba_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uk_ba_booking_user UNIQUE (booking_id, user_id),
    INDEX idx_ba_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking_cost_breakdowns (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    farmer_id BIGINT NOT NULL,
    farm_id BIGINT NOT NULL,
    line_item_type VARCHAR(40) NOT NULL,
    description VARCHAR(255) NOT NULL,
    quantity DECIMAL(10, 2) NOT NULL DEFAULT 1.00,
    unit_rate DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_bcb_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_bcb_farmer FOREIGN KEY (farmer_id) REFERENCES users (id),
    CONSTRAINT fk_bcb_farm FOREIGN KEY (farm_id) REFERENCES farms (id),
    INDEX idx_bcb_booking (booking_id),
    INDEX idx_bcb_farmer (farmer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    from_status VARCHAR(30) NULL,
    to_status VARCHAR(30) NOT NULL,
    changed_by_user_id BIGINT NULL,
    reason VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_bsh_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_bsh_user FOREIGN KEY (changed_by_user_id) REFERENCES users (id),
    INDEX idx_bsh_booking (booking_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(800) NOT NULL,
    notification_type VARCHAR(40) NOT NULL,
    reference_type VARCHAR(40) NULL,
    reference_id BIGINT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    reviewer_id BIGINT NOT NULL,
    reviewee_id BIGINT NOT NULL,
    machinery_id BIGINT NULL,
    vehicle_id BIGINT NULL,
    rating INT NOT NULL,
    comment VARCHAR(1000) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_reviews_reviewer FOREIGN KEY (reviewer_id) REFERENCES users (id),
    CONSTRAINT fk_reviews_reviewee FOREIGN KEY (reviewee_id) REFERENCES users (id),
    CONSTRAINT fk_reviews_machinery FOREIGN KEY (machinery_id) REFERENCES machinery (id),
    CONSTRAINT fk_reviews_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id),
    CONSTRAINT uk_reviews_booking_reviewer UNIQUE (booking_id, reviewer_id),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    INDEX idx_reviews_reviewee (reviewee_id),
    INDEX idx_reviews_machinery (machinery_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE complaints (
    id BIGINT NOT NULL AUTO_INCREMENT,
    raised_by_user_id BIGINT NOT NULL,
    against_user_id BIGINT NULL,
    booking_id BIGINT NULL,
    subject VARCHAR(160) NOT NULL,
    description VARCHAR(1500) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    admin_resolution_notes VARCHAR(1000) NULL,
    resolved_by_user_id BIGINT NULL,
    resolved_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_complaints_raised_by FOREIGN KEY (raised_by_user_id) REFERENCES users (id),
    CONSTRAINT fk_complaints_against FOREIGN KEY (against_user_id) REFERENCES users (id),
    CONSTRAINT fk_complaints_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_complaints_resolved_by FOREIGN KEY (resolved_by_user_id) REFERENCES users (id),
    INDEX idx_complaints_status (status, priority),
    INDEX idx_complaints_raised_by (raised_by_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE routing_cache (
    id BIGINT NOT NULL AUTO_INCREMENT,
    origin_lat DECIMAL(10, 7) NOT NULL,
    origin_lng DECIMAL(10, 7) NOT NULL,
    dest_lat DECIMAL(10, 7) NOT NULL,
    dest_lng DECIMAL(10, 7) NOT NULL,
    profile VARCHAR(40) NOT NULL DEFAULT 'driving-car',
    distance_km DECIMAL(10, 3) NOT NULL,
    duration_minutes DECIMAL(10, 2) NOT NULL,
    provider VARCHAR(40) NOT NULL DEFAULT 'OPENROUTESERVICE',
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_routing_cache_coords UNIQUE (origin_lat, origin_lng, dest_lat, dest_lng, profile),
    INDEX idx_routing_cache_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
