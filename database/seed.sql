-- ============================================================================
-- Smart City Management System - sample seed data
-- ----------------------------------------------------------------------------
-- Apply AFTER schema.sql (PostgreSQL / Supabase):
--
--     psql "$SUPABASE_DB_URL" -f database/seed.sql
--     (or paste into the Supabase SQL Editor)
--
-- NOTE: no administrator row is seeded. The first admin is provisioned at
-- startup from ADMIN_USERNAME / ADMIN_INITIAL_PASSWORD (see AdminBootstrap),
-- so this file can be committed to a public repository safely.
--
-- The five demo citizens below have BCrypt (cost 12) hashes of passwords that
-- are RANDOMLY GENERATED PER DEPLOYMENT and are deliberately NOT written down
-- anywhere in this repository. If you need to log in as one of them, set a new
-- password with the registration flow (or rotate the hash) instead of looking
-- for a published one.
--
-- To rotate a hash locally:
--     java -cp smart-city-core/target/smart-city-core-1.0.0.jar \
--          com.smartcity.security.PasswordHasherDemo <new-plaintext>
-- ============================================================================

INSERT INTO citizens (name, email, phone, password_hash, address) VALUES
('Aarav Sharma',  'aarav@example.com',  '9876543210', '$2a$12$kOPXgEozg3yzpAKViVGhwe80piOg6BIwlqJR3T46OYCcA4mFllQQ.', '12 MG Road, Bangalore'),
('Priya Patel',   'priya@example.com',  '9123456780', '$2a$12$rZLkR5rWZin3Jnm0ifOL8ul0tWZAQqxalq.VURHDtud/wKo86LDvO', '45 Park Street, Kolkata'),
('Rahul Verma',   'rahul@example.com',  '9988776655', '$2a$12$Asm49YRhlMxJpTcqpQOgPuBAQUA6RCQ.i87o7LeQScECDBcYKCJUG', '78 Marine Drive, Mumbai'),
('Anjali Iyer',   'anjali@example.com', '9001122334', '$2a$12$YeJd2A6CpodAXkoPt/NHyeAlJgcdTMAarzzAOup4o/Qpw/04jZ4Mi', '23 Anna Salai, Chennai'),
('Vikram Singh',  'vikram@example.com', '9445566778', '$2a$12$WipRliqJG9183C/JQAU7febYhCg796arDTx3AYUt1OZXzXlYzJA4e', '56 Connaught Place, Delhi');

INSERT INTO complaints (citizen_id, subject, description, status) VALUES
(1, 'Street light not working',  'Pole #45 near MG Road has been dark for 3 nights.',                     'Pending'),
(2, 'Garbage collection missed', 'Tuesday pickup was missed on Park Street.',                              'In Progress'),
(3, 'Pothole on Marine Drive',   'Large pothole near junction with risk of accidents.',                  'Pending'),
(1, 'Water leakage',             'Continuous leakage from main pipe near house.',                         'Resolved'),
(4, 'Street dog menace',         'Stray dog pack near Anna Salai is unsafe for children.',                'Pending');

INSERT INTO feedback (citizen_id, rating, comment) VALUES
(1, 5, 'Excellent response time on my complaint. Thank you!'),
(2, 4, 'Garbage collection issue resolved within 2 days.'),
(3, 3, 'Pothole still pending after 5 days. Please expedite.'),
(4, 5, 'Very happy with the new city service portal.');

INSERT INTO services (service_name, description, department, status) VALUES
('Water Supply',       '24x7 municipal water supply for registered households', 'Water Board',     'Active'),
('Garbage Collection', 'Daily door-to-door collection, 6 AM to 9 AM',            'Sanitation Dept', 'Active'),
('Street Lighting',    'Maintenance and installation of street lights',          'Public Works',    'Active'),
('Public Health',      'Free health check-up camps every weekend',               'Health Dept',     'Active'),
('Road Maintenance',   'Pothole repair and resurfacing requests',                'Public Works',    'Maintenance'),
('Sanitation',         'Public toilet cleaning and maintenance',                 'Sanitation Dept', 'Active');
