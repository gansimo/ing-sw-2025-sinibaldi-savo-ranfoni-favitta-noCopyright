package org.example.gc03;


import com.google.gson.Gson;
import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Model.Color;
import org.example.gc03.utils.Position;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class Main{
    public static void main(String args[]) throws IOException {
        if(args.length == 0) {
            ServerController.getInstance().listen();
        }
        else if(args.length <3 && args.length > 0){
            System.out.println("[INFO][Server] Usage: <tcp_port> <rmi_port> <savePath>");
            System.exit(1);
        }
        else {
            try {
                int tcp_port = Integer.parseInt(args[0]);
                int rmi_port = Integer.parseInt(args[1]);
                String savePath = args[2];
                ServerController.getInstance().configure(tcp_port, rmi_port, savePath);
                ServerController.getInstance().listen();
            } catch (NumberFormatException e) {
                System.out.println("[ERROR][Server] ports must be integers");
                System.exit(1);
            }
        }
    }
}

