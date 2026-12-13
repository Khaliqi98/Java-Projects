
package com.mycompany.networkclientswing;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class NetworkClientSwing extends JFrame {

    // Connection components
    private JTextField hostField;
    private JTextField portField;
    private JComboBox<String> protocolBox;

    // Message components
    private JTextField messageField;
    private JTextArea logArea;

    // Buttons
    private JButton connectButton;
    private JButton disconnectButton;
    private JButton sendButton;
    private JButton clearButton;

    // Connection status
    private JLabel statusLabel;

    private boolean connected = false;

    // Constructor
    public NetworkClientSwing() {

        setTitle("Java Network Client");
        setSize(750, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();
        updateConnectionStatus();
    }

    // Create GUI
    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Header
        JLabel titleLabel = new JLabel("NETWORK CLIENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));

        statusLabel = new JLabel("● DISCONNECTED");
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(statusLabel, BorderLayout.EAST);

        // Connection Panel
        JPanel connectionPanel =
                new JPanel(new GridBagLayout());

        connectionPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Connection Settings"
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        hostField = new JTextField("localhost", 18);
        portField = new JTextField("8080", 10);

        protocolBox = new JComboBox<>(
                new String[]{"TCP", "UDP"}
        );

        // Host
        gbc.gridx = 0;
        gbc.gridy = 0;
        connectionPanel.add(new JLabel("Host:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        connectionPanel.add(hostField, gbc);

        // Port
        gbc.gridx = 2;
        gbc.weightx = 0;
        connectionPanel.add(new JLabel("Port:"), gbc);

        gbc.gridx = 3;
        connectionPanel.add(portField, gbc);

        // Protocol
        gbc.gridx = 0;
        gbc.gridy = 1;
        connectionPanel.add(new JLabel("Protocol:"), gbc);

        gbc.gridx = 1;
        connectionPanel.add(protocolBox, gbc);

        // Buttons
        connectButton = new JButton("Connect");
        disconnectButton = new JButton("Disconnect");
        sendButton = new JButton("Send");
        clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 8)
        );

        buttonPanel.add(connectButton);
        buttonPanel.add(disconnectButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(clearButton);

        // Message input
        messageField = new JTextField();
        messageField.setToolTipText("Type your message here");

        JPanel messagePanel = new JPanel(new BorderLayout(8, 5));
        messagePanel.setBorder(
                BorderFactory.createTitledBorder("Send Message")
        );

        messagePanel.add(messageField, BorderLayout.CENTER);

        // Log Area
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(logArea);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Message / Activity Log")
        );

        // Center Panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(connectionPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        bottomPanel.add(messagePanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Main Layout
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Event Listeners
        connectButton.addActionListener(e -> connect());

        disconnectButton.addActionListener(e -> disconnect());

        sendButton.addActionListener(e -> sendMessage());

        clearButton.addActionListener(e -> clearLog());

        messageField.addActionListener(e -> sendMessage());
    }

    // Validate host and port
    private boolean validateInput() {

        String host = hostField.getText().trim();
        String portText = portField.getText().trim();

        if (host.isEmpty()) {
            showError("Host cannot be empty.");
            return false;
        }

        // Basic hostname / IPv4 / IPv6 syntax check
        if (!host.matches("[a-zA-Z0-9.-]+")
                && !host.matches("[0-9a-fA-F:]+")) {

            showError("Invalid hostname or IP address.");
            return false;
        }

        if (host.startsWith(".") || host.endsWith(".")) {
            showError("Invalid hostname format.");
            return false;
        }

        int port;

        try {
            port = Integer.parseInt(portText);

        } catch (NumberFormatException e) {

            showError("Port must be a valid number.");
            return false;
        }

        if (port < 1 || port > 65535) {
            showError("Port must be between 1 and 65535.");
            return false;
        }

        return true;
    }

    // Connect
    private void connect() {

        if (connected) {
            addLog("Already connected.");
            return;
        }

        if (!validateInput()) {
            return;
        }

        connected = true;

        addLog("Connecting to "
                + hostField.getText().trim()
                + ":" + portField.getText().trim());

        addLog("Protocol: " + protocolBox.getSelectedItem());

        addLog("Connection established successfully.");

        updateConnectionStatus();
    }

    // Disconnect
    private void disconnect() {

        if (!connected) {
            addLog("Already disconnected.");
            return;
        }

        connected = false;

        addLog("Connection closed.");

        updateConnectionStatus();
    }

    // Send Message
    private void sendMessage() {

        if (!connected) {
            showError("Please connect to a server first.");
            return;
        }

        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            showError("Message cannot be empty.");
            return;
        }

        addLog("You: " + message);

        addLog("Message sent successfully (simulation).");

        messageField.setText("");
    }

    // Clear Log
    private void clearLog() {

        logArea.setText("");

        addLog("Log cleared.");
    }

    // Update connection status
    private void updateConnectionStatus() {

        if (connected) {

            statusLabel.setText("● CONNECTED");
            statusLabel.setForeground(new Color(0, 150, 0));

            connectButton.setEnabled(false);
            disconnectButton.setEnabled(true);
            sendButton.setEnabled(true);

            hostField.setEnabled(false);
            portField.setEnabled(false);
            protocolBox.setEnabled(false);

        } else {

            statusLabel.setText("● DISCONNECTED");
            statusLabel.setForeground(Color.RED);

            connectButton.setEnabled(true);
            disconnectButton.setEnabled(false);
            sendButton.setEnabled(false);

            hostField.setEnabled(true);
            portField.setEnabled(true);
            protocolBox.setEnabled(true);
        }
    }

    // Add message to log
    private void addLog(String message) {

        String time = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")
        );

        logArea.append("[" + time + "] " + message + "\n");

        logArea.setCaretPosition(
                logArea.getDocument().getLength()
        );
    }

    // Show error message
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Input Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            NetworkClientSwing client =
                    new NetworkClientSwing();

            client.setVisible(true);
        });
    }
}
