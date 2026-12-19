package com.agrisync.optimization.routing;

import java.math.BigDecimal;

public record RoutingResult(
        BigDecimal distanceKm,
        BigDecimal durationMinutes,
        boolean cached,
        String provider
) {}
