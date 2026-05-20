package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;

/**
 * Remote interface shared by the client and server.
 *
 * In Java RMI, this interface is the distributed contract: the client calls
 * these methods as if they were local, while RMI sends the request across the
 * network to the remote server object.
 */
public interface ReservationService extends Remote {
    /**
     * Every remote method must declare RemoteException because network calls can
     * fail for reasons local calls normally do not have, such as registry errors,
     * server shutdown, or connection loss.
     */
    Map<Integer, String> checkAvailability() throws RemoteException;

    String bookRoom(String guestName, int roomNumber) throws RemoteException;

    boolean cancelBooking(int roomNumber) throws RemoteException;

    Map<Integer, String> viewBookings() throws RemoteException;
}
