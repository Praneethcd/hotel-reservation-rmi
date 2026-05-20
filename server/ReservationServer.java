package server;

import common.ReservationService;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Starts the RMI registry and binds the hotel reservation service.
 *
 * The registry is a naming service in the distributed system. Clients do not
 * create the server object directly; they ask the registry for the remote
 * reference registered under SERVICE_NAME.
 */
public class ReservationServer {
    private static final String HOST = "localhost";
    private static final int DEFAULT_PORT = 1099;
    private static final String SERVICE_NAME = "HotelReservationService";

    public static void main(String[] args) {
        try {
            /*
             * The remote object is exported before clients call it. For this
             * terminal-based local project, advertising localhost keeps the RMI
             * stub reachable from the client running on the same machine.
             */
            System.setProperty("java.rmi.server.hostname", HOST);

            int port = getRegistryPort();
            ReservationService service = new ReservationServiceImpl();

            Registry registry = startRegistry(port);
            registry.rebind(SERVICE_NAME, service);

            System.out.println("Hotel Reservation RMI Server started on port " + port);
            System.out.println("Service bound as: " + SERVICE_NAME);
        } catch (RemoteException e) {
            System.err.println("RMI server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Registry startRegistry(int port) throws RemoteException {
        try {
            Registry registry = LocateRegistry.createRegistry(port);
            System.out.println("RMI registry created on port " + port);
            return registry;
        } catch (RemoteException e) {
            Registry registry = LocateRegistry.getRegistry(HOST, port);
            try {
                // If a registry already exists, reuse it. The registry is the
                // discovery point that lets distributed clients find this service.
                registry.list();
                System.out.println("Using existing RMI registry on port " + port);
                return registry;
            } catch (RemoteException lookupError) {
                e.addSuppressed(lookupError);
                throw e;
            }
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
