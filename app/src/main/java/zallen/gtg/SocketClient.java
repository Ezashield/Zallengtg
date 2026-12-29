package zallen.gtg;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SocketClient {
    private static final String HOST = "192.168.1.5";
    private static final int PORT = 4444;

    private Socket socket;
    private BufferedWriter out;
    private BufferedReader in;

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public boolean connect() {
        try {
            if (isConnected()) return true;
            socket = new Socket(HOST, PORT);
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String readLine() {
        try {
            if (in == null) return null;
            return in.readLine();
        } catch (Exception e) {
            return null;
        }
    }

    public void send(String line) {
        try {
            if (out == null) return;
            out.write(line + "\n");
            out.flush();
        } catch (Exception ignored) {}
    }

    public void close() {
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
    }
}
