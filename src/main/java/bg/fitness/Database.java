package bg.fitness;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Слой за връзка с MS SQL Server и изпълнение на CRUD заявки. */
public class Database {
    private final String host;
    private final String port;
    private final String databaseName;
    private final String username;
    private final String password;

    public Database() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
            }
        }

        host = setting("SQLSERVER_HOST", properties, "host", "localhost");
        port = setting("SQLSERVER_PORT", properties, "port", "1433");
        databaseName = setting("SQLSERVER_DB", properties, "database", "FitnessDB");
        username = setting("SQLSERVER_USER", properties, "user", "sa");
        password = setting("SQLSERVER_PASSWORD", properties, "password", "");
    }

    private static String setting(String environmentName, Properties properties,
                                  String propertyName, String defaultValue) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }
        String propertyValue = properties.getProperty(propertyName);
        return propertyValue == null || propertyValue.isBlank()
                ? defaultValue : propertyValue.trim();
    }

    private Connection connect() throws SQLException {
        String url = "jdbc:sqlserver://" + host + ":" + port
                + ";databaseName=" + databaseName
                + ";encrypt=true;trustServerCertificate=true;loginTimeout=10;";
        return DriverManager.getConnection(url, username, password);
    }

    public void testConnection() throws SQLException {
        try (Connection connection = connect()) {
            if (!connection.isValid(5)) {
                throw new SQLException("Връзката към базата данни не е валидна.");
            }
        }
    }

    public List<Client> getAllClients() throws SQLException {
        String sql = "SELECT ClientId, FirstName, LastName, Phone, Email, MembershipType, "
                   + "StartDate, EndDate, Fee FROM dbo.FitnessClients ORDER BY ClientId DESC";
        List<Client> clients = new ArrayList<>();

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                clients.add(new Client(
                        result.getInt("ClientId"),
                        result.getString("FirstName"),
                        result.getString("LastName"),
                        result.getString("Phone"),
                        result.getString("Email"),
                        result.getString("MembershipType"),
                        result.getDate("StartDate").toLocalDate(),
                        result.getDate("EndDate").toLocalDate(),
                        result.getBigDecimal("Fee")
                ));
            }
        }
        return clients;
    }

    public void addClient(Client client) throws SQLException {
        String sql = "INSERT INTO dbo.FitnessClients "
                + "(FirstName, LastName, Phone, Email, MembershipType, StartDate, EndDate, Fee) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatement(statement, client, false);
            statement.executeUpdate();
        }
    }

    public void updateClient(Client client) throws SQLException {
        String sql = "UPDATE dbo.FitnessClients SET FirstName=?, LastName=?, Phone=?, Email=?, "
                + "MembershipType=?, StartDate=?, EndDate=?, Fee=? WHERE ClientId=?";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatement(statement, client, true);
            statement.executeUpdate();
        }
    }

    private static void fillStatement(PreparedStatement statement, Client client,
                                      boolean includeId) throws SQLException {
        statement.setString(1, client.getFirstName());
        statement.setString(2, client.getLastName());
        statement.setString(3, emptyToNull(client.getPhone()));
        statement.setString(4, emptyToNull(client.getEmail()));
        statement.setString(5, client.getMembershipType());
        statement.setDate(6, Date.valueOf(client.getStartDate()));
        statement.setDate(7, Date.valueOf(client.getEndDate()));
        statement.setBigDecimal(8, client.getFee());
        if (includeId) {
            statement.setInt(9, client.getId());
        }
    }

    private static String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public void deleteClient(int id) throws SQLException {
        String sql = "DELETE FROM dbo.FitnessClients WHERE ClientId=?";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
