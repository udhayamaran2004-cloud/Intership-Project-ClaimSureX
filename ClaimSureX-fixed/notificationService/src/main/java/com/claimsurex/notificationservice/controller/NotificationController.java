package com.claimsurex.notificationservice.controller;

import com.claimsurex.notificationservice.dto.NotificationRequestDTO;
import com.claimsurex.notificationservice.dto.NotificationResponseDTO;
import com.claimsurex.notificationservice.enums.NotificationStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "APIs for managing notifications and alerts in ClaimSureX")
public interface NotificationController {

    @Operation(
            summary = "Create a new notification",
            description = "Creates a new notification alert for a user. Status defaults to UNREAD if not provided."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Notification created successfully",
                    content = @Content(schema = @Schema(implementation = NotificationResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed — missing required fields",
                    content = @Content(schema = @Schema())
            )
    })
    @PostMapping
    ResponseEntity<NotificationResponseDTO> createNotification(
            @Valid @RequestBody NotificationRequestDTO requestDTO);

    @Operation(
            summary = "Get notification by ID",
            description = "Retrieves a single notification by its unique ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notification found",
                    content = @Content(schema = @Schema(implementation = NotificationResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notification not found",
                    content = @Content(schema = @Schema())
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<NotificationResponseDTO> getNotificationById(
            @Parameter(description = "ID of the notification to retrieve", required = true)
            @PathVariable Long id);

    @Operation(
            summary = "Get all notifications for a user",
            description = "Retrieves all notifications belonging to a specific user regardless of status."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notifications retrieved successfully",
                    content = @Content(schema = @Schema(implementation = NotificationResponseDTO.class))
            )
    })
    @GetMapping("/user/{userId}")
    ResponseEntity<List<NotificationResponseDTO>> getNotificationsByUserId(
            @Parameter(description = "ID of the user whose notifications to retrieve", required = true)
            @PathVariable Long userId);

    @Operation(
            summary = "Get unread notifications for a user",
            description = "Retrieves only UNREAD notifications for a specific user."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Unread notifications retrieved successfully",
                    content = @Content(schema = @Schema(implementation = NotificationResponseDTO.class))
            )
    })
    @GetMapping("/user/{userId}/unread")
    ResponseEntity<List<NotificationResponseDTO>> getUnreadNotificationsByUserId(
            @Parameter(description = "ID of the user whose unread notifications to retrieve", required = true)
            @PathVariable Long userId);

    @Operation(
            summary = "Update notification status",
            description = "Updates the status of a notification to READ, UNREAD, or DISMISSED."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notification status updated successfully",
                    content = @Content(schema = @Schema(implementation = NotificationResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notification not found",
                    content = @Content(schema = @Schema())
            )
    })
    @PatchMapping("/{id}/status")
    ResponseEntity<NotificationResponseDTO> updateNotificationStatus(
            @Parameter(description = "ID of the notification to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "New status value — READ, UNREAD, or DISMISSED", required = true)
            @RequestParam NotificationStatus status);

    @Operation(
            summary = "Delete a notification",
            description = "Permanently deletes a notification by its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Notification deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notification not found",
                    content = @Content(schema = @Schema())
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteNotification(
            @Parameter(description = "ID of the notification to delete", required = true)
            @PathVariable Long id);
}