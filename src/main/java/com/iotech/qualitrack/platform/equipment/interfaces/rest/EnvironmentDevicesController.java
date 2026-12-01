package com.iotech.qualitrack.platform.equipment.interfaces.rest;

import com.iotech.qualitrack.platform.equipment.application.commandservices.EquipmentCommandService;
import com.iotech.qualitrack.platform.equipment.domain.model.commands.AssignEquipmentToEnvironmentCommand;
import com.iotech.qualitrack.platform.equipment.domain.model.commands.AssignIotDeviceToEdgeGatewayCommand;
import com.iotech.qualitrack.platform.equipment.domain.model.valueobjects.IotDeviceType;
import com.iotech.qualitrack.platform.equipment.interfaces.rest.resources.AssignDeviceResource;
import com.iotech.qualitrack.platform.equipment.interfaces.rest.resources.AssignEdgeGatewayResource;
import com.iotech.qualitrack.platform.equipment.interfaces.rest.resources.EquipmentResource;
import com.iotech.qualitrack.platform.equipment.interfaces.rest.transform.EquipmentLocationUriAssembler;
import com.iotech.qualitrack.platform.equipment.interfaces.rest.transform.EquipmentResourceFromEntityAssembler;
import com.iotech.qualitrack.platform.shared.interfaces.rest.resources.ErrorResource;
import com.iotech.qualitrack.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Association of IoT devices with the environment they supervise (US52, US54, TS38, TS40) and with the Edge Gateway
 * of the environment that serves them (US114, TS111).
 */
@RestController
@RequestMapping(value = "/api/v1/laboratories/{laboratoryId}/environments/{environmentId}", produces = APPLICATION_JSON_VALUE)
@PreAuthorize("@tenantAccess.allows('laboratoryId', #laboratoryId) and hasAnyAuthority('ROLE_QA_MANAGER', 'ROLE_ADMIN')")
public class EnvironmentDevicesController {
    private final EquipmentCommandService equipmentCommandService;

    public EnvironmentDevicesController(EquipmentCommandService equipmentCommandService) {
        this.equipmentCommandService = equipmentCommandService;
    }

    @PostMapping(value = "/environmental-devices", consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Associate an environmental device with the environment",
            description = "The environmental device supervises the environment; an environment has at most one.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Environmental device located in the environment",
                    content = @Content(schema = @Schema(implementation = EquipmentResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content(schema = @Schema(implementation = ErrorResource.class))),
            @ApiResponse(responseCode = "403", description = "Environment not available to the account or missing quality role"),
            @ApiResponse(responseCode = "404", description = "Environmental device or environment not registered in the laboratory",
                    content = @Content(schema = @Schema(implementation = ErrorResource.class))),
            @ApiResponse(responseCode = "409", description = "The environment already has another environmental device",
                    content = @Content(schema = @Schema(implementation = ErrorResource.class)))
    })
    public ResponseEntity<?> associateEnvironmentalDevice(@PathVariable Long laboratoryId, @PathVariable Long environmentId,
                                                          @Valid @RequestBody AssignDeviceResource resource) {
        return associate(laboratoryId, environmentId, resource, IotDeviceType.ENVIRONMENTAL_DEVICE);
    }

    @PostMapping(value = "/container-monitors", consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Associate a container monitor with the environment",
            description = "Relates the measurements of the container monitor with the environment where the container is kept.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Container monitor located in the environment",
                    content = @Content(schema = @Schema(implementation = EquipmentResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content(schema = @Schema(implementation = ErrorResource.class))),
            @ApiResponse(responseCode = "403", description = "Environment not available to the account or missing quality role"),
            @ApiResponse(responseCode = "404", description = "Container monitor or environment not registered in the laboratory",
                    content = @Content(schema = @Schema(implementation = ErrorResource.class)))
    })
    public ResponseEntity<?> associateContainerMonitor(@PathVariable Long laboratoryId, @PathVariable Long environmentId,
                                                       @Valid @RequestBody AssignDeviceResource resource) {
        return associate(laboratoryId, environmentId, resource, IotDeviceType.CONTAINER_MONITOR);
    }

    @PutMapping(value = "/iot-devices/{deviceId}/edge-gateway", consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Choose the Edge Gateway that serves an IoT device",
            description = "The Edge Gateway must be located in the same environment as the device and serve fewer than "
                    + "15 devices. Any Edge Gateway of the environment can take devices: none has to be full first. "
                    + "The Edge of that Gateway receives the device in its next synchronization of the registry.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "IoT device served by the Edge Gateway",
                    content = @Content(schema = @Schema(implementation = EquipmentResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content(schema = @Schema(implementation = ErrorResource.class))),
            @ApiResponse(responseCode = "403", description = "Environment not available to the account or missing quality role"),
            @ApiResponse(responseCode = "404", description = "IoT device or Edge Gateway not located in the environment",
                    content = @Content(schema = @Schema(implementation = ErrorResource.class))),
            @ApiResponse(responseCode = "409", description = "The Edge Gateway already serves 15 IoT devices",
                    content = @Content(schema = @Schema(implementation = ErrorResource.class)))
    })
    public ResponseEntity<?> assignEdgeGateway(@PathVariable Long laboratoryId, @PathVariable Long environmentId,
                                               @PathVariable Long deviceId,
                                               @Valid @RequestBody AssignEdgeGatewayResource resource) {
        return chooseEdgeGateway(new AssignIotDeviceToEdgeGatewayCommand(laboratoryId, environmentId, deviceId,
                resource.edgeGatewayId()));
    }

    @DeleteMapping("/iot-devices/{deviceId}/edge-gateway")
    @Operation(summary = "Leave an IoT device without an Edge Gateway",
            description = "No Edge receives the device until an Edge Gateway of the environment is chosen again.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "IoT device without an Edge Gateway",
                    content = @Content(schema = @Schema(implementation = EquipmentResource.class))),
            @ApiResponse(responseCode = "403", description = "Environment not available to the account or missing quality role"),
            @ApiResponse(responseCode = "404", description = "IoT device not located in the environment",
                    content = @Content(schema = @Schema(implementation = ErrorResource.class)))
    })
    public ResponseEntity<?> releaseEdgeGateway(@PathVariable Long laboratoryId, @PathVariable Long environmentId,
                                                @PathVariable Long deviceId) {
        return chooseEdgeGateway(new AssignIotDeviceToEdgeGatewayCommand(laboratoryId, environmentId, deviceId, null));
    }

    private ResponseEntity<?> chooseEdgeGateway(AssignIotDeviceToEdgeGatewayCommand command) {
        return ResponseEntityAssembler.toResponseEntityFromResult(equipmentCommandService.handle(command),
                EquipmentResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }

    private ResponseEntity<?> associate(Long laboratoryId, Long environmentId, AssignDeviceResource resource, IotDeviceType deviceType) {
        var command = new AssignEquipmentToEnvironmentCommand(laboratoryId, environmentId, resource.deviceId(), deviceType);
        return ResponseEntityAssembler.toCreatedResponseEntityAtLocation(equipmentCommandService.handle(command),
                EquipmentResourceFromEntityAssembler::toResourceFromEntity, EquipmentLocationUriAssembler::toUriFromEntity);
    }
}
