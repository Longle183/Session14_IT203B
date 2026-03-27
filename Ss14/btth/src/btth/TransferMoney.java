package btth;

import java.sql.*;

public class TransferMoney {
    public static void main(String[] args) {
        String senderId = "AC01";
        String receiverId = "AC02";
        double amount = 500.0;

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("Ket noi that bai");
                return;
            }
            
            String checkQuery = "SELECT balance FROM Account WHERE id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, senderId);
            ResultSet rs = checkStmt.executeQuery();
            if (!rs.next()) {
                System.out.println("Khong tim thay tai khoan nguoi gui");
                rs.close();
                checkStmt.close();
                return;
            }
            double balance = rs.getDouble("balance");
            if (balance < amount) {
                System.out.println("So du khong du ");
                rs.close();
                checkStmt.close();
                return;
            }
            rs.close();
            checkStmt.close();

            conn.setAutoCommit(false);

            CallableStatement cs1 = conn.prepareCall("{call sp_UpdateBalance(?, ?)}");
            cs1.setString(1, senderId);
            cs1.setDouble(2, -amount);
            cs1.execute();
            cs1.close();
            CallableStatement cs2 = conn.prepareCall("{call sp_UpdateBalance(?, ?)}");
            cs2.setString(1, receiverId);
            cs2.setDouble(2, amount);
            cs2.execute();
            cs2.close();

            conn.commit();
            System.out.println("Chuyen tien thanh cong");
            String query = "SELECT id, balance FROM Account WHERE id IN (?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, senderId);
            ps.setString(2, receiverId);
            rs = ps.executeQuery();
            System.out.println("Số dư tài khoản cuối cùng:");
            while (rs.next()) {
                System.out.println("ID: " + rs.getString("id") + ", Balance: " + rs.getDouble("balance"));
            }
            rs.close();
            ps.close();

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println(" Loi giao dich, da rollback");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
