package com.orc.amztools;

import java.util.List;

public class ParamGetOrders {
    List<String> marketplaceIds;
    String createdAfter;
    String createdBefore;
    String lastUpdatedAfter;
    String lastUpdatedBefore;
    List<String> orderStatuses;
    List<String> fulfillmentChannels;
    List<String> paymentMethods;
    String buyerEmail;
    String sellerOrderId;
    Integer maxResultsPerPage;
    List<String> easyShipShipmentStatuses;
    String nextToken;
    List<String> amazonOrderIds;
    String actualFulfillmentSupplySourceId;
    Boolean isISPU;
    String storeChainStoreId;
}
