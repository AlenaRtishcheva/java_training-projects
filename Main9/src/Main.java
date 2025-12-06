// Класс NumberPrinter реализует интерфейс Runnable
class NumberPrinter implements Runnable {
    private final String threadName;  // Имя потока
    private final int start;          // Начальное число
    private final int end;            // Конечное число

    // Конструктор класса
    public NumberPrinter(String threadName, int start, int end) {
        this.threadName = threadName;
        this.start = start;
        this.end = end;
    }

    // Метод run() - здесь выполняется логика потока
    @Override
    public void run() {

        for (int i = start; i <= end; i++) {
            System.out.println(threadName + ": " + i);

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                System.out.println(threadName + " был прерван.");
                Thread.currentThread().interrupt();
                return;
            }
        }
        System.out.println(threadName + " завершил работу.");
    }
}

public class Main {
    public static void main(String[] args) {
        // Создаем экземпляры NumberPrinter для двух потоков
        Runnable task1 = new NumberPrinter("Поток 1", 1, 10);   // Первый поток: числа 1-10
        Runnable task2 = new NumberPrinter("Поток 2", 11, 20);  // Второй поток: числа 11-20

        // Создаем объекты потоков и передаем им задачи
        Thread thread1 = new Thread(task1);
        Thread thread2 = new Thread(task2);

        // Запускаем потоки (они начнут выполняться параллельно)
        thread1.start();  // Запуск первого потока
        thread2.start();  // Запуск второго потока

        // Ожидаем завершения работы потоков
        try {
            thread1.join();  // Главный поток ждет завершения thread1
            thread2.join();  // Главный поток ждет завершения thread2
        } catch (InterruptedException e) {
            System.out.println("Главный поток был прерван.");
            Thread.currentThread().interrupt();
        }
    }
}