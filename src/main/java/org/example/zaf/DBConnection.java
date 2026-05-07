package org.example.zaf;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=ZZZ;encrypt=false;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "12345";

    public DBConnection() {
    }

    public static Connection getConnection() {
        Connection connection = null;

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection("jdbc:sqlserver://localhost:1433;databaseName=ZZZ;encrypt=false;trustServerCertificate=true;", "sa", "12345");
            System.out.println("✅ Connected to SQL Server successfully!");
        } catch (ClassNotFoundException var2) {
            System.out.println("⚠️ JDBC Driver not found!");
            var2.printStackTrace();
        } catch (SQLException var3) {
            System.out.println("⚠️ Connection failed!");
            var3.printStackTrace();
        }

        return connection;
    }

    public static void main(String[] args) {
        getConnection();
    }
}
