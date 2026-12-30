package com.hcl.shipping;

public interface ShippingStrategy {
    int feeInRupees(Shipment shipment);
}
