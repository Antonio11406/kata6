package software.ulpgc.katas;

import java.sql.*;

public class MainSQLite {
    static void main() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:db/sqlite/people.db");
        connection.setAutoCommit(false);
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery("SELECT * FROM NAMES");
        while (resultSet.next()) {
            System.out.println(resultSet.getInt(1));
            System.out.println(resultSet.getString(2));
            System.out.println(resultSet.getInt(3));
            System.out.println();
        }
        resultSet.close();


        PreparedStatement pstatement = createPreparedStatementFor(connection);
        connection.commit();
        statement.close();




        connection.close();
    }

    private static PreparedStatement createPreparedStatementFor(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement("INSERT INTO NAMES (name, BIRTHDAY) VALUES (?, ?)");
        statement.setString(1, "mario");
        statement.setInt(2, 209403);
        return statement;
    }

    private static Statement createSimpleStatementFor(Connection connection) throws SQLException {
        Statement statement = connection.createStatement();
        statement.execute("INSERT INTO NAMES (name, BIRTHDAY) VALUES (\"carlos\", 50030)");
        return statement;
    }
}
