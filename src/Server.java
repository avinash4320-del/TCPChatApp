import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server implements Runnable {

    /* each client needs a socket to connect to the server, therefore we need to make
     a socket whenever we get requests to connect to the server from a client*/
    private ArrayList<ConnectionHandler> connections;
    public Server() {
        connections = new ArrayList<>(); //tracks every connected client so server broadcasts messages to all
        done = false; //used to control main loop and signal for shutdown
    }
    private ServerSocket server;
    private boolean done;
    private ExecutorService pool;

    @Override
    public void run() {
        try {
            server = new ServerSocket(12345); //opens a socket for connection
            pool = Executors.newCachedThreadPool(); //creates a thread pool, lets server handle many clients
            while (!done) {
                Socket socket = server.accept();  //returns socket for specific clients
                ConnectionHandler handler = new ConnectionHandler(socket); //created for each new connection to manage the client
                connections.add(handler); //adds to the connections list
                pool.execute(handler); //and also handed to the thread pool
            }

        } catch(Exception e){
            shutDown();
        }

    }

    public void broadcast(String message) { //sends message to everyone from one client through the server
        for(ConnectionHandler ch: connections){
            if(ch != null){
                ch.sendMessage(message);
            }
        }
    }

    public void shutDown(){ //stops taking tasks and closes the server if it is not already closed
        done = true;
        pool.shutdown();
        if (!server.isClosed()) {
            try {
                server.close();
            } catch (IOException e) {
//                ignore
            }
        }
    }

    class ConnectionHandler implements Runnable{ //one instance per connected client, each client runs on its own thread pool


        private Socket client;
        private String nickname;
        private BufferedReader reader;
        private PrintWriter writer;
        public ConnectionHandler(Socket client) {
            this.client = client;
        }

        @Override
        public void run() {
            try{
                writer = new PrintWriter(client.getOutputStream(), true);  /*wraps the output's stream in a PrintWriter
                                                                                    with autoflush true to send messages immediately*/
                reader = new BufferedReader(new InputStreamReader(client.getInputStream())); //wraps input stream to read texts from clients
                writer.println("Please enter a nickname: ");
                nickname = reader.readLine();
                System.out.println(nickname + " connected to the server."); //lets user pick their nickname and shows this message in the server
                broadcast(nickname + " joined the chat."); //shows this message on clients
                String message;
                while ((message = reader.readLine()) != null) {

                    if (message.startsWith("/nick ")) { //Change nickname

                        String[] messageSplit = message.split(" ", 2);
                        if (messageSplit.length == 2) {
                            broadcast(nickname + " has changed their name to: " + messageSplit[1]);
                            System.out.println(nickname + " has changed their name to: " + messageSplit[1]);
                            nickname = messageSplit[1]; //changes the nickname of the client
                            writer.println("Sucessfully changed nickname to " + messageSplit[1]);
                        }
                        else {
                            writer.println("No nickname was provided.");
                        }
                    }
                    if (message.startsWith("/quit")) { //the client exits from the server
                        broadcast(nickname + " left the chat.");
                        shutDown();
                    }
                    else {
                        broadcast(nickname + " : " + message);
                    }
                }
            }
            catch(IOException e)
            {
            shutDown();
            }

        }
        public void sendMessage(String message){
            writer.println(message);
        }
    }
    public static void main(String[] args) {
        Server server = new Server();
        server.run(); //constructs a server and calls run
    }
}

