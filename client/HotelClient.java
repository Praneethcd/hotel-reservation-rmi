package client;

import common.ReservationService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

/**
 * Terminal client for the distributed hotel reservation system.
 *
 * The client uses a stub returned by the RMI registry. Calling a method on the
 * stub triggers a network request to the real server object, then returns the
 * server response to this terminal program.
 */
public class HotelClient {
    private static final String HOST = "localhost";
    private static final int DEFAULT_PORT = 1099;
    private static final String SERVICE_NAME = "HotelReservationService";

    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry(HOST, getRegistryPort());
            ReservationService service = (ReservationService) registry.lookup(SERVICE_NAME);

            runMenu(service);
        } catch (NotBoundException e) {
            System.err.println("Service is not registered. Start ReservationServer first.");
        } catch (RemoteException e) {
            System.err.println("Could not connect to the RMI server: " + e.getMessage());
        }
    }

    private static void runMenu(ReservationService service) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("=== Hotel Reservation Client ===");
            System.out.println("1. Check room availability");
            System.out.println("2. Book room");
            System.out.println("3. Cancel booking");
            System.out.println("4. View bookings");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        showAvailability(service);
                        break;
                    case "2":
                        bookRoom(scanner, service);
                        break;
                    case "3":
                        cancelBooking(scanner, service);
                        break;
                    case "4":
                        showBookings(service);
                        break;
                    case "5":
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose 1-5.");
                        break;
                }
            } catch (RemoteException e) {
                System.err.println("Remote call failed: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void showAvailability(ReservationService service) throws RemoteException {
        Map<Integer, String> availability = new TreeMap<>(service.checkAvailability());

        System.out.println();
        System.out.println("Room Availability:");
        for (Map.Entry<Integer, String> entry : availability.entrySet()) {
            System.out.println("Room " + entry.getKey() + ": " + entry.getValue());
        }
    }

    private static void bookRoom(Scanner scanner, ReservationService service) throws RemoteException {
        System.out.print("Guest name: ");
        String guestName = scanner.nextLine();

        Integer roomNumber = readRoomNumber(scanner);
        if (roomNumber == null) {
            return;
        }

        String result = service.bookRoom(guestName, roomNumber);
        System.out.println(result);
    }

    private static void cancelBooking(Scanner scanner, ReservationService service) throws RemoteException {
        Integer roomNumber = readRoomNumber(scanner);
        if (roomNumber == null) {
            return;
        }

        boolean cancelled = service.cancelBooking(roomNumber);
        if (cancelled) {
            System.out.println("Booking cancelled successfully.");
        } else {
            System.out.println("No booking found for that room.");
        }
    }

    private static void showBookings(ReservationService service) throws RemoteException {
        Map<Integer, String> bookings = new TreeMap<>(service.viewBookings());

        System.out.println();
        System.out.println("Current Bookings:");
        if (bookings.isEmpty()) {
            System.out.println("No bookings yet.");
            return;
        }

        for (Map.Entry<Integer, String> entry : bookings.entrySet()) {
            System.out.println("Room " + entry.getKey() + ": " + entry.getValue());
        }
    }

    private static Integer readRoomNumber(Scanner scanner) {
        System.out.print("Room number (101/102/103/104/105): ");
        String input = scanner.nextLine().trim();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number. Please enter 101, 102, 103, 104, or 105.");
            return null;
        }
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
}
