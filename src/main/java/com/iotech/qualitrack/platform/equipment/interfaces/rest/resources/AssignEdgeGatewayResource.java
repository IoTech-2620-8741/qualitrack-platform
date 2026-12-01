package com.iotech.qualitrack.platform.equipment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request body to choose the Edge Gateway that serves an IoT device of the environment of the path.
 */
@Schema(name = "AssignEdgeGatewayRequest", description = "Edge Gateway of the environment that serves the IoT device")
public record AssignEdgeGatewayResource(
        @Schema(description = "Equipment identifier of the Edge Gateway", example = "30") @NotNull @Positive Long edgeGatewayId
) {
}
