-- Private Live Tracking Migration
-- Adds travel_status, availability_status, eta_text, status_message to donor_tracking_sessions
-- Safe to run once (uses IF NOT EXISTS).

ALTER TABLE donor_tracking_sessions
  ADD COLUMN IF NOT EXISTS availability_status VARCHAR(50) NULL AFTER distance_km,
  ADD COLUMN IF NOT EXISTS travel_status VARCHAR(60) NULL AFTER availability_status,
  ADD COLUMN IF NOT EXISTS eta_text VARCHAR(60) NULL AFTER travel_status,
  ADD COLUMN IF NOT EXISTS status_message VARCHAR(255) NULL AFTER eta_text;
