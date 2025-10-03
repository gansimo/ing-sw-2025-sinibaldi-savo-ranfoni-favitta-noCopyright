package org.example.gc03.Controller.VirtualView;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandCreateGame;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.ServerController;

import java.beans.PropertyChangeListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class PlayerProxyMock extends PlayerProxy implements Runnable{
    private BufferedReader in;

    public PlayerProxyMock (ServerController serverController, Set<String> games) throws IOException {
        super(games);
        this.in = new BufferedReader( new InputStreamReader(System.in));
    }

    public void sendMessage(String message) {
        System.out.println(message);
    }

    public void run(){
        ServerController serverController = ServerController.getInstance();
        Gson gson = new Gson();
        String msg;
        try{
            while((msg = in.readLine()) != null){
                try {

                    if (msg.equals("pong")) {
                        System.out.println("[INFO] PONG RECEIVED");
                    } else {
                        JsonObject json = JsonParser.parseString(msg).getAsJsonObject();
                        String className = json.get("className").getAsString();
                        if (state == PlayerProxy.State.PRE_GAME) {
                            //understanding the type of action the player wants to do
                            if (className.contains("GameCommandCreateGame")) {
                                GameCommandCreateGame gc = gson.fromJson(msg, GameCommandCreateGame.class);
                                this.gameController = gc.execute(this);
                                serverController.addController(gameController);
                            } else if (className.contains("GameCommandJoinGame")) {
                                GameCommandJoinGame gc = gson.fromJson(msg, GameCommandJoinGame.class);
                                this.gameController = gc.execute(this);
                            }
                            state = PlayerProxy.State.IN_GAME; //the state of the PlayerProxy changes
                        } else if (state == PlayerProxy.State.IN_GAME) {
                            try {
                                /*
                                 * in Java Class<?> indicates that the class object is of an unknown type
                                 * the Class.forName(String className) method takes the fully qualified class name
                                 * (e.g. org.example.gc03.GameCommands.GameCommandAddTile), locates, loads and links the class
                                 * then returns the Class object representing that class if successful
                                 *
                                 * so it is dinamically get the class object for the specific command type.
                                 * casting to GameCommand is not a problem, the only limit is that we might have
                                 * limited "visibility" to the object's methods, we can see only those methods declared
                                 * in the GameCommand interface, but it is not a problem because we only have to call execute
                                 *
                                 * */
                                Class<?> commandClass = Class.forName(className);
                                GameCommand command = (GameCommand) gson.fromJson(json, commandClass);
                                gameController.executeCommand(command, this); //the controller will execute the command on the right VirtualView
                            } catch (ClassNotFoundException e) {
                                System.out.println("Class not found: " + className);
                            }
                        }
                    }
                }catch (Exception e) {
                    sendMessage("[ERROR] bad command");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
