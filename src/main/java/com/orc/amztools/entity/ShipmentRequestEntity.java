package com.orc.amztools.entity;

import lombok.Data;

@Data
public class ShipmentRequestEntity {
    private String amzOrderId;
    private String[] amzOrderItemIds;
    private String trackingNumber;
}
