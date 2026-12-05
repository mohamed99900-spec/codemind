package com.farag.codemind;

import android.content.res.AssetManager;
import java.io.*;
import java.net.*;
import java.util.*;

public class AssetServer {
    private final AssetManager am;
    private ServerSocket ss;
    private Thread th;
    private volatile boolean run = true;
    public int port = 0;

    public AssetServer(AssetManager am) { this.am = am; }

    public int start() throws IOException {
        ss = new ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"));
        port = ss.getLocalPort();
        th = new Thread(new Runnable() {
            public void run() {
                while (run) {
                    try {
                        final Socket s = ss.accept();
                        new Thread(new Runnable() { public void run() { handle(s); } }).start();
                    } catch (IOException e) { if (run) continue; }
                }
            }
        });
        th.setDaemon(true);
        th.start();
        return port;
    }

    public void stop() {
        run = false;
        try { if (ss != null) ss.close(); } catch (IOException e) {}
    }

    private static String mime(String p) {
        String x = p.toLowerCase(Locale.US);
        if (x.endsWith(".html") || x.endsWith(".htm")) return "text/html; charset=utf-8";
        if (x.endsWith(".js") || x.endsWith(".mjs")) return "text/javascript; charset=utf-8";
        if (x.endsWith(".css")) return "text/css; charset=utf-8";
        if (x.endsWith(".json")) return "application/json; charset=utf-8";
        if (x.endsWith(".png")) return "image/png";
        if (x.endsWith(".jpg") || x.endsWith(".jpeg")) return "image/jpeg";
        if (x.endsWith(".svg")) return "image/svg+xml";
        if (x.endsWith(".wasm")) return "application/wasm";
        if (x.endsWith(".gz")) return "application/gzip";
        if (x.endsWith(".traineddata")) return "application/octet-stream";
        return "application/octet-stream";
    }

    private void handle(Socket s) {
        try {
            s.setSoTimeout(15000);
            InputStream in = new BufferedInputStream(s.getInputStream());
            OutputStream out = new BufferedOutputStream(s.getOutputStream());
            String req = readLine(in);
            if (req == null) { s.close(); return; }
            String path = "/";
            String[] parts = req.split(" ");
            if (parts.length > 1) path = parts[1];
            int qm = path.indexOf('?');
            if (qm >= 0) path = path.substring(0, qm);
            if (path.equals("/")) path = "/index.html";
            if (path.startsWith("/")) path = path.substring(1);
            int guard = 0;
            while (true) {
                String h = readLine(in);
                if (h == null || h.length() == 0) break;
                if (++guard > 60) break;
            }
            byte[] body = null;
            try {
                InputStream a = am.open(path);
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int n;
                while ((n = a.read(buf)) > 0) bo.write(buf, 0, n);
                a.close();
                body = bo.toByteArray();
            } catch (IOException e) { body = null; }
            if (body == null) {
                String msg = "not found";
                byte[] b = msg.getBytes("UTF-8");
                out.write(("HTTP/1.1 404 Not Found\r\nContent-Type: text/plain; charset=utf-8\r\nContent-Length: " + b.length + "\r\nAccess-Control-Allow-Origin: *\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
                out.write(b);
            } else {
                out.write(("HTTP/1.1 200 OK\r\nContent-Type: " + mime(path) + "\r\nContent-Length: " + body.length + "\r\nCache-Control: no-store\r\nAccess-Control-Allow-Origin: *\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
                out.write(body);
            }
            out.flush();
            s.close();
        } catch (Exception e) {
            try { s.close(); } catch (IOException x) {}
        }
    }

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') break;
            if (c != '\r') b.write(c);
            if (b.size() > 8192) break;
        }
        if (c == -1 && b.size() == 0) return null;
        return b.toString("UTF-8");
    }
}
