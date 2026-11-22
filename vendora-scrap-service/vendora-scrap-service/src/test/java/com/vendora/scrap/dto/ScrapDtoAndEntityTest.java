package com.vendora.scrap.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.vendora.scrap.entity.QuantityUnit;
import com.vendora.scrap.entity.ScrapMaterialType;
import com.vendora.scrap.entity.ScrapRequest;
import com.vendora.scrap.entity.ScrapStatus;

/**
 * ============================================================================
 * SCRAP DTO & ENTITY TEST SUITE
 * ============================================================================
 * 
 * Verifies Scrap domain entities, request/response DTOs, lifecycle callbacks
 * (@PrePersist, @PreUpdate), and domain Enums.
 * ============================================================================
 */
class ScrapDtoAndEntityTest {

    @Test
    @DisplayName("ScrapRequest entity, DTOs, and lifecycle callback tests")
    void testScrapRequestEntityAndDtos() {
        LocalDateTime pickupTime = LocalDateTime.now().plusDays(2);
        LocalDateTime now = LocalDateTime.now();

        // 1. Verify Entity getters, setters, and state
        ScrapRequest req = new ScrapRequest();
        req.setId(1L);
        req.setUserId(10L);
        req.setMaterialType(ScrapMaterialType.METAL);
        req.setDescription("Old metal pipes");
        req.setEstimatedQuantity(BigDecimal.valueOf(20.5));
        req.setQuantityUnit(QuantityUnit.KG);
        req.setPickupLocation("Hostel Block A");
        req.setPreferredPickupTime(pickupTime);
        req.setStatus(ScrapStatus.PENDING);
        req.setAssignedStaffId(5L);
        req.setCreatedAt(now);
        req.setUpdatedAt(now);

        assertEquals(1L, req.getId());
        assertEquals(10L, req.getUserId());
        assertEquals(ScrapMaterialType.METAL, req.getMaterialType());
        assertEquals("Old metal pipes", req.getDescription());
        assertEquals(BigDecimal.valueOf(20.5), req.getEstimatedQuantity());
        assertEquals(QuantityUnit.KG, req.getQuantityUnit());
        assertEquals("Hostel Block A", req.getPickupLocation());
        assertEquals(pickupTime, req.getPreferredPickupTime());
        assertEquals(ScrapStatus.PENDING, req.getStatus());
        assertEquals(5L, req.getAssignedStaffId());
        assertEquals(now, req.getCreatedAt());
        assertEquals(now, req.getUpdatedAt());

        // 2. Test JPA lifecycle callback @PrePersist with null status (defaults to PENDING)
        ScrapRequest freshReq = new ScrapRequest();
        freshReq.onCreate();
        assertEquals(ScrapStatus.PENDING, freshReq.getStatus());
        assertNotNull(freshReq.getCreatedAt());
        assertNotNull(freshReq.getUpdatedAt());

        // 2b. Test @PrePersist when status is already pre-set (covers false branch)
        ScrapRequest presetReq = new ScrapRequest();
        presetReq.setStatus(ScrapStatus.ASSIGNED);
        presetReq.onCreate();
        assertEquals(ScrapStatus.ASSIGNED, presetReq.getStatus());

        // 3. Test JPA lifecycle callback @PreUpdate
        freshReq.onUpdate();
        assertNotNull(freshReq.getUpdatedAt());

        // 4. Test ScrapRequestDto
        ScrapRequestDto dto = new ScrapRequestDto();
        dto.setUserId(10L);
        dto.setMaterialType(ScrapMaterialType.METAL);
        dto.setDescription("Old metal pipes");
        dto.setEstimatedQuantity(BigDecimal.valueOf(20.5));
        dto.setQuantityUnit(QuantityUnit.KG);
        dto.setPickupLocation("Hostel Block A");
        dto.setPreferredPickupTime(pickupTime);

        assertEquals(10L, dto.getUserId());
        assertEquals(ScrapMaterialType.METAL, dto.getMaterialType());
        assertEquals("Old metal pipes", dto.getDescription());
        assertEquals(BigDecimal.valueOf(20.5), dto.getEstimatedQuantity());
        assertEquals(QuantityUnit.KG, dto.getQuantityUnit());
        assertEquals("Hostel Block A", dto.getPickupLocation());
        assertEquals(pickupTime, dto.getPreferredPickupTime());

        // 5. Test ScrapResponseDto
        ScrapResponseDto resp = new ScrapResponseDto();
        resp.setId(1L);
        resp.setUserId(10L);
        resp.setMaterialType(ScrapMaterialType.METAL);
        resp.setDescription("Old metal pipes");
        resp.setEstimatedQuantity(BigDecimal.valueOf(20.5));
        resp.setQuantityUnit(QuantityUnit.KG);
        resp.setPickupLocation("Hostel Block A");
        resp.setPreferredPickupTime(pickupTime);
        resp.setStatus(ScrapStatus.PENDING);
        resp.setAssignedStaffId(5L);
        resp.setCreatedAt(now);
        resp.setUpdatedAt(now);

        assertEquals(1L, resp.getId());
        assertEquals(10L, resp.getUserId());
        assertEquals(ScrapMaterialType.METAL, resp.getMaterialType());
        assertEquals("Old metal pipes", resp.getDescription());
        assertEquals(BigDecimal.valueOf(20.5), resp.getEstimatedQuantity());
        assertEquals(QuantityUnit.KG, resp.getQuantityUnit());
        assertEquals("Hostel Block A", resp.getPickupLocation());
        assertEquals(pickupTime, resp.getPreferredPickupTime());
        assertEquals(ScrapStatus.PENDING, resp.getStatus());
        assertEquals(5L, resp.getAssignedStaffId());
        assertEquals(now, resp.getCreatedAt());
        assertEquals(now, resp.getUpdatedAt());

        // 6. Test ScrapAssignmentDto
        ScrapAssignmentDto assign1 = new ScrapAssignmentDto();
        assign1.setAssignedStaffId(50L);
        assertEquals(50L, assign1.getAssignedStaffId());

        ScrapAssignmentDto assign2 = new ScrapAssignmentDto(75L);
        assertEquals(75L, assign2.getAssignedStaffId());
    }

    @Test
    @DisplayName("Verify all enum values for ScrapMaterialType, QuantityUnit, and ScrapStatus")
    void testEnums() {
        assertEquals(9, ScrapMaterialType.values().length);
        assertEquals(ScrapMaterialType.PAPER, ScrapMaterialType.valueOf("PAPER"));
        assertEquals(ScrapMaterialType.PLASTIC, ScrapMaterialType.valueOf("PLASTIC"));
        assertEquals(ScrapMaterialType.METAL, ScrapMaterialType.valueOf("METAL"));
        assertEquals(ScrapMaterialType.E_WASTE, ScrapMaterialType.valueOf("E_WASTE"));
        assertEquals(ScrapMaterialType.CARDBOARD, ScrapMaterialType.valueOf("CARDBOARD"));
        assertEquals(ScrapMaterialType.GLASS, ScrapMaterialType.valueOf("GLASS"));
        assertEquals(ScrapMaterialType.CLOTH, ScrapMaterialType.valueOf("CLOTH"));
        assertEquals(ScrapMaterialType.MIXED, ScrapMaterialType.valueOf("MIXED"));
        assertEquals(ScrapMaterialType.OTHER, ScrapMaterialType.valueOf("OTHER"));

        assertEquals(4, QuantityUnit.values().length);
        assertEquals(QuantityUnit.KG, QuantityUnit.valueOf("KG"));
        assertEquals(QuantityUnit.PIECES, QuantityUnit.valueOf("PIECES"));
        assertEquals(QuantityUnit.BAGS, QuantityUnit.valueOf("BAGS"));
        assertEquals(QuantityUnit.BOXES, QuantityUnit.valueOf("BOXES"));

        assertEquals(6, ScrapStatus.values().length);
        assertEquals(ScrapStatus.PENDING, ScrapStatus.valueOf("PENDING"));
        assertEquals(ScrapStatus.ASSIGNED, ScrapStatus.valueOf("ASSIGNED"));
        assertEquals(ScrapStatus.PICKUP_IN_PROGRESS, ScrapStatus.valueOf("PICKUP_IN_PROGRESS"));
        assertEquals(ScrapStatus.COLLECTED, ScrapStatus.valueOf("COLLECTED"));
        assertEquals(ScrapStatus.CLOSED, ScrapStatus.valueOf("CLOSED"));
        assertEquals(ScrapStatus.CANCELLED, ScrapStatus.valueOf("CANCELLED"));
    }
}
