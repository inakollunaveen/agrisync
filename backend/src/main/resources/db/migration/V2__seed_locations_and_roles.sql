-- AgriSync Seed Reference Data
-- Seeds system roles and Andhra Pradesh geographic hierarchy:
-- Palnadu, Guntur, Kakinada, Konaseema, and East Godavari districts,
-- along with verified village road connectivity and regulated agricultural markets.
-- No demo users or passwords are seeded (Admin is provisioned via ADMIN_BOOTSTRAP_*).

INSERT INTO roles (name, description) VALUES
    ('FARMER', 'Registers farms, posts machinery and transport requests, participates in cooperative bookings'),
    ('MACHINERY_OWNER', 'Lists agricultural machinery, manages availability windows, approves rental bookings'),
    ('VEHICLE_OWNER', 'Lists transport vehicles, manages payload capacity and availability, executes market trips'),
    ('ADMIN', 'Verifies owners resources, manages locations, connectivity, markets, monitoring, and complaints');

INSERT INTO states (id, name, code) VALUES
    (1, 'Andhra Pradesh', 'AP');

INSERT INTO districts (id, state_id, name) VALUES
    (1, 1, 'Palnadu'),
    (2, 1, 'Guntur'),
    (3, 1, 'Kakinada'),
    (4, 1, 'Konaseema'),
    (5, 1, 'East Godavari');

-- Mandals across the 5 seeded districts
INSERT INTO mandals (id, district_id, name) VALUES
    -- Palnadu
    (1, 1, 'Narasaraopet'),
    (2, 1, 'Sattenapalle'),
    (3, 1, 'Piduguralla'),
    (4, 1, 'Gurazala'),
    -- Guntur
    (5, 2, 'Guntur East'),
    (6, 2, 'Tenali'),
    (7, 2, 'Mangalagiri'),
    (8, 2, 'Ponnur'),
    -- Kakinada
    (9, 3, 'Kakinada Rural'),
    (10, 3, 'Samalkota'),
    (11, 3, 'Peddapuram'),
    (12, 3, 'Pithapuram'),
    -- Konaseema
    (13, 4, 'Amalapuram'),
    (14, 4, 'Ravulapalem'),
    (15, 4, 'Razole'),
    (16, 4, 'Kothapeta'),
    -- East Godavari
    (17, 5, 'Rajahmundry Rural'),
    (18, 5, 'Kadiam'),
    (19, 5, 'Anaparthy'),
    (20, 5, 'Korukonda');

-- Villages with realistic WGS84 coordinates
INSERT INTO villages (id, mandal_id, name, latitude, longitude, road_accessibility, pincode) VALUES
    -- Palnadu
    (1, 1, 'Narasaraopet Rural', 16.2349000, 80.0491000, 'PAVED_ALL_WEATHER', '522601'),
    (2, 1, 'Jonnalagadda', 16.2692000, 80.0725000, 'PAVED_SINGLE_LANE', '522601'),
    (3, 2, 'Sattenapalle', 16.3959000, 80.1516000, 'PAVED_ALL_WEATHER', '522403'),
    (4, 2, 'Kantapudi', 16.3641000, 80.1842000, 'GRAVEL_SEASONAL', '522403'),
    (5, 3, 'Piduguralla', 16.4760000, 79.8861000, 'PAVED_ALL_WEATHER', '522413'),
    (6, 4, 'Gurazala', 16.5718000, 79.6345000, 'PAVED_SINGLE_LANE', '522415'),
    -- Guntur
    (7, 5, 'Etukuru', 16.2683000, 80.4494000, 'PAVED_ALL_WEATHER', '522017'),
    (8, 5, 'Nallapadu', 16.3069000, 80.4150000, 'PAVED_ALL_WEATHER', '522005'),
    (9, 6, 'Tenali', 16.2430000, 80.6400000, 'PAVED_ALL_WEATHER', '522201'),
    (10, 6, 'Angalakuduru', 16.2185000, 80.6780000, 'PAVED_SINGLE_LANE', '522211'),
    (11, 7, 'Mangalagiri', 16.4307000, 80.5681000, 'PAVED_ALL_WEATHER', '522503'),
    (12, 8, 'Ponnur', 16.0714000, 80.5517000, 'PAVED_ALL_WEATHER', '522124'),
    -- Kakinada
    (13, 9, 'Ramanayyapeta', 16.9981000, 82.2266000, 'PAVED_ALL_WEATHER', '533005'),
    (14, 9, 'Thimmapuram', 17.0110000, 82.2598000, 'PAVED_SINGLE_LANE', '533005'),
    (15, 10, 'Samalkota', 17.0531000, 82.1695000, 'PAVED_ALL_WEATHER', '533440'),
    (16, 11, 'Peddapuram', 17.0772000, 82.1380000, 'PAVED_ALL_WEATHER', '533437'),
    (17, 12, 'Pithapuram', 17.1165000, 82.2528000, 'PAVED_ALL_WEATHER', '533450'),
    -- Konaseema
    (18, 13, 'Amalapuram', 16.5787000, 82.0061000, 'PAVED_ALL_WEATHER', '533201'),
    (19, 13, 'Peruru', 16.5482000, 82.0211000, 'PAVED_SINGLE_LANE', '533218'),
    (20, 14, 'Ravulapalem', 16.7623000, 81.8384000, 'PAVED_ALL_WEATHER', '533238'),
    (21, 15, 'Razole', 16.4754000, 81.8364000, 'PAVED_ALL_WEATHER', '533242'),
    (22, 16, 'Kothapeta', 16.7165000, 81.9012000, 'PAVED_SINGLE_LANE', '533223'),
    -- East Godavari
    (23, 17, 'Bommur', 16.9685000, 81.8124000, 'PAVED_ALL_WEATHER', '533124'),
    (24, 18, 'Kadiam', 16.9128000, 81.8256000, 'PAVED_ALL_WEATHER', '533126'),
    (25, 19, 'Anaparthy', 16.9351000, 81.9547000, 'PAVED_ALL_WEATHER', '533342'),
    (26, 20, 'Korukonda', 17.1674000, 81.8295000, 'PAVED_SINGLE_LANE', '533289');

-- Bidirectional verified road connectivity edges within realistic corridors
INSERT INTO village_road_connectivity (from_village_id, to_village_id, is_connected, road_type, heavy_machinery_accessible, max_vehicle_weight_kg, notes) VALUES
    -- Palnadu cluster
    (1, 2, TRUE, 'PAVED_SINGLE_LANE', TRUE, 12000.00, 'Direct mandal link road'),
    (2, 1, TRUE, 'PAVED_SINGLE_LANE', TRUE, 12000.00, 'Direct mandal link road'),
    (1, 3, TRUE, 'HIGHWAY', TRUE, 25000.00, 'State highway corridor'),
    (3, 1, TRUE, 'HIGHWAY', TRUE, 25000.00, 'State highway corridor'),
    (2, 3, TRUE, 'PAVED_SINGLE_LANE', TRUE, 10000.00, 'Rural connector'),
    (3, 2, TRUE, 'PAVED_SINGLE_LANE', TRUE, 10000.00, 'Rural connector'),
    (3, 4, TRUE, 'GRAVEL_SEASONAL', FALSE, 6000.00, 'Dry-season access only; small trucks allowed'),
    (4, 3, TRUE, 'GRAVEL_SEASONAL', FALSE, 6000.00, 'Dry-season access only; small trucks allowed'),
    (3, 5, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Narasaraopet-Piduguralla highway'),
    (5, 3, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Narasaraopet-Piduguralla highway'),
    (5, 6, TRUE, 'PAVED_SINGLE_LANE', TRUE, 14000.00, 'Mandal highway link'),
    (6, 5, TRUE, 'PAVED_SINGLE_LANE', TRUE, 14000.00, 'Mandal highway link'),
    -- Guntur cluster
    (7, 8, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Guntur ring road link'),
    (8, 7, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Guntur ring road link'),
    (7, 9, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Guntur-Tenali main road'),
    (9, 7, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Guntur-Tenali main road'),
    (9, 10, TRUE, 'PAVED_SINGLE_LANE', TRUE, 12000.00, 'Canal bank paved road'),
    (10, 9, TRUE, 'PAVED_SINGLE_LANE', TRUE, 12000.00, 'Canal bank paved road'),
    (7, 11, TRUE, 'HIGHWAY', TRUE, 25000.00, 'NH16 corridor'),
    (11, 7, TRUE, 'HIGHWAY', TRUE, 25000.00, 'NH16 corridor'),
    (9, 12, TRUE, 'HIGHWAY', TRUE, 20000.00, 'Tenali-Ponnur corridor'),
    (12, 9, TRUE, 'HIGHWAY', TRUE, 20000.00, 'Tenali-Ponnur corridor'),
    (7, 12, TRUE, 'HIGHWAY', TRUE, 20000.00, 'Guntur-Ponnur link'),
    (12, 7, TRUE, 'HIGHWAY', TRUE, 20000.00, 'Guntur-Ponnur link'),
    -- Kakinada cluster
    (13, 14, TRUE, 'PAVED_SINGLE_LANE', TRUE, 12000.00, 'Coastal village road'),
    (14, 13, TRUE, 'PAVED_SINGLE_LANE', TRUE, 12000.00, 'Coastal village road'),
    (13, 15, TRUE, 'HIGHWAY', TRUE, 25000.00, 'ADB road'),
    (15, 13, TRUE, 'HIGHWAY', TRUE, 25000.00, 'ADB road'),
    (15, 16, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Samalkota-Peddapuram main road'),
    (16, 15, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Samalkota-Peddapuram main road'),
    (15, 17, TRUE, 'HIGHWAY', TRUE, 22000.00, 'NH216 link'),
    (17, 15, TRUE, 'HIGHWAY', TRUE, 22000.00, 'NH216 link'),
    (13, 17, TRUE, 'HIGHWAY', TRUE, 22000.00, 'Kakinada-Pithapuram road'),
    (17, 13, TRUE, 'HIGHWAY', TRUE, 22000.00, 'Kakinada-Pithapuram road'),
    -- Konaseema cluster
    (18, 19, TRUE, 'PAVED_SINGLE_LANE', TRUE, 10000.00, 'Delta link road'),
    (19, 18, TRUE, 'PAVED_SINGLE_LANE', TRUE, 10000.00, 'Delta link road'),
    (18, 22, TRUE, 'HIGHWAY', TRUE, 18000.00, 'NH216 delta highway'),
    (22, 18, TRUE, 'HIGHWAY', TRUE, 18000.00, 'NH216 delta highway'),
    (22, 20, TRUE, 'HIGHWAY', TRUE, 20000.00, 'Kothapeta-Ravulapalem road'),
    (20, 22, TRUE, 'HIGHWAY', TRUE, 20000.00, 'Kothapeta-Ravulapalem road'),
    (18, 21, TRUE, 'PAVED_SINGLE_LANE', TRUE, 12000.00, 'Bridge-connected route'),
    (21, 18, TRUE, 'PAVED_SINGLE_LANE', TRUE, 12000.00, 'Bridge-connected route'),
    -- East Godavari cluster
    (23, 24, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Rajahmundry-Kadiam highway'),
    (24, 23, TRUE, 'HIGHWAY', TRUE, 25000.00, 'Rajahmundry-Kadiam highway'),
    (24, 25, TRUE, 'HIGHWAY', TRUE, 22000.00, 'East Godavari agri corridor'),
    (25, 24, TRUE, 'HIGHWAY', TRUE, 22000.00, 'East Godavari agri corridor'),
    (23, 25, TRUE, 'HIGHWAY', TRUE, 22000.00, 'Bommur-Anaparthy link'),
    (25, 23, TRUE, 'HIGHWAY', TRUE, 22000.00, 'Bommur-Anaparthy link'),
    (23, 26, TRUE, 'PAVED_SINGLE_LANE', TRUE, 14000.00, 'Rajahmundry-Korukonda road'),
    (26, 23, TRUE, 'PAVED_SINGLE_LANE', TRUE, 14000.00, 'Rajahmundry-Korukonda road');

-- Regulated Agricultural Markets (Mandis)
INSERT INTO agricultural_markets (id, name, village_id, market_type, address, latitude, longitude, operating_hours, active) VALUES
    (1, 'Narasaraopet Agricultural Market Yard', 1, 'REGULATED_MANDI', 'Market Yard Road, Narasaraopet, Palnadu', 16.2385000, 80.0562000, '06:00 - 18:00', TRUE),
    (2, 'Guntur Mirchi & Grain Market Yard', 7, 'REGULATED_MANDI', 'Etukuru Road, Guntur, Andhra Pradesh', 16.2712000, 80.4451000, '05:30 - 19:00', TRUE),
    (3, 'Tenali Regulated Market Yard', 9, 'REGULATED_MANDI', 'Station Road, Tenali, Guntur', 16.2458000, 80.6352000, '06:00 - 17:30', TRUE),
    (4, 'Samalkota Paddy Procurement Yard', 15, 'PROCUREMENT_CENTER', 'Canal Road, Samalkota, Kakinada', 17.0510000, 82.1720000, '06:00 - 18:00', TRUE),
    (5, 'Amalapuram Cooperative Market Yard', 18, 'COOPERATIVE_MANDI', 'Main Market Road, Amalapuram, Konaseema', 16.5812000, 82.0085000, '06:00 - 17:30', TRUE),
    (6, 'Rajahmundry Rural Market Yard', 23, 'REGULATED_MANDI', 'NH16 Bypass, Bommur, East Godavari', 16.9660000, 81.8152000, '05:30 - 18:30', TRUE);
