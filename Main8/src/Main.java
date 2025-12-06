import java.io.BufferedReader;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        readFile(); // Задание 1: Чтение из файла
        writeFile(); // Задание 2: Запись в файл
    }

    // Задание 1: Чтение данных из файла и вывод в консоль

    public static void readFile() {
        // try-with-resources автоматически закрывает BufferedReader
        try (BufferedReader reader = new BufferedReader(new FileReader("input.txt"))) {

            String line; // Для хранения каждой прочитанной строки
            int lineNumber = 1; // Счетчик строк

            // Читаем файл построчно пока не дойдем до конца (null)
            while ((line = reader.readLine()) != null) {
                // Выводим строку с номером
                System.out.println("Строка " + lineNumber + ": " + line);
                lineNumber++;
            }

        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
    }

    // Заданеи 2: Запись данных в файл

    public static void writeFile() {
        // try-with-resources автоматически закрывает FileWriter
        try (FileWriter writer = new FileWriter("output.txt")) {

            // Записываем 10 строк
            for (int i = 1; i <= 10; i++) {
                writer.write("Запись " + i + "\n"); // \n - перевод строки
            }

            // Записываем финальную строку
            writer.write("Файл успешно записан");

            // Сообщение об успешной записи
            System.out.println("Данные записаны в файл output.txt");

        } catch (IOException e) {
            System.out.println("Ошибка при записи файла: " + e.getMessage());
        }
    }
}
