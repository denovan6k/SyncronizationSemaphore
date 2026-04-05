

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author Kerly Titus
 */
import java.io.FileNotFoundException;
import java.io.PrintStream;
public class Driver {

    /**
     * main class
     * @param args the command line arguments
     */
    public static void main(String[] args) {

        try{
            PrintStream output = new PrintStream("Test1_semaphore.txt");
            System.setOut(output);

        }catch(FileNotFoundException e){
            System.out.println("FILE NOT FOUND");
            System.exit(0);
        }


        Network network = new Network();          // activate network
        network.start();
        System.out.println("DEBUG: network thread started");

        Client client1 = new Client("sending");   // start sending client
        client1.setName("client-sender");
        client1.start();

        Client client2 = new Client("receiving"); // start receiving client
        client2.setName("client-receiver");
        client2.start();
        System.out.println("DEBUG: client threads started");

        Server server1 = new Server("1");
        server1.start();

        Server server2 = new Server("2");
        server2.start();
        System.out.println("DEBUG: server threads started");

        /* Wait for all threads to complete using join() (network -> clients -> servers) */
        try {


            client1.join();
            System.out.println("DEBUG: client-sender joined");

            client2.join();
            System.out.println("DEBUG: client-receiver joined");

            server1.join();
            System.out.println("DEBUG: server-1 joined");

            server2.join();
            System.out.println("DEBUG: server-2 joined");

            network.join();
            System.out.println("DEBUG: network thread joined");

        } catch (InterruptedException e) {
            System.out.println("\n DEBUG : Driver.main() - thread interrupted: " + e.getMessage());
        }

        System.out.println("DEBUG: All threads completed. System shutting down.");
    }

 }



