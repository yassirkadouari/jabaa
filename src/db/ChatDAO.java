package db;

import models.Message;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChatDAO {

    public void sendMessage(int senderId, int receiverId, String content) {
        String sql = "INSERT INTO messages(sender_id, receiver_id, content) VALUES(?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, senderId);
            pstmt.setInt(2, receiverId);
            pstmt.setString(3, content);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Message> getConversation(int user1Id, int user2Id) {
        List<Message> messages = new ArrayList<>();
        String sql = "SELECT m.*, u.full_name as sender_name FROM messages m " +
                "JOIN users u ON m.sender_id = u.id " +
                "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
                "ORDER BY timestamp ASC";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, user1Id);
            pstmt.setInt(2, user2Id);
            pstmt.setInt(3, user2Id);
            pstmt.setInt(4, user1Id);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Message msg = new Message(
                        rs.getInt("id"),
                        rs.getInt("sender_id"),
                        rs.getInt("receiver_id"),
                        rs.getString("content"),
                        rs.getTimestamp("timestamp"));
                msg.setSenderName(rs.getString("sender_name"));
                messages.add(msg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }
}
