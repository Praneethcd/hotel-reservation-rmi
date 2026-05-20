package server;

import common.ReservationService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

/**
 * Server-side implementation of the remote service.
 *
 * UnicastRemoteObject exports this object so RMI can receive remote calls and
 * dispatch them to these methods. The actual hotel state lives only on the
 * server, which is a key distributed systems idea: clients see behavior through
 * the remote interface, not direct memory access.
 */
public class ReservationServiceImpl extends UnicastRemoteObject implements ReservationService {
    private final Map<Integer, String> rooms;

    public ReservationServiceImpl() throws RemoteException {
        super();

        rooms = new HashMap<>();
        rooms.put(101, "");
        rooms.put(102, "");
        rooms.put(103, "");
        rooms.put(104, "");
        rooms.put(105, "");
    }

    /**
     * Each remote method is synchronized so the server handles one reservation
     * update at a time for this shared object. RMI can serve multiple clients
     * using different threads, so synchronization is the concurrency-control
     * mechanism that protects the shared HashMap from race conditions.
     */
    @Override
    public synchronized Map<Integer, String> checkAvailability() throws RemoteException {
        Map<Integer, String> availability = new HashMap<>();

        for (Map.Entry<Integer, String> entry : rooms.entrySet()) {
            String status = entry.getValue().isEmpty() ? "Available" : "Booked";
            availability.put(entry.getKey(), status);
        }

        return availability;
    }

    @Override
    public synchronized String bookRoom(String guestName, int roomNumber) throws RemoteException {
        /*
         * This check-and-update must stay inside the same synchronized method.
         * Without synchronization, two clients could both see the room as empty
         * before either one writes the customer name, causing duplicate booking.
         */
        if (guestName == null || guestName.trim().isEmpty()) {
            return "Booking failed: guest name is required.";
        }

        if (!rooms.containsKey(roomNumber)) {
            return "Booking failed: room number not found.";
        }

        if (!rooms.get(roomNumber).isEmpty()) {
            return "Room already booked";
        }

        rooms.put(roomNumber, guestName.trim());
        return "Room " + roomNumber + " booked successfully.";
    }

    @Override
    public synchronized boolean cancelBooking(int roomNumber) throws RemoteException {
        // Cancellation also changes shared state, so it uses the same lock.
        if (!rooms.containsKey(roomNumber)) {
            return false;
        }

        if (rooms.get(roomNumber).isEmpty()) {
            return false;
        }

        rooms.put(roomNumber, "");
        return true;
    }

    @Override
    public synchronized Map<Integer, String> viewBookings() throws RemoteException {
        // Return a copy so clients cannot directly modify the server HashMap.
        Map<Integer, String> bookedRooms = new HashMap<>();

        for (Map.Entry<Integer, String> entry : rooms.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                bookedRooms.put(entry.getKey(), entry.getValue());
            }
        }

        return bookedRooms;
    }
}
