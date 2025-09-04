package com.wcs.ptlapp.main.palletcartonweighting;

import com.google.gson.annotations.SerializedName;

public class PalletCartonWeightingLabelPrint {

    @SerializedName("CartonWeight")
    public double cartonWeight;
    @SerializedName("PalletNumber")
    public int palletNumber;
    @SerializedName("PalletCartonNumber")
    public int palletCartonNumber;
    @SerializedName("ProductNumber")
    public String productNumber;
    @SerializedName("ProductName")
    public String productName;
    @SerializedName("CustomerName")
    public String customerName;
    @SerializedName("ProductionDate")
    public String productionDate;
    @SerializedName("UseByDate")
    public String useByDate;
    @SerializedName("Origin")
    public String origin;
    @SerializedName("CustomerInvoiceAddress")
    public String customerInvoiceAddress;
    @SerializedName("Phone1")
    public String phone1;
    @SerializedName("CustomerInvoiceTaxCode")
    public String customerInvoiceTaxCode;
    @SerializedName("TemperatureRequire")
    public String temperatureRequire;
    @SerializedName("UserManual")
    public String userManual;
    @SerializedName("Reference")
    public String reference;

}
