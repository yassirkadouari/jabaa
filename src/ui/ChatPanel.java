package ui;

import db.ChatDAO;
import models.Message;
import models.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

public class ChatPanel extends JPanel {
    private User currentUser;
    private User otherUser; // The person we are chatting with
    private ChatDAO chatDAO;

    private JTextArea chatArea;
    private JTextField inputField;
    private Timer refreshTimer;

    public ChatPanel(User currentUser, User otherUser) {
        this.currentUser = currentUser;
        this.otherUser = otherUser;
        this.chatDAO = new ChatDAO();

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(StyleHelper.BG_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(otherUser.getFullName());
        title.setFont(StyleHelper.SUBHEADER_FONT);
        title.setForeground(StyleHelper.TEXT_COLOR);
        headerPanel.add(title, BorderLayout.WEST);

        JLabel roleLabel = new JLabel(otherUser.getRole());
        roleLabel.setFont(StyleHelper.NORMAL_FONT);
        roleLabel.setForeground(new Color(100, 100, 100)); // Darker gray for light theme
        headerPanel.add(roleLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Chat Area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(StyleHelper.NORMAL_FONT);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        // Input Area
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        inputField = new JTextField();
        inputField.setFont(StyleHelper.NORMAL_FONT);
        inputField.setPreferredSize(new Dimension(0, 40));

        JButton sendButton = new JButton("Send");
        StyleHelper.applymodernStyle(sendButton);

        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(this::sendMessage);
        inputField.addActionListener(this::sendMessage); // Allow Enter key

        // Initial Load
        refreshMessages();

        // Auto-refresh every 2 seconds
        refreshTimer = new Timer(2000, e -> refreshMessages());
        refreshTimer.start();
    }

    private void sendMessage(ActionEvent e) {
        String content = inputField.getText().trim();
        if (!content.isEmpty()) {
            chatDAO.sendMessage(currentUser.getId(), otherUser.getId(), content);
            inputField.setText("");
            refreshMessages();
        }
    }

    private void refreshMessages() {
        if (currentUser == null || otherUser == null)
            return;

        List<Message> messages = chatDAO.getConversation(currentUser.getId(), otherUser.getId());
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        for (Message msg : messages) {
            String sender = msg.getSenderId() == currentUser.getId() ? "Me" : msg.getSenderName();
            String time = sdf.format(msg.getTimestamp());
            sb.append("[").append(time).append("] ").append(sender).append(": ").append(msg.getContent()).append("\n");
        }

       
        String currentText = chatArea.getText();
        if (!currentText.equals(sb.toString())) {
            chatArea.setText(sb.toString());
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        }
    }

    public void stopTimer() {
        if (refreshTimer != null)
            refreshTimer.stop();
    }
}
