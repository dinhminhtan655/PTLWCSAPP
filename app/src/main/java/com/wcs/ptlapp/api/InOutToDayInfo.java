package com.wcs.ptlapp.api;


import java.util.UUID;

public class InOutToDayInfo {
    private UUID CustomerID;
    private String varDate;
    private String OrderType;

    public InOutToDayInfo(UUID customerID, String varDate, String OrderType) {
        CustomerID = customerID;
        this.varDate = varDate;
        this.OrderType = OrderType;
    }
}
