package com.koerber.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryUpdateResponse {

    private Long productId;
    private String productName;
    private Integer quantityReserved;
    private List<Long> reservedFromBatchIds;
    private String message;
}
