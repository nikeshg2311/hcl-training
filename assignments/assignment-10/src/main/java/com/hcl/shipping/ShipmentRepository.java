package com.hcl.shipping;

public interface ShipmentRepository {
    void save(Shipment shipment, int feeInRupees);
}
