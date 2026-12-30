package com.hcl.shipping;

public class WeightBasedRate implements ShippingStrategy {
    @Override
    public int feeInRupees(Shipment shipment) {
        return 30 * Math.ceilDiv(shipment.grams(), 1000);
    }
}
