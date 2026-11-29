-- Set 3: Hospital Bed Capacity Control
-- Run this file after triggers.sql.
USE hospital_bed_db;

-- TEST 1: Successful INSERT (Ward 1 has one free bed).
INSERT INTO admissions
    (admission_id, patient_name, ward_id, admission_date, status)
VALUES
    (1002, 'Kavya', 1, '2026-11-29 11:00:00', 'ADMITTED');

-- Screenshot query: Ward 1 should now have 2 admitted patients (full).
SELECT w.ward_id, w.ward_name, w.capacity,
       COUNT(a.admission_id) AS occupied_beds
FROM wards w
LEFT JOIN admissions a
       ON a.ward_id = w.ward_id
      AND a.status = 'ADMITTED'
WHERE w.ward_id = 1
GROUP BY w.ward_id, w.ward_name, w.capacity;

-- TEST 2: Attempt another admission into the full ward.
-- Expected: Error 1644 / SQLSTATE 45000 with the custom message.
-- Run this statement separately because it is expected to fail.
INSERT INTO admissions
    (admission_id, patient_name, ward_id, admission_date, status)
VALUES
    (1003, 'Ravi', 1, '2026-11-29 11:30:00', 'ADMITTED');

-- Screenshot query: the rejected patient should NOT be present.
SELECT * FROM admissions WHERE admission_id = 1003;

-- TEST 3: UPDATE an admission and verify the audit record.
UPDATE admissions
SET status = 'DISCHARGED'
WHERE admission_id = 1002;

-- Screenshot query: should show an UPDATE audit row with
-- old_status = ADMITTED and new_status = DISCHARGED.
SELECT * FROM admission_audit
ORDER BY audit_id;

-- TEST 4: DELETE an admission and verify the audit record.
DELETE FROM admissions
WHERE admission_id = 2001;

-- Screenshot query: should show a DELETE audit row for admission 2001.
SELECT * FROM admission_audit
ORDER BY audit_id;

-- TEST 5: Multi-row INSERT: first row would fill Ward 1;
-- second row exceeds capacity. The entire INSERT statement should fail.
-- Run this statement separately.
INSERT INTO admissions
    (admission_id, patient_name, ward_id, admission_date, status)
VALUES
    (1010, 'Nila', 1, '2026-11-29 12:00:00', 'ADMITTED'),
    (1011, 'Suresh', 1, '2026-11-29 12:05:00', 'ADMITTED');

-- Screenshot query after the failed multi-row INSERT:
-- neither 1010 nor 1011 should exist. With InnoDB, the statement is atomic.
SELECT * FROM admissions
WHERE admission_id IN (1010, 1011);

-- The failed multi-row statement should not leave its audit entries either.
SELECT * FROM admission_audit
WHERE admission_id IN (1010, 1011);

-- Final occupancy check.
SELECT w.ward_id, w.ward_name, w.capacity,
       COUNT(a.admission_id) AS occupied_beds
FROM wards w
LEFT JOIN admissions a
       ON a.ward_id = w.ward_id
      AND a.status = 'ADMITTED'
GROUP BY w.ward_id, w.ward_name, w.capacity
ORDER BY w.ward_id;
