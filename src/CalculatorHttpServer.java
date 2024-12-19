import java.io.*;
import java.net.*;


public class CalculatorHttpServer {
    private static final int PORT = 10011;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Calculator HTTP Server запущен на порту:" + PORT);
            while (true) {
                try (Socket clientSocket = serverSocket.accept())
                {
                    handleClient(clientSocket);
                }
            }
        } catch (IOException error) {
            System.err.println("Ошибка запуска сервера: " + error.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket) throws
            IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        PrintWriter out = new PrintWriter(clientSocket.getOutputStream());
        String line = in.readLine();

        if (line == null) return;

        String[] requestParts = line.split(" ");
        String method = requestParts[0];
        String path = requestParts[1];

        if (method.equals("GET") && path.startsWith("/calculate")) {
            System.out.println("Обработка запроса: " + line);
            handleCalculation(out, line);
        } else {
            handleNotFound(out);
        }
        out.flush();
    }

    private static void sendHttpResponse(PrintWriter out, int statusCode, String body) {
        out.println("HTTP/1.1 " + statusCode + " OK");
        out.println("Content-Type: text/html");
        out.println("Content-Length: " + body.length());
        out.println();
        out.println(body);
    }

    private static void handleNotFound(PrintWriter out) {
        sendHttpResponse(out, 404, "<html><body><h1>404 Not Found</h1></body></html>");
    }

    private static void handleDevideByZero(PrintWriter out) {
        sendHttpResponse(out, 400, "<html><body><h1>400 Bad Request</h1><p>Devide by zero</p></body></html>");
    }

    private static void handleCalculation(PrintWriter out, String line) {
        String[] parts = line.split(" ");
        String[] params = parts[1].split("\\?")[1].split("&");
        String[] a = params[0].split("=");
        String[] b = params[1].split("=");
        String[] op = params[2].split("=");
        double result = 0;
        if (op[1].equals("+")) {
            result = Double.parseDouble(a[1]) + Double.parseDouble(b[1]);
        } else if (op[1].equals("-")) {
            result = Double.parseDouble(a[1]) - Double.parseDouble(b[1]);
        } else if (op[1].equals("*")) {
            result = Double.parseDouble(a[1]) * Double.parseDouble(b[1]);
        } else if (op[1].equals("/")) {
            if (Double.parseDouble(b[1]) != 0) {
                result = Double.parseDouble(a[1]) / Double.parseDouble(b[1]);
            } else {
                handleDevideByZero(out);
                return;
            }
        }
        sendHttpResponse(out, 200, "<html><body><h1>Result: " + result + "</h1><h2>Plotnikov Maxim Pavlovich - 23I1230</h2></body></html>");
    }
}