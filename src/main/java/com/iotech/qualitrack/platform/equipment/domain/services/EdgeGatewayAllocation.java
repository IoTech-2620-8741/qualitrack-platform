package com.iotech.qualitrack.platform.equipment.domain.services;

import com.iotech.qualitrack.platform.equipment.domain.model.aggregates.Equipment;
import com.iotech.qualitrack.platform.equipment.domain.model.valueobjects.EquipmentStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Which Edge Gateway of one environment serves each of its IoT devices.
 *
 * <p>The user chooses the Edge Gateway of each IoT device among the Gateways of its environment (US114), and any
 * Gateway can take devices while it serves fewer than {@value #MAX_DEVICES_PER_EDGE_GATEWAY}: none has to be full
 * before another one receives devices. A device without a Gateway, or whose Gateway is not operational, has no
 * Gateway that receives its readings.</p>
 *
 * @param deviceIdsByGatewayId devices served by each operational Gateway, by Gateway identifier
 * @param uncoveredDeviceIds devices of the environment that no operational Gateway serves
 */
public record EdgeGatewayAllocation(Map<Long, List<Long>> deviceIdsByGatewayId, List<Long> uncoveredDeviceIds) {

    /** Number of IoT devices one Edge Gateway serves at most. */
    public static final int MAX_DEVICES_PER_EDGE_GATEWAY = 15;

    /**
     * Reads which operational Edge Gateway serves each IoT device located in an environment.
     *
     * <p>Ordinary equipment is ignored, and so are the devices without an external identifier, which the Edge
     * cannot recognize. A Gateway in maintenance or out of service cannot connect, so its devices are left without
     * a Gateway until it is operational again or the user chooses another one.</p>
     *
     * @param environmentEquipment everything located in one environment
     * @return the devices of each operational Gateway and the devices without one
     */
    public static EdgeGatewayAllocation ofEnvironment(Collection<Equipment> environmentEquipment) {
        var served = new LinkedHashMap<Long, List<Long>>();
        environmentEquipment.stream()
                .filter(equipment -> equipment.isEdgeGateway() && equipment.getStatus() == EquipmentStatus.OPERATIONAL)
                .map(Equipment::getId).distinct().sorted()
                .forEach(gatewayId -> served.put(gatewayId, new ArrayList<>()));
        var uncovered = new ArrayList<Long>();
        environmentEquipment.stream()
                .filter(equipment -> equipment.isIotDevice() && equipment.getSensorExternalId() != null)
                .sorted(Comparator.comparing(Equipment::getId))
                .forEach(device -> {
                    var devices = device.getEdgeGatewayId() == null ? null : served.get(device.getEdgeGatewayId());
                    if (devices != null && devices.size() < MAX_DEVICES_PER_EDGE_GATEWAY) {
                        devices.add(device.getId());
                    } else {
                        uncovered.add(device.getId());
                    }
                });
        var allocation = new LinkedHashMap<Long, List<Long>>();
        served.forEach((gatewayId, devices) -> allocation.put(gatewayId, List.copyOf(devices)));
        return new EdgeGatewayAllocation(Collections.unmodifiableMap(allocation), List.copyOf(uncovered));
    }

    /**
     * Whether a Gateway of the environment can take one more IoT device.
     *
     * <p>Every device assigned to the Gateway counts, also while the Gateway is not operational, so it never holds
     * more than {@value #MAX_DEVICES_PER_EDGE_GATEWAY} devices when it connects again.</p>
     *
     * @param environmentEquipment everything located in the environment of the Gateway
     * @param gatewayId equipment identifier of the Edge Gateway
     * @return whether it serves fewer than {@value #MAX_DEVICES_PER_EDGE_GATEWAY} devices
     */
    public static boolean hasRoomFor(Collection<Equipment> environmentEquipment, Long gatewayId) {
        long assigned = environmentEquipment.stream()
                .filter(equipment -> equipment.isIotDevice() && equipment.isAssignedToEdgeGateway(gatewayId))
                .map(Equipment::getId).filter(Objects::nonNull).distinct().count();
        return assigned < MAX_DEVICES_PER_EDGE_GATEWAY;
    }

    /**
     * Devices served by one Gateway.
     *
     * @param gatewayId equipment identifier of the Edge Gateway
     * @return its devices, or none when the Gateway is not operational or not in the environment
     */
    public List<Long> deviceIdsOf(Long gatewayId) {
        return deviceIdsByGatewayId.getOrDefault(gatewayId, List.of());
    }
}
