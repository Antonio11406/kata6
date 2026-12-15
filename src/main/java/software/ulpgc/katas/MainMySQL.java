package software.ulpgc.katas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class MainMySQL {
    static void main() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/people?allowPublicKeyRetrieval=true&useSSL=false", "root", "1234");
        connection.setAutoCommit(false);
        Statement statement = connection.createStatement();
        statement.execute("CREATE TABLE IF NOT EXISTS NAMES (name VARCHAR(100), BIRTHDAY INT)");
        statement.execute("INSERT INTO NAMES (name, BIRTHDAY) VALUES ('carlos', 50030)");
        connection.commit();
        statement.close();
        connection.close();
    }
}
