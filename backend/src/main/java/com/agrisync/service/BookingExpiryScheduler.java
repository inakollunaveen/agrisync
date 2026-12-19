package com.agrisync.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingExpiryScheduler {
    private static final Logger log = LoggerFactory.getLogger(BookingExpiryScheduler.class);

    private final BookingService bookingService;

    public BookingExpiryScheduler(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Scheduled(cron = "${agrisync.optimization.expiry-check-cron:0 */15 * * * *}")
    public void expireBookings() {
        int count = bookingService.expireOverdueProposedBookings();
        if (count > 0) {
            log.info("Expired {} overdue proposed bookings.", count);
        }
    }
}
