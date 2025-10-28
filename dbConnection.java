/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkg00p.assignmeent.server;

/**
 *
 * @author WH-COMPUTERS
 */
import java.sql.*;

public class dbConnection {
    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/dairy_cooperatives";
        String user = "root";
        String pass = "";
        return DriverManager.getConnection(url, user, pass);
    }
}


