package com.iotech.qualitrack.platform.equipment.domain.model.commands;

import static com.iotech.qualitrack.platform.equipment.domain.model.commands.CommandText.identifier;

/**
 * Command to choose the Edge Gateway that serves an IoT device of an environment (US114).
 *
 * @param laboratoryId laboratory that owns the device and the environment
 * @param environmentId environment where the device and the Edge Gateway are located
 * @param deviceId IoT device (environmental device or container monitor)
 * @param edgeGatewayId Edge Gateway of the environment that serves the device, or null to leave it without one
 */
public record AssignIotDeviceToEdgeGatewayCommand(
        Long laboratoryId,
        Long environmentId,
        Long deviceId,
        Long edgeGatewayId
) {
    public AssignIotDeviceToEdgeGatewayCommand {
        identifier(laboratoryId, "laboratoryId");
        identifier(environmentId, "environmentId");
        identifier(deviceId, "deviceId");
        if (edgeGatewayId != null) {
            identifier(edgeGatewayId, "edgeGatewayId");
        }
    }
}
