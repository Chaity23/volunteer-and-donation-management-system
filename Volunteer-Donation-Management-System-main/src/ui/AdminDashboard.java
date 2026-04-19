package ui;

import db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard {

    private JFrame f;
    private JTable usersTable, donationsTable;
    private DefaultTableModel usersModel, donationsModel;

    public AdminDashboard() {

        f = new JFrame("Admin Dashboard");
        f.setSize(700, 500);
        f.setLayout(new BorderLayout());
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();

        // ================= USERS =================
        usersModel = new DefaultTableModel(
                new String[]{"ID","Name","Email","Role","Donations"},0);

        usersTable = new JTable(usersModel);
        loadUsers();

        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        // ================= DONATIONS =================
        donationsModel = new DefaultTableModel(
                new String[]{"ID","User","Type","Amount","Blood Group"},0);

        donationsTable = new JTable(donationsModel);
        loadDonations();

        JPanel donationPanel = new JPanel(new BorderLayout());
        donationPanel.add(new JScrollPane(donationsTable), BorderLayout.CENTER);

        tabs.add("Users", userPanel);
        tabs.add("Donations", donationPanel);

        f.add(tabs, BorderLayout.CENTER);
        f.setVisible(true);
    }

    // ================= LOAD USERS =================
    public void loadUsers() {

        usersModel.setRowCount(0);

        String query =
                "SELECT u.id, u.name, u.email, u.user_type, " +
                "(SELECT COUNT(*) FROM donations d WHERE d.user_name = u.name) AS donation_count " +
                "FROM users u";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                usersModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("user_type"),
                        rs.getInt("donation_count")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDonations() {

        donationsModel.setRowCount(0);

        String query = "SELECT * FROM donations";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {

                donationsModel.addRow(new Object[]{
                        rs.getInt("donation_id"),
                        rs.getString("user_name"),
                        rs.getString("donation_type"),
                        rs.getDouble("amount"),
                        rs.getString("blood_group")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}