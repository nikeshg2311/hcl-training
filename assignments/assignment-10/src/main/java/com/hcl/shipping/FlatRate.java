package com.hcl.shipping;

public class FlatRate implements ShippingStrategy {
    @Override
    public int feeInRupees(Shipment shipment) {
        return 50;
    }
}
