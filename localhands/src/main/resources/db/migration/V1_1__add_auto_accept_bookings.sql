-- Add auto_accept_bookings column to partner table
-- This allows partners to automatically accept new bookings without manual review

ALTER TABLE partner 
ADD COLUMN auto_accept_bookings BOOLEAN DEFAULT FALSE;

-- Update existing partners to have auto_accept_bookings set to false by default
UPDATE partner SET auto_accept_bookings = FALSE WHERE auto_accept_bookings IS NULL;