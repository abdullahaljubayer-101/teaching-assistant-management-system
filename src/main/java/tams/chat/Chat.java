package tams.chat;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import tams.Env;

// A chat between the admin and one faculty member over a socket.
// The admin's app waits for a connection and the faculty member's app connects to it.
public class Chat implements Closeable {

    // The methods are called from the chat's own thread.
    public interface Listener {
        void onConnected(String otherName);

        void onDisconnected();

        void onMessage(String text);
    }

    private static final String HOST = Env.get("CHAT_HOST", "localhost");
    private static final int PORT = 1234;
    private static final int WAIT_BEFORE_NEXT_TRY = 1000;

    private final boolean isAdmin;
    private final String myName;
    private final Listener listener;

    private volatile boolean isClosed;
    private volatile ServerSocket server;
    private volatile Socket socket;
    private volatile PrintWriter writer;

    public Chat(boolean isAdmin, String myName, Listener listener) {
        this.isAdmin = isAdmin;
        this.myName = myName;
        this.listener = listener;
    }

    // Works in the background, so the window never freezes while waiting for the other person.
    public void start() {
        Thread thread = new Thread(this::run, "chat");
        thread.setDaemon(true);
        thread.start();
    }

    private void run() {
        while (!isClosed) {
            try {
                socket = isAdmin ? waitForFaculty() : new Socket(HOST, PORT);
                talk();
            } catch (IOException e) {
                // Nobody is there yet, or the other person left.
            }

            if (!isClosed)
                waitBeforeNextTry();
        }
    }

    private Socket waitForFaculty() throws IOException {
        // Only one faculty member at a time, so stop listening once somebody joins.
        try (ServerSocket newServer = new ServerSocket(PORT, 1, InetAddress.getByName(HOST))) {
            server = newServer;

            if (isClosed)
                throw new IOException("The chat was closed.");

            return newServer.accept();
        }
    }

    private void talk() throws IOException {
        try (Socket current = socket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(current.getInputStream(), StandardCharsets.UTF_8))) {
            PrintWriter newWriter = new PrintWriter(current.getOutputStream(), true, StandardCharsets.UTF_8);

            // The first line from each side is a name.
            newWriter.println(myName);
            String otherName = reader.readLine();

            if (otherName == null)
                return;

            writer = newWriter;
            listener.onConnected(otherName);

            String text;

            while ((text = reader.readLine()) != null)
                listener.onMessage(text);
        } finally {
            if (writer != null && !isClosed)
                listener.onDisconnected();

            writer = null;
        }
    }

    private void waitBeforeNextTry() {
        try {
            Thread.sleep(WAIT_BEFORE_NEXT_TRY);
        } catch (InterruptedException e) {
            isClosed = true;
        }
    }

    // Gives false when nobody is connected.
    public boolean send(String text) {
        PrintWriter current = writer;

        if (current == null)
            return false;

        current.println(text);

        return !current.checkError();
    }

    @Override
    public void close() {
        isClosed = true;

        try {
            if (server != null)
                server.close();
            if (socket != null)
                socket.close();
        } catch (IOException e) {
            System.err.println("Could not close the chat: " + e.getMessage());
        }
    }
}
