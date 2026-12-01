package datasource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database {

    private Connection connection;

    public Database(String fileName) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + fileName);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
    }

    public void createSchema(String schemaFile) throws IOException {
        String sql = new String(Files.readAllBytes(Paths.get(schemaFile)), StandardCharsets.UTF_8);
        for (String statement : sql.split(";")) {
            if (!statement.isBlank()) {
                update(statement);
            }
        }
    }

    public void update(String sql, Object... values) {
        try (PreparedStatement statement = prepare(sql, values)) {
            statement.execute();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    public List<Map<String, String>> query(String sql, Object... values) {
        List<Map<String, String>> rows = new ArrayList<>();
        try (PreparedStatement statement = prepare(sql, values);
             ResultSet result = statement.executeQuery()) {
            ResultSetMetaData columns = result.getMetaData();
            while (result.next()) {
                Map<String, String> row = new HashMap<>();
                for (int i = 1; i <= columns.getColumnCount(); i++) {
                    row.put(columns.getColumnName(i), result.getString(i));
                }
                rows.add(row);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
        return rows;
    }

    /** Upgrades a database created by an older version of the program. */
    public void addColumnIfMissing(String table, String column, String definition) {
        for (Map<String, String> row : query("PRAGMA table_info(" + table + ")")) {
            if (column.equalsIgnoreCase(row.get("name"))) {
                return;
            }
        }
        update("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
    }

    public void close() throws SQLException {
        connection.close();
    }

    private PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null) {
                statement.setNull(i + 1, Types.NULL);
            } else {
                statement.setObject(i + 1, values[i]);
            }
        }
        return statement;
    }
}
