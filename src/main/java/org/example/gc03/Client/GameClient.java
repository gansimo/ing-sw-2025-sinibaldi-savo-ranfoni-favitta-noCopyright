package org.example.gc03.Client;

import org.example.gc03.Client.VirtualControllers.VirtualControllerMockUp;
import org.example.gc03.Client.VirtualControllers.VirtualControllerRMI;
import org.example.gc03.Client.VirtualControllers.VirtualControllerTCP;
import java.io.IOException;

/**
 * Main entry point for the game client application.
 * <p>
 * This class provides a command-line interface for starting the game client
 * with different connection types (TCP, RMI, or Mock) and view types (GUI/TUI).
 * The client connects to a game server using the specified protocol and
 * presents the game interface according to the chosen view type.
 * </p>
 *
 * <p>Usage Examples:</p>
 * <pre>
 * java GameClient tcp 192.168.1.100 8080 GUI
 * java GameClient rmi localhost 1099 TUI
 * java GameClient mock 0 0 GUI --> used for testing purpose
 * </pre>
 *
 * @see VirtualControllerTCP
 * @see VirtualControllerRMI
 * @see VirtualControllerMockUp
 */
public class GameClient {

    /**
     * Main method that launches the game client with the specified configuration.
     * <p>
     * Parses command-line arguments to determine the connection type, server details,
     * and view type, then initializes the appropriate virtual controller.
     * </p>
     *
     * @param args command-line arguments in the following order:
     *             <ol>
     *             <li><strong>Connection Type</strong>: "tcp", "rmi", or "mock"</li>
     *             <li><strong>IP Address</strong>: server IP address (ignored for mock)</li>
     *             <li><strong>Port</strong>: server port number (ignored for mock)</li>
     *             <li><strong>View Type</strong>: "GUI" or "TUI"</li>
     *             </ol>
     *
     * @throws NumberFormatException if the port argument cannot be parsed as an integer
     * @see System#exit(int)
     */
    public static void main(String[] args){
        try{
            if(args.length<4){
                System.out.println("[INFO][GameClient] Usage: java GameClient <tcp/rmi> <ip> <port> <GUI/TUI>");
                System.exit(1);
            }
            String typeOfConn = args[0];
            String ip = args[1];
            int port = Integer.parseInt(args[2]);
            String typeOfView = args[3];

            if(typeOfConn.equals("tcp")){
                new VirtualControllerTCP(ip, port, typeOfView);
                System.out.println("[INFO][GameClient] DemoClient started with TCP connection");
            }
            else if(typeOfConn.equals("rmi")){
                new VirtualControllerRMI(ip, port, typeOfView);
                System.out.println("[INFO][GameClient] DemoClient started with RMI connection");
                //vc.executeCommand(null);
            }
            else if(typeOfConn.equals("mock")){
                VirtualControllerMockUp vc = new VirtualControllerMockUp();
                System.out.println("[INFO][GameClient] DemoClient started with NO connection");
            }
            else{
                System.out.println("[INFO][GameClient] Invalid type of connection. Please, use 'tcp' or 'rmi' ");
                System.exit(1);
                return;
            }
        }

        catch (IOException e){
            System.err.println("[ERROR][GameClient] not possile to connect to the server " + e.getMessage());
        }
    }
}