package com.example.siamch.infrastructure.bootstrap;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DataSource ds;

    public DataSeeder(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection c = ds.getConnection()) {
            // stations
            try (PreparedStatement ps = c.prepareStatement(
                    "insert into stations(id,name,location) values ('S1','Estacion 1','Ruminahui') on conflict (id) do nothing")) {
                ps.executeUpdate();
            }
            // sensors
            try (PreparedStatement ps = c.prepareStatement(
                    "insert into sensors(id,station_id,type,unit) values ('S1-PH','S1','PH','pH') on conflict (id) do nothing")) {
                ps.executeUpdate();
            }
        }
    }
}
