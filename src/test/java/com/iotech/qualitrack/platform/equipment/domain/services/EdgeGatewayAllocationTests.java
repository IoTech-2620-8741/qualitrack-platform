package com.iotech.qualitrack.platform.equipment.domain.services;

import com.iotech.qualitrack.platform.equipment.domain.model.aggregates.Equipment;
import com.iotech.qualitrack.platform.equipment.domain.model.valueobjects.DeviceId;
import com.iotech.qualitrack.platform.equipment.domain.model.valueobjects.EquipmentStatus;
import com.iotech.qualitrack.platform.equipment.domain.model.valueobjects.EquipmentType;
import com.iotech.qualitrack.platform.equipment.domain.model.valueobjects.IotDeviceType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Covers which Edge Gateway of an environment serves each of its IoT devices (US114).
 */
class EdgeGatewayAllocationTests {

    @Test
    void environmentWithoutGatewaysLeavesEveryDeviceUncovered() {
        var environment = new ArrayList<Equipment>();
        ids(1, 3).forEach(id -> environment.add(device(id, null)));

        var allocation = EdgeGatewayAllocation.ofEnvironment(environment);

        assertThat(allocation.deviceIdsByGatewayId()).isEmpty();
        assertThat(allocation.uncoveredDeviceIds()).containsExactly(1L, 2L, 3L);
        assertThat(allocation.deviceIdsOf(90L)).isEmpty();
    }

    @Test
    void eachGatewayServesTheDevicesAssignedToItWithoutFillingTheFirstOne() {
        var environment = new ArrayList<Equipment>();
        environment.add(gateway(90L, EquipmentStatus.OPERATIONAL));
        environment.add(gateway(91L, EquipmentStatus.OPERATIONAL));
        environment.add(device(1L, 91L));
        environment.add(device(2L, 90L));
        environment.add(device(3L, 91L));

        var allocation = EdgeGatewayAllocation.ofEnvironment(environment);

        assertThat(allocation.deviceIdsByGatewayId().keySet()).containsExactly(90L, 91L);
        assertThat(allocation.deviceIdsOf(90L)).containsExactly(2L);
        assertThat(allocation.deviceIdsOf(91L)).containsExactly(1L, 3L);
        assertThat(allocation.uncoveredDeviceIds()).isEmpty();
    }

    @Test
    void deviceWithoutAGatewayIsUncoveredEvenWhenAGatewayHasRoom() {
        var environment = new ArrayList<Equipment>();
        environment.add(gateway(90L, EquipmentStatus.OPERATIONAL));
        environment.add(device(1L, 90L));
        environment.add(device(2L, null));

        var allocation = EdgeGatewayAllocation.ofEnvironment(environment);

        assertThat(allocation.deviceIdsOf(90L)).containsExactly(1L);
        assertThat(allocation.uncoveredDeviceIds()).containsExactly(2L);
    }

    @Test
    void gatewayOutOfServiceServesNoDeviceAndItsDevicesStayUncovered() {
        var environment = new ArrayList<Equipment>();
        environment.add(gateway(90L, EquipmentStatus.OUT_OF_SERVICE));
        environment.add(gateway(91L, EquipmentStatus.OPERATIONAL));
        environment.add(device(1L, 90L));
        environment.add(device(2L, 91L));

        var allocation = EdgeGatewayAllocation.ofEnvironment(environment);

        assertThat(allocation.deviceIdsByGatewayId().keySet()).containsExactly(91L);
        assertThat(allocation.deviceIdsOf(90L)).isEmpty();
        assertThat(allocation.deviceIdsOf(91L)).containsExactly(2L);
        assertThat(allocation.uncoveredDeviceIds()).containsExactly(1L);
    }

    @Test
    void deviceAssignedToAGatewayOfAnotherEnvironmentIsUncovered() {
        var environment = new ArrayList<Equipment>();
        environment.add(gateway(90L, EquipmentStatus.OPERATIONAL));
        environment.add(device(1L, 77L));

        var allocation = EdgeGatewayAllocation.ofEnvironment(environment);

        assertThat(allocation.deviceIdsOf(90L)).isEmpty();
        assertThat(allocation.uncoveredDeviceIds()).containsExactly(1L);
    }

    @Test
    void deviceWithoutExternalIdentifierAndOrdinaryEquipmentAreIgnored() {
        var environment = new ArrayList<Equipment>();
        environment.add(gateway(90L, EquipmentStatus.OPERATIONAL));
        environment.add(new Equipment(1L, 1L, 5L, "Monitor 1", new EquipmentType("IOT_DEVICE"), "ESP32-S3", "SN-1",
                EquipmentStatus.OPERATIONAL, null, IotDeviceType.CONTAINER_MONITOR, "1.0.0", 90L));
        environment.add(new Equipment(2L, 1L, 5L, "Tablet press", new EquipmentType("Press"), "TP-200", "SN-2",
                EquipmentStatus.OPERATIONAL, null, null, null, null));

        var allocation = EdgeGatewayAllocation.ofEnvironment(environment);

        assertThat(allocation.deviceIdsOf(90L)).isEmpty();
        assertThat(allocation.uncoveredDeviceIds()).isEmpty();
    }

    @Test
    void gatewayHasRoomUntilFifteenDevicesAreAssignedToIt() {
        var environment = new ArrayList<Equipment>();
        environment.add(gateway(90L, EquipmentStatus.OPERATIONAL));
        environment.add(gateway(91L, EquipmentStatus.OPERATIONAL));
        ids(1, 14).forEach(id -> environment.add(device(id, 90L)));

        assertThat(EdgeGatewayAllocation.hasRoomFor(environment, 90L)).isTrue();
        environment.add(device(15L, 90L));
        assertThat(EdgeGatewayAllocation.hasRoomFor(environment, 90L)).isFalse();
        assertThat(EdgeGatewayAllocation.hasRoomFor(environment, 91L)).isTrue();
        assertThat(EdgeGatewayAllocation.ofEnvironment(environment).deviceIdsOf(90L)).hasSize(15);
    }

    @Test
    void devicesOfAGatewayInMaintenanceStillCountForItsRoom() {
        var environment = new ArrayList<Equipment>();
        environment.add(gateway(90L, EquipmentStatus.MAINTENANCE));
        ids(1, 15).forEach(id -> environment.add(device(id, 90L)));

        assertThat(EdgeGatewayAllocation.hasRoomFor(environment, 90L)).isFalse();
        assertThat(EdgeGatewayAllocation.ofEnvironment(environment).uncoveredDeviceIds()).hasSize(15);
    }

    private static List<Long> ids(long from, long to) {
        return LongStream.rangeClosed(from, to).boxed().toList();
    }

    private static Equipment gateway(Long id, EquipmentStatus status) {
        return new Equipment(id, 1L, 5L, "Edge Gateway " + id, new EquipmentType(Equipment.EDGE_GATEWAY_TYPE),
                "Raspberry Pi 4", "RPI-" + id, status, new DeviceId("EDGE-" + id), null, null, null);
    }

    private static Equipment device(Long id, Long edgeGatewayId) {
        return new Equipment(id, 1L, 5L, "Monitor " + id, new EquipmentType("IOT_DEVICE"), "ESP32-S3", "SN-" + id,
                EquipmentStatus.OPERATIONAL, new DeviceId("ESP32-" + id), IotDeviceType.CONTAINER_MONITOR, "1.0.0",
                edgeGatewayId);
    }
}
