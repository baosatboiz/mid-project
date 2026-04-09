package com.example.inventoryservice.dto.response;

import com.example.inventoryservice.model.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResultDto {
    private UUID reservationId;
    private String orderId;
    private ReservationStatus status;
    private List<ReservationItemDto> items;
    private String note;
    private String releaseReason;
    private LocalDateTime reservedAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime releasedAt;
    private LocalDateTime updatedAt;
}
