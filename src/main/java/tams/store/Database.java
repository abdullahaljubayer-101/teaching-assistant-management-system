package tams.store;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import tams.Env;

// Uses a small H2 database in the data folder. With MYSQL_URL in the .env file it uses MySQL instead.
public class Database {

    private static final String H2_URL = "jdbc:h2:./data/tams;MODE=MySQL;DB_CLOSE_DELAY=-1";

    static Connection connect() throws SQLException {
        String mysqlUrl = Env.get("MYSQL_URL", null);

        if (mysqlUrl == null)
            return DriverManager.getConnection(H2_URL);

        return DriverManager.getConnection(mysqlUrl, Env.get("MYSQL_USERNAME", "root"), Env.get("MYSQL_PASSWORD", ""));
    }

    // Creates the tables, and adds sample data the first time.
    public static void prepare() throws SQLException {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            for (String sql : readSchema().split(";"))
                if (!sql.isBlank())
                    statement.execute(sql);

            try (ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM accounts")) {
                result.next();

                if (result.getInt(1) == 0)
                    SampleData.add();
            }
        }
    }

    private static String readSchema() {
        try (InputStream file = Database.class.getResourceAsStream("/tams/schema.sql")) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
