
package com.mycompany.multiclienttcpchat;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class ChatClientGUI extends JFrame {

    private JTextField hostField;
    private JTextField portField;
    private JTextField usernameField;
    private JTextField messageField;

    private JTextArea chatArea;
    private JTextArea usersArea;

    private JButton connectButton;
    private JButton disconnectButton;
    private JButton sendButton;

    private ChatClientConnection connection;

    public ChatClientGUI() {

        setTitle("Multi-Client TCP Chat");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();

        setVisible(true);
    }

    private void createInterface() {

        setLayout(new BorderLayout(10, 10));

        // Top connection panel
        JPanel connectionPanel = new JPanel(new GridLayout(2, 4, 5, 5));

        hostField = new JTextField("localhost");
        portField = new JTextField("5000");
        usernameField = new JTextField();

        connectButton = new JButton("Connect");
        disconnectButton = new JButton("Disconnect");

        connectionPanel.add(new JLabel("Server Host:"));
        connectionPanel.add(hostField);
        connectionPanel.add(new JLabel("Port:"));
        connectionPanel.add(portField);

        connectionPanel.add(new JLabel("Username:"));
        connectionPanel.add(usernameField);
        connectionPanel.add(connectButton);
        connectionPanel.add(disconnectButton);

        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);

        JScrollPane chatScroll = new JScrollPane(chatArea);

        // Online users area
        usersArea = new JTextArea();
        usersArea.setEditable(false);

        JScrollPane usersScroll = new JScrollPane(usersArea);
        usersScroll.setPreferredSize(new Dimension(150, 0));

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(chatScroll, BorderLayout.CENTER);
        centerPanel.add(usersScroll, BorderLayout.EAST);

        // Bottom message panel
        JPanel messagePanel = new JPanel(new BorderLayout(5, 5));

        messageField = new JTextField();
        sendButton = new JButton("Send");

        messagePanel.add(messageField, BorderLayout.CENTER);
        messagePanel.add(sendButton, BorderLayout.EAST);

        add(connectionPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(messagePanel, BorderLayout.SOUTH);

        disconnectButton.setEnabled(false);
        sendButton.setEnabled(false);

        connectButton.addActionListener(e -> connectToServer());

        disconnectButton.addActionListener(e -> disconnectFromServer());

        sendButton.addActionListener(e -> sendMessage());

        messageField.addActionListener(e -> sendMessage());
    }

    private void connectToServer() {

        String host = hostField.getText().trim();
        String username = usernameField.getText().trim();

        int port;

        try {
            port = Integer.parseInt(portField.getText().trim());

            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this, "Enter a valid port (1-65535)."
            );
            return;
        }

        if (!username.matches("[A-Za-z0-9_]{3,20}")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username must contain 3-20 letters, digits or underscores."
            );
            return;
        }

        if (host.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter server host.");
            return;
        }

        connection = new ChatClientConnection();

        connectButton.setEnabled(false);
        chatArea.append("Connecting to server...\n");

        new Thread(() -> {

            try {

                connection.connect(
                        host,
                        port,
                        username,
                        this::handleServerMessage,
                        () -> SwingUtilities.invokeLater(() -> {
                            setDisconnectedState();
                            chatArea.append("Disconnected from server.\n");
                        })
                );

                SwingUtilities.invokeLater(() -> {
                    disconnectButton.setEnabled(true);
                    sendButton.setEnabled(true);
                    chatArea.append("Connection established. Joining chat...\n");
                });

            } catch (IOException e) {

                SwingUtilities.invokeLater(() -> {
                    chatArea.append("Connection failed: " + e.getMessage() + "\n");
                    setDisconnectedState();
                });
            }

        }, "Chat-Connector").start();
    }

    private void handleServerMessage(String message) {

        SwingUtilities.invokeLater(() -> {

            chatArea.append(message + "\n");

            if (message.startsWith("OK JOINED ")) {
                chatArea.append("You have joined the chat successfully.\n");
            }

            if (message.startsWith("ERROR ")) {
                chatArea.append("Server rejected the request.\n");
            }

            if (message.startsWith("USERS ")) {

                usersArea.setText("Online Users\n-------------\n");

                String names = message.substring(6);

                if (!names.isBlank()) {
                    for (String name : names.split(",")) {
                        usersArea.append(name + "\n");
                    }
                }
            }

            if (message.equals("INFO SERVER_SHUTDOWN")) {
                setDisconnectedState();
            }
        });
    }

    private void sendMessage() {

        if (connection == null || !connection.isConnected()) {
            return;
        }

        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        connection.sendCommand("MSG " + message);
        messageField.setText("");
    }

    private void disconnectFromServer() {

        if (connection != null) {
            connection.disconnect();
        }

        setDisconnectedState();
    }

    private void setDisconnectedState() {

        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
        sendButton.setEnabled(false);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(ChatClientGUI::new);
    }
}
