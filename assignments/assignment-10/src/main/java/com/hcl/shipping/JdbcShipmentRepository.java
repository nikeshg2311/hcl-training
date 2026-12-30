package com.hcl.shipping;

import java.sql.SQLException;
import javax.sql.DataSource;

public class JdbcShipmentRepository implements ShipmentRepository {
    private final DataSource database;

    public JdbcShipmentRepository(DataSource database) {
        this.database = database;
    }

    @Override
    public void save(Shipment shipment, int feeInRupees) {
        String sql = "INSERT INTO shipments (email, grams, fee_rupees) VALUES (?, ?, ?)";
        try (var connection = database.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, shipment.email());
            statement.setInt(2, shipment.grams());
            statement.setInt(3, feeInRupees);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save shipment", ex);
        }
    }
}
