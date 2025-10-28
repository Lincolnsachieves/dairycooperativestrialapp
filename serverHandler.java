/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkg00p.assignmeent.server;

/**
 *
 * @author WH-COMPUTERS
 */
import java.io.*;
import java.net.*;
import java.sql.*;
import modelSerializable.accounts;

public class serverHandler implements Runnable {
    private Socket socket;

    public serverHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            accounts ac = (accounts) ois.readObject();

            if (ac.action.equals("save")) {
                saveAccounts(ac);
                oos.writeObject("Equipment saved successfully!");
            } else if (ac.action.equals("fetch")) {
                accounts found = findAccounts(ac.getId());
                oos.writeObject(found);
            }

            oos.close();
            ois.close();
            socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveAccounts(accounts ac) throws SQLException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO equipment (id, name, type, condition, status) VALUES (?, ?, ?, ?, ?)"
        );
        ps.setString(1, ac.getId());
        ps.setString(2, ac.getName());
        ps.setString(3, ac.getType());
        ps.setString(4, ac.getCondition());
        ps.setString(5, ac.getStatus());
        ps.executeUpdate();
        conn.close();
    }

    private accounts findAccounts(String id) throws SQLException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement("SELECT * FROM equipment WHERE id = ?");
        ps.setString(1, id);
        ResultSet rs = ps.executeQuery();

        accounts eq = new accounts();
        if (rs.next()) {
            eq.setId(rs.getString("id"));
            eq.setName(rs.getString("name"));
            eq.setType(rs.getString("type"));
            eq.setCondition(rs.getString("condition"));
            eq.setStatus(rs.getString("status"));
        }
        conn.close();
        return eq;
    }
}

