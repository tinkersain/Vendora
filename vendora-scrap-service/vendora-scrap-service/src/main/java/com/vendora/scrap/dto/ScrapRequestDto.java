package com.vendora.scrap.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vendora.scrap.entity.QuantityUnit;
import com.vendora.scrap.entity.ScrapMaterialType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * SCRAP COLLECTION SUBMISSION REQUEST DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Request payload sent by a student to schedule a recyclable scrap pickup.
 * 
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate getters and setters.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScrapRequestDto {

    // Populated from trusted X-User-Id header by controller; hidden from Swagger body schema
    @Schema(hidden = true)
    private Long userId;

    // Recyclable category
    @NotNull(message = "Material type is required")
    private ScrapMaterialType materialType;

    // Optional user description
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    // Estimated quantity of items or weight
    @NotNull(message = "Estimated quantity is required")
    @DecimalMin(value = "0.01", message = "Quantity must be greater than zero")
    private BigDecimal estimatedQuantity;

    // Unit of measurement
    @NotNull(message = "Quantity unit is required")
    private QuantityUnit quantityUnit;

    // Pickup location on campus
    @NotBlank(message = "Pickup location is required")
    @Size(max = 500)
    private String pickupLocation;

    // User's preferred date/time window
    private LocalDateTime preferredPickupTime;

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public ScrapMaterialType getMaterialType() {
        return materialType;
    }

    public void setMaterialType(ScrapMaterialType materialType) {
        this.materialType = materialType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getEstimatedQuantity() {
        return estimatedQuantity;
    }

    public void setEstimatedQuantity(BigDecimal estimatedQuantity) {
        this.estimatedQuantity = estimatedQuantity;
    }

    public QuantityUnit getQuantityUnit() {
        return quantityUnit;
    }

    public void setQuantityUnit(QuantityUnit quantityUnit) {
        this.quantityUnit = quantityUnit;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public LocalDateTime getPreferredPickupTime() {
        return preferredPickupTime;
    }

    public void setPreferredPickupTime(LocalDateTime preferredPickupTime) {
        this.preferredPickupTime = preferredPickupTime;
    }
}
