ALTER TABLE bookings
    MODIFY COLUMN check_in_date DATETIME NOT NULL,
    MODIFY COLUMN check_out_date DATETIME NOT NULL;

ALTER TABLE bookings
    CHANGE COLUMN check_in_date check_in_date_time DATETIME NOT NULL,
    CHANGE COLUMN check_out_date check_out_date_time DATETIME NOT NULL,
    DROP INDEX idx_booking_room_dates,
    ADD INDEX idx_booking_room_date_times (room_id, check_in_date_time, check_out_date_time);
