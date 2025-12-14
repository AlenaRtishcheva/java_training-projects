import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class Client {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5050;

    public static void main(String[] args) {
        System.out.println("NIO Client starting...");

        try {
            // Создаем клиентский канал
            SocketChannel clientChannel = SocketChannel.open();
            clientChannel.configureBlocking(true); // Блокирующий для простоты

            // Подключаемся к серверу
            System.out.println("Connecting to server " + SERVER_HOST + ":" + SERVER_PORT);
            clientChannel.connect(new InetSocketAddress(SERVER_HOST, SERVER_PORT));

            if (clientChannel.isConnected()) {
                System.out.println("Connected to server!");

                // Отправляем запрос
                String request = "Hello server!";
                ByteBuffer writeBuffer = ByteBuffer.wrap(request.getBytes(StandardCharsets.UTF_8));
                clientChannel.write(writeBuffer);
                System.out.println("Sent to server: " + request);

                // Читаем ответ
                ByteBuffer readBuffer = ByteBuffer.allocate(1024);
                int bytesRead = clientChannel.read(readBuffer);

                if (bytesRead > 0) {
                    readBuffer.flip();
                    byte[] data = new byte[readBuffer.remaining()];
                    readBuffer.get(data);
                    String response = new String(data, StandardCharsets.UTF_8);
                    System.out.println("Received from server: " + response);
                } else {
                    System.out.println("No response from server");
                }

                // Закрываем соединение
                clientChannel.close();
                System.out.println("Connection closed");
            }

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}