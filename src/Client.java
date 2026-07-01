import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client implements Runnable {

    private Socket client; //socket for connection to the server
    private BufferedReader reader; //receives message
    private PrintWriter writer; // sends message
    private boolean done; //signals shutdown


    @Override
    public void run() {
        try{
            client = new Socket("127.0.0.1", 12345); //connects to localhost
            writer = new PrintWriter(client.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
            inputHandler handler =  new inputHandler(); //creates an inputhandler
            Thread thread = new Thread(handler); //this is what reads what you type from the console and sends the message to the server
            thread.start();

            String inMessage;
            while((inMessage = reader.readLine()) != null){
                System.out.println(inMessage); //this is how you see other people's chat and server replies
            }
        }
        catch(IOException e){
            shutDown();
        }
    }

    public void shutDown(){
        done = true;
        try{
            writer.close();
            reader.close();
            if (!client.isClosed()) {
                client.close();
            }
        }
        catch(IOException e){
//            ignore
        }
    }

    class inputHandler implements Runnable{
        @Override
        public void run() {
            try{
                BufferedReader input = new BufferedReader(new InputStreamReader(System.in)); //reads lines from your keyboard
                while(!done){
                    String message =  input.readLine();
                    if (message.equals("/quit")){ //sends this to the server and closes its own input stream
                        writer.println(message);
                        input.close();
                        shutDown();
                    }
                    else {
                        writer.println(message); //sends your message to everyone via the server

                    }
                }
            }
            catch(IOException e){
                shutDown();
            }
        }
    }

    public static void main(String[] args) {
        Client client = new Client();
        client.run();
    }
}
