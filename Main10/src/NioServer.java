import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Set;

public class NioServer {
    private static final int PORT = 5050;
    private static final String RESPONSE = "Hello from the server!";

    public static void main(String[] args) {
        System.out.println("NIO Server starting on port " + PORT + "...");

        try {
            // Создаем селектор для мультиплексирования
            Selector selector = Selector.open();

            // Создаем серверный канал
            ServerSocketChannel serverChannel = ServerSocketChannel.open();
            serverChannel.configureBlocking(false); // Неблокирующий режим

            // Привязываем сервер к порту
            serverChannel.bind(new InetSocketAddress(PORT));

            // Регистрируем серверный канал в селекторе для событий ACCEPT
            serverChannel.register(selector, SelectionKey.OP_ACCEPT);

            System.out.println("Server is listening on port " + PORT);

            // Основной цикл сервера
            while (true) {
                // Ожидаем события (неблокирующий вызов с таймаутом)
                int readyChannels = selector.select(1000);

                if (readyChannels == 0) {
                    continue;
                }

                // Получаем ключи готовых каналов
                Set<SelectionKey> selectedKeys = selector.selectedKeys();
                Iterator<SelectionKey> keyIterator = selectedKeys.iterator();

                while (keyIterator.hasNext()) {
                    SelectionKey key = keyIterator.next();

                    try {
                        if (key.isAcceptable()) {
                            // Новое подключение
                            handleAccept(key, selector);
                        } else if (key.isReadable()) {
                            // Данные для чтения
                            handleRead(key);
                        } else if (key.isWritable()) {
                            // Канал готов для записи
                            handleWrite(key);
                        }
                    } catch (IOException e) {
                        System.err.println("Error handling client: " + e.getMessage());
                        key.cancel();
                        try {
                            key.channel().close();
                        } catch (IOException ex) {
                            // Игнорируем ошибку закрытия
                        }
                    }

                    keyIterator.remove();
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void handleAccept(SelectionKey key, Selector selector) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();

        // Принимаем подключение
        SocketChannel clientChannel = serverChannel.accept();
        clientChannel.configureBlocking(false);

        System.out.println("New client connected: " +
                clientChannel.getRemoteAddress());

        // Регистрируем клиентский канал для чтения
        clientChannel.register(selector, SelectionKey.OP_READ);

        // Можно сразу отправить приветствие
        ByteBuffer buffer = ByteBuffer.wrap(RESPONSE.getBytes(StandardCharsets.UTF_8));
        clientChannel.write(buffer);

        if (buffer.hasRemaining()) {
            // Если не все данные отправились, регистрируем для записи
            clientChannel.register(selector, SelectionKey.OP_WRITE, buffer);
        }
    }

    private static void handleRead(SelectionKey key) throws IOException {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(1024);

        int bytesRead = clientChannel.read(buffer);

        if (bytesRead == -1) {
            // Клиент отключился
            System.out.println("Client disconnected: " +
                    clientChannel.getRemoteAddress());
            clientChannel.close();
            key.cancel();
            return;
        }

        if (bytesRead > 0) {
            buffer.flip();
            byte[] data = new byte[buffer.remaining()];
            buffer.get(data);
            String message = new String(data, StandardCharsets.UTF_8);

            System.out.println("Received from client " +
                    clientChannel.getRemoteAddress() + ": " + message);

            // Отправляем ответ
            ByteBuffer responseBuffer = ByteBuffer.wrap(
                    RESPONSE.getBytes(StandardCharsets.UTF_8));
            clientChannel.write(responseBuffer);

            if (responseBuffer.hasRemaining()) {
                clientChannel.register(key.selector(), SelectionKey.OP_WRITE, responseBuffer);
            }
        }
    }

    private static void handleWrite(SelectionKey key) throws IOException {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        ByteBuffer buffer = (ByteBuffer) key.attachment();

        if (buffer != null) {
            clientChannel.write(buffer);

            if (!buffer.hasRemaining()) {
                // Все данные отправлены
                key.interestOps(SelectionKey.OP_READ);
            }
        }
    }
}