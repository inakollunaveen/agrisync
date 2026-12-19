package com.agrisync.optimization.transportation;

import com.agrisync.entity.TransportationRequest;
import com.agrisync.entity.Vehicle;
import com.agrisync.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class FfdBinPackingService {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public record PackedItem(
            TransportationRequest request,
            int pickupSequence,
            BigDecimal costShare,
            BigDecimal soloEstimatedCost,
            BigDecimal estimatedSavings
    ) {}

    public record PackedTrip(
            Vehicle vehicle,
            BigDecimal capacityKg,
            BigDecimal totalWeightKg,
            BigDecimal remainingCapacityKg,
            BigDecimal utilizationPercent,
            BigDecimal tripCost,
            BigDecimal soloBaselineCost,
            BigDecimal totalSavings,
            List<PackedItem> items
    ) {}

    public List<PackedTrip> pack(List<TransportationRequest> requests, List<Vehicle> availableVehicles) {
        if (requests == null || requests.isEmpty()) {
            throw new BadRequestException("At least one transportation request is required.");
        }
        if (availableVehicles == null || availableVehicles.isEmpty()) {
            throw new BadRequestException("No verified available vehicles found for the selected date.");
        }

        List<TransportationRequest> sortedRequests = new ArrayList<>(requests);
        sortedRequests.sort(Comparator.comparing(TransportationRequest::getWeightKg).reversed()
                .thenComparing(TransportationRequest::getId));

        List<Vehicle> sortedVehicles = new ArrayList<>(availableVehicles);
        sortedVehicles.sort(Comparator.comparing(Vehicle::getPayloadCapacityKg)
                .thenComparing(Vehicle::getPerTripCharge));

        List<Vehicle> usedVehicles = new ArrayList<>();
        List<List<TransportationRequest>> bins = new ArrayList<>();
        List<BigDecimal> binWeights = new ArrayList<>();
        List<Long> usedVehicleIds = new ArrayList<>();

        for (TransportationRequest req : sortedRequests) {
            boolean placed = false;
            for (int i = 0; i < bins.size(); i++) {
                BigDecimal newWeight = binWeights.get(i).add(req.getWeightKg());
                if (newWeight.compareTo(usedVehicles.get(i).getPayloadCapacityKg()) <= 0) {
                    bins.get(i).add(req);
                    binWeights.set(i, newWeight);
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                Vehicle chosen = null;
                for (Vehicle candidate : sortedVehicles) {
                    if (!usedVehicleIds.contains(candidate.getId())
                            && candidate.getPayloadCapacityKg().compareTo(req.getWeightKg()) >= 0) {
                        chosen = candidate;
                        break;
                    }
                }
                if (chosen == null) {
                    throw new BadRequestException("Cargo request #" + req.getId() + " (" + req.getWeightKg()
                            + " kg) cannot fit into any remaining available verified vehicle.");
                }
                usedVehicles.add(chosen);
                usedVehicleIds.add(chosen.getId());
                List<TransportationRequest> newBin = new ArrayList<>();
                newBin.add(req);
                bins.add(newBin);
                binWeights.add(req.getWeightKg());
            }
        }

        List<PackedTrip> trips = new ArrayList<>();
        for (int i = 0; i < bins.size(); i++) {
            Vehicle vehicle = usedVehicles.get(i);
            List<TransportationRequest> bin = bins.get(i);
            BigDecimal totalWeight = binWeights.get(i).setScale(2, RoundingMode.HALF_UP);
            BigDecimal capacity = vehicle.getPayloadCapacityKg().setScale(2, RoundingMode.HALF_UP);
            BigDecimal remaining = capacity.subtract(totalWeight).setScale(2, RoundingMode.HALF_UP);
            BigDecimal utilization = totalWeight.multiply(HUNDRED)
                    .divide(capacity, 2, RoundingMode.HALF_UP);
            BigDecimal tripCost = vehicle.getPerTripCharge().setScale(2, RoundingMode.HALF_UP);

            BigDecimal allocatedSoFar = BigDecimal.ZERO;
            BigDecimal soloBaseline = BigDecimal.ZERO;
            List<PackedItem> items = new ArrayList<>();

            for (int j = 0; j < bin.size(); j++) {
                TransportationRequest req = bin.get(j);
                BigDecimal share;
                if (j == bin.size() - 1) {
                    share = tripCost.subtract(allocatedSoFar).setScale(2, RoundingMode.HALF_UP);
                } else {
                    share = tripCost.multiply(req.getWeightKg())
                            .divide(totalWeight, 2, RoundingMode.HALF_UP);
                    allocatedSoFar = allocatedSoFar.add(share);
                }
                BigDecimal soloCost = estimateSoloTripCost(req.getWeightKg(), sortedVehicles);
                BigDecimal savings = soloCost.subtract(share).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
                soloBaseline = soloBaseline.add(soloCost);
                items.add(new PackedItem(req, j + 1, share, soloCost, savings));
            }
            BigDecimal totalSavings = soloBaseline.subtract(tripCost).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            trips.add(new PackedTrip(
                    vehicle, capacity, totalWeight, remaining, utilization,
                    tripCost, soloBaseline.setScale(2, RoundingMode.HALF_UP), totalSavings, items
            ));
        }
        return trips;
    }

    private BigDecimal estimateSoloTripCost(BigDecimal weightKg, List<Vehicle> sortedVehicles) {
        for (Vehicle v : sortedVehicles) {
            if (v.getPayloadCapacityKg().compareTo(weightKg) >= 0) {
                return v.getPerTripCharge().setScale(2, RoundingMode.HALF_UP);
            }
        }
        return sortedVehicles.get(sortedVehicles.size() - 1).getPerTripCharge().setScale(2, RoundingMode.HALF_UP);
    }
}
