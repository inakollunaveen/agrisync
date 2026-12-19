package com.agrisync.optimization.scheduling;

import com.agrisync.entity.Machinery;
import com.agrisync.entity.MachineryRequest;
import com.agrisync.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class EdfSchedulerService {
    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);
    private static final long TURNAROUND_MINUTES = 30L;

    public record ScheduledSlot(
            MachineryRequest request,
            int sequenceOrder,
            BigDecimal workingHours,
            Instant startAt,
            Instant endAt
    ) {}

    public List<ScheduledSlot> schedule(Machinery machinery,
                                        List<MachineryRequest> requests,
                                        LocalDate scheduleStartDate) {
        if (requests == null || requests.isEmpty()) {
            throw new BadRequestException("At least one machinery request is required for scheduling.");
        }
        BigDecimal capacity = machinery.getWorkingCapacityAcresPerHour();
        if (capacity == null || capacity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Machinery working capacity must be greater than zero.");
        }

        List<MachineryRequest> sorted = new ArrayList<>(requests);
        sorted.sort(Comparator.comparing(MachineryRequest::getDeadlineDate)
                .thenComparing(MachineryRequest::getPreferredStartDate)
                .thenComparing(MachineryRequest::getId));

        Instant cursor = scheduleStartDate.atTime(LocalTime.of(7, 0)).toInstant(ZoneOffset.UTC);
        List<ScheduledSlot> slots = new ArrayList<>();
        int seq = 1;

        for (MachineryRequest req : sorted) {
            BigDecimal hours = req.getAcreage().divide(capacity, 2, RoundingMode.HALF_UP);
            long minutes = hours.multiply(MINUTES_PER_HOUR).setScale(0, RoundingMode.CEILING).longValue();
            if (minutes < 30L) {
                minutes = 30L;
            }
            Instant startAt = cursor;
            Instant endAt = startAt.plusSeconds(minutes * 60L);
            Instant deadlineEnd = req.getDeadlineDate().atTime(LocalTime.of(23, 59)).toInstant(ZoneOffset.UTC);
            if (endAt.isAfter(deadlineEnd)) {
                throw new BadRequestException("Request #" + req.getId() + " cannot meet its deadline date "
                        + req.getDeadlineDate() + " with the selected machine capacity.");
            }
            slots.add(new ScheduledSlot(req, seq++, hours, startAt, endAt));
            cursor = endAt.plusSeconds(TURNAROUND_MINUTES * 60L);
        }
        return slots;
    }
}
