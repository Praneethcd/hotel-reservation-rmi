package client;

import common.ReservationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Map;
import java.util.TreeMap;

/**
 * Simple Swing frontend for the Java RMI hotel reservation system.
 *
 * This class is only a client. The room data still lives on the RMI server.
 * When a button is clicked, the GUI calls a method on the ReservationService
 * stub, and RMI forwards that call across the client-server boundary.
 */
public class HotelClientGUI extends JFrame {
    private static final String HOST = "localhost";
    private static final int DEFAULT_PORT = 1099;
    private static final String SERVICE_NAME = "HotelReservationService";

    private final ReservationService service;
    private final JTextField roomNumberField;
    private final JTextField customerNameField;
    private final JTextArea resultArea;

    public HotelClientGUI(ReservationService service) {
        this.service = service;

        roomNumberField = new JTextField(12);
        customerNameField = new JTextField(12);
        resultArea = new JTextArea(14, 40);

        buildWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ReservationService service = connectToService();
                HotelClientGUI gui = new HotelClientGUI(service);
                gui.setVisible(true);
            } catch (NotBoundException e) {
                showStartupError("Service is not registered. Start ReservationServer first.");
            } catch (RemoteException e) {
                showStartupError("Could not connect to the RMI server: " + e.getMessage());
            }
        });
    }

    private void buildWindow() {
        setTitle("Hotel Reservation RMI Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));

        addInputRow(inputPanel, "Room Number:", roomNumberField, 0);
        addInputRow(inputPanel, "Customer Name:", customerNameField, 1);

        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 12));

        JButton availabilityButton = new JButton("Check Availability");
        JButton bookButton = new JButton("Book Room");
        JButton cancelButton = new JButton("Cancel Booking");
        JButton bookingsButton = new JButton("View Bookings");

        addButton(buttonPanel, availabilityButton, 0, 0);
        addButton(buttonPanel, bookButton, 1, 0);
        addButton(buttonPanel, cancelButton, 0, 1);
        addButton(buttonPanel, bookingsButton, 1, 1);

        /*
         * These listeners are the GUI side of the client-server interaction.
         * The Swing client collects input, then calls the remote service stub.
         * The server performs synchronized updates and sends the result back.
         */
        availabilityButton.addActionListener(e -> checkAvailability());
        bookButton.addActionListener(e -> bookRoom());
        cancelButton.addActionListener(e -> cancelBooking());
        bookingsButton.addActionListener(e -> viewBookings());

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Results"));

        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void addInputRow(JPanel panel, String label, JTextField field, int row) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(4, 4, 4, 8);
        panel.add(new JLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.insets = new Insets(4, 4, 4, 4);
        panel.add(field, fieldConstraints);
    }

    private void addButton(JPanel panel, JButton button, int column, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        constraints.insets = new Insets(4, 4, 4, 4);
        panel.add(button, constraints);
    }

    private void checkAvailability() {
        try {
            Map<Integer, String> availability = new TreeMap<>(service.checkAvailability());
            StringBuilder output = new StringBuilder("Room Availability:\n");

            for (Map.Entry<Integer, String> entry : availability.entrySet()) {
                output.append("Room ")
                        .append(entry.getKey())
                        .append(": ")
                        .append(entry.getValue())
                        .append("\n");
            }

            showResult(output.toString());
        } catch (RemoteException e) {
            showResult("Remote call failed: " + e.getMessage());
        }
    }

    private void bookRoom() {
        Integer roomNumber = readRoomNumber();
        if (roomNumber == null) {
            return;
        }

        String customerName = customerNameField.getText().trim();
        if (customerName.isEmpty()) {
            showResult("Customer name is required.");
            return;
        }

        try {
            String result = service.bookRoom(customerName, roomNumber);
            showResult(result);
        } catch (RemoteException e) {
            showResult("Remote call failed: " + e.getMessage());
        }
    }

    private void cancelBooking() {
        Integer roomNumber = readRoomNumber();
        if (roomNumber == null) {
            return;
        }

        try {
            boolean cancelled = service.cancelBooking(roomNumber);
            if (cancelled) {
                showResult("Booking cancelled successfully.");
            } else {
                showResult("No booking found for that room.");
            }
        } catch (RemoteException e) {
            showResult("Remote call failed: " + e.getMessage());
        }
    }

    private void viewBookings() {
        try {
            Map<Integer, String> bookings = new TreeMap<>(service.viewBookings());
            if (bookings.isEmpty()) {
                showResult("No bookings yet.");
                return;
            }

            StringBuilder output = new StringBuilder("Current Bookings:\n");
            for (Map.Entry<Integer, String> entry : bookings.entrySet()) {
                output.append("Room ")
                        .append(entry.getKey())
                        .append(": ")
                        .append(entry.getValue())
                        .append("\n");
            }

            showResult(output.toString());
        } catch (RemoteException e) {
            showResult("Remote call failed: " + e.getMessage());
        }
    }

    private Integer readRoomNumber() {
        String input = roomNumberField.getText().trim();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            showResult("Invalid room number. Please enter 101, 102, 103, 104, or 105.");
            return null;
        }
    }

    private void showResult(String message) {
        resultArea.setText(message);
    }

    private static ReservationService connectToService() throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry(HOST, getRegistryPort());
        return (ReservationService) registry.lookup(SERVICE_NAME);
    }

    private static int getRegistryPort() {
        String configuredPort = System.getProperty("rmi.port");
        if (configuredPort == null || configuredPort.trim().isEmpty()) {
            return DEFAULT_PORT;
        }

        try {
            return Integer.parseInt(configuredPort.trim());
        } catch (NumberFormatException e) {
            System.err.println("Invalid rmi.port value. Using default port " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }

    private static void showStartupError(String message) {
        JOptionPane.showMessageDialog(null, message, "RMI Connection Error", JOptionPane.ERROR_MESSAGE);
    }
}
