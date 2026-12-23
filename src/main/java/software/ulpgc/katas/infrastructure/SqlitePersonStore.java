package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlitePersonStore implements PersonStore {

    private final String dbPath;

    public SqlitePersonStore(String dbPath) {
        this.dbPath = dbPath;
    }

    @Override
    public List<Person> people() {
        if (!new File(dbPath).isFile()) {
            throw new IllegalStateException(
                    "No se encuentra la base de datos: " + dbPath
            );
        }

        List<Person> result = new ArrayList<>();
        String sql = "SELECT ID, NAME, BIRTHDAY FROM NAMES";

        try (Connection connection =
                     DriverManager.getConnection("jdbc:sqlite:" + dbPath);
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                result.add(new Person(
                        rs.getInt("ID"),
                        rs.getString("NAME"),
                        rs.getObject("BIRTHDAY", Integer.class)
                ));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error al consultar SQLite: " + e.getMessage(), e
            );
        }

        return result;
    }
}