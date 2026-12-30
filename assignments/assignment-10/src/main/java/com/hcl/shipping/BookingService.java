package com.hcl.shipping;

public class BookingService {
    private final ShippingStrategy pricing;
    private final ShipmentRepository repository;
    private final ConfirmationEmail confirmation;

    public BookingService(ShippingStrategy pricing, ShipmentRepository repository,
                          ConfirmationEmail confirmation) {
        this.pricing = pricing;
        this.repository = repository;
        this.confirmation = confirmation;
    }

    public int book(String email, int grams) {
        Shipment shipment = new Shipment(email, grams);
        int fee = pricing.feeInRupees(shipment);
        repository.save(shipment, fee);
        confirmation.send(shipment.email(), fee);
        return fee;
    }
}
