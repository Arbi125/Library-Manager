package library;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;


//Класс LibraryManager управляет консольным интерфейсом для работы с библиотекой.
//Позволяет пользователю:
// - добавлять, редактировать, удалять книги,
// - искать книги по разным критериям,
// - сохранять и загружать библиотеку из файлов.
//Автоматически загружает библиотеку из файла AUTO_FILE при старте.


public class LibraryManager {
    private static final String AUTO_FILE = "library.dat"; // файл автосохранения библиотеки

    private final Library library;// объект библиотеки
    private final Scanner scanner;// для ввода с консоли

    // Автозагрузка библиотеки при старте, если файл существует
    public LibraryManager(){
        library=new Library();
        scanner=new Scanner(System.in);

        File file = new File(AUTO_FILE);
        if(file.exists()){
            try{
                library.loadFromFile(AUTO_FILE, true);
                System.out.println("Библиотека автоматически загружена из " + AUTO_FILE);
            } catch (Exception e){
                System.out.println("Ошибка при автозагрузке: " + e.getMessage());
            }
        }
        else {
            System.out.println("Файл " + AUTO_FILE + "не найден. Создана новая библиотека");
        }
    }

    // Основной цикл работы консольного меню
    public void start() {
        while (true){
            printMenu();
            System.out.print("Выбери пункт меню: ");
            String choiсe = scanner.nextLine().trim();

            switch (choiсe){
                case "1"->addBookMenu();
                case "2"->editBookMenu();
                case "3"->removeBookMenu();
                case "4"->searchMenu();
                case "5"->library.printLibrary();
                case "6"->saveLibrary();
                case "7"->loadLibrary();
                case "0"->{
                    exitAndSave();
                    return;
                }
                default -> System.out.println("Неверный выбор");
            }
            System.out.println();
        }
    }

    // Вывод меню на экран
    private void printMenu() {
        System.out.println("Меню библиотеки:");
        System.out.println("1. Добавить книгу");
        System.out.println("2. Редактировать книгу");
        System.out.println("3. Удалить книгу");
        System.out.println("4. Найти книгу");
        System.out.println("5. Показать все книги");
        System.out.println("6. Сохранить библиотеку в файл");
        System.out.println("7. Загрузить библиотеку из файла");
        System.out.println("0. Выход");
    }

    // Добавление книги через консоль
    private void addBookMenu(){
        System.out.println("Добавление книги");
        Book book = readBookData();
        if (library.addBook(book))
            System.out.println("Книга успешно добавлена!");
        else
            System.out.println("Ошибка: книга с таким ISBN уже существует.");
    }

    // Редактирование книги по ISBN
    private void editBookMenu(){
        System.out.println("Редактирование книги");
        System.out.print("Введите ISBN книги для редактирования: ");
        String isbn = scanner.nextLine().trim();
        if(library.findByIsbn(isbn)==null){
            System.out.println("Книга с таким ISBN не найдена.");
            return;
        }
        Book newData = readBookData();
        if(library.editBook(isbn,newData))
            System.out.println("Книга успешно обновлена!");
        else
            System.out.println("Ошибка при редактировании книги.");
    }

    // Удаление книги по ISBN
    private void removeBookMenu(){
        System.out.println("Удаление книги");
        System.out.print("Введите ISBN книги для удаления: ");
        String isbn = scanner.nextLine().trim();
        if (library.removeBook(isbn))
            System.out.println("Книга успешно удалена!");
        else
            System.out.println("Книга с таким ISBN не найдена.");
    }


    //Меню поиска книг.
    //Поддерживает поиск по автору, названию, году, жанру и ISBN.
    //Результаты выводятся на экран.
    private void searchMenu(){
        System.out.println("Поиск книги:");
        System.out.println("1. По автору");
        System.out.println("2. По названию");
        System.out.println("3. По году издания");
        System.out.println("4. По жанру");
        System.out.println("5. По ISBN");
        System.out.println("0. Выход в меню");
        System.out.print("Выбери способ поиска: ");
        String choice = scanner.nextLine().trim();
        List<Book> results;

        switch (choice){
            case "1" -> {
                System.out.print("Введите автора: ");
                String author = scanner.nextLine().trim();
                results=library.findByAuthor(author);
            }
            case "2"->{
                System.out.print("Введите название: ");
                String title = scanner.nextLine().trim();
                results=library.findByTitle(title);
            }
            case "3"->{
                System.out.print("Введите год: ");
                int year = Integer.parseInt(scanner.nextLine().trim());
                results=library.findByYear(year);
            }
            case "4"->{
                System.out.print("Введите жанр: ");
                String genre = scanner.nextLine().trim();
                results=library.findByGenre(genre);
            }
            case "5"->{
                System.out.print("Введите ISBN: ");
                String isbn = scanner.nextLine().trim();
                Book book=library.findByIsbn(isbn);
                if (book!=null)
                    System.out.println(book);
                else
                    System.out.println("Книга не найдена.");
                return;
            }
            case "0"-> {
                return;
            }
            default ->{
                System.out.println("Неверный выбор. Поиск отменяется.");
                return;
            }
        }
        if(results.isEmpty())
            System.out.println("Книги не найдены.");
        else
            results.forEach(System.out::println);
    }

    //Сохраняет библиотеку в файл.
    //Возможность сохранить всю библиотеку или только книги определенного автора.

    private void saveLibrary(){
        System.out.print("Введите имя файла для сохранения: ");
        String filename=scanner.nextLine().trim();

        System.out.println("Выбери режим сохранения:");
        System.out.println("1. Сохранить всю библиотеку");
        System.out.println("2. Сохранить книги определенного автора");
        System.out.print("Ваш выбор: ");
        String choice = scanner.nextLine().trim();

        List<Book>booksToSave;

        switch (choice){
            case"1"->booksToSave=library.getLibrary();
            case"2"->{
                System.out.print("Введите имя автора: ");
                String author = scanner.nextLine().trim();
                booksToSave=library.findByAuthor(author);
                if(booksToSave.isEmpty()){
                    System.out.println("Книг автора "+author+" не найдено. Файл не создан.");
                    return;
                }
            }
            default -> {
                System.out.println("Неверный выбор. Сохранение отменяется.");
                return;
            }
        }

        try {
            library.saveToFile(filename, booksToSave);
            System.out.println("Книги успешно сохранены в файл " + filename);
        }catch (Exception e){
            System.out.println("Ошибка при сохранении: " + e.getMessage());
        }
    }


    //Загружает библиотеку из файла.
    //Режимы:
    // - заменить текущую библиотеку,
    // - добавить книги к существующей библиотеке.
    private void loadLibrary(){
        System.out.print("Введите имя файла для загрузки: ");
        String filename = scanner.nextLine().trim();

        System.out.println("Выберите режим загрузки:");
        System.out.println("1. Заменить текущую библиотеку");
        System.out.println("2. Добавить книги к существующей библиотеке");
        System.out.print("Ваш выбор: ");
        String choice = scanner.nextLine().trim();

        boolean replace;
        switch (choice){
            case "1"->replace=true;
            case "2"->replace=false;
            default -> {
                System.out.println("Неверный выбор. Загрузка отменяется.");
                return;
            }
        }

        try {
            library.loadFromFile(filename, replace);
            System.out.println("Библиотека успешно загружена из файла " + filename);
        } catch (Exception e){
            System.out.println("Ошибка при загрузке: " + e.getMessage());
        }
    }

    // Сохраняет библиотеку перед выходом из программы
    private void exitAndSave(){
        System.out.println("Сохранение библиотеки перед выходом...");
        try {
            library.saveToFile(AUTO_FILE);
            System.out.println("Библиотека сохранена в " + AUTO_FILE);
        } catch (Exception e){
            System.out.println("Ошибка при сохранении: " + e.getMessage());
        }
        System.out.println("Выход из программы.");
    }


    //Считывает данные книги с консоли.
    //Проверяет, чтобы все поля были заполнены корректно:
    // - автор, название и ISBN не пустые,
    // - год — корректное число,
    // - хотя бы один жанр.
    private Book readBookData() {
        String author;
        do {
            System.out.print("Автор: ");
            author = scanner.nextLine().trim();
            if (author.isEmpty()) {
                System.out.println("Поле не может быть пустым. Пожалуйста, введите автора.");
            }
        } while (author.isEmpty());

        String title;
        do {
            System.out.print("Название: ");
            title = scanner.nextLine().trim();
            if (title.isEmpty()) {
                System.out.println("Поле не может быть пустым. Пожалуйста, введите название.");
            }
        } while (title.isEmpty());

        int year;
        while (true) {
            System.out.print("Год издания: ");
            String yearStr = scanner.nextLine().trim();
            if (yearStr.isEmpty()) {
                System.out.println("Поле не может быть пустым. Пожалуйста, введите год.");
                continue;
            }
            try {
                year = Integer.parseInt(yearStr);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Введите корректное число для года издания.");
            }
        }

        List<String> genres;
        while (true) {
            System.out.print("Жанры (через запятую): ");
            String genresStr = scanner.nextLine().trim();
            if (genresStr.isEmpty()) {
                System.out.println("Поле не может быть пустым. Пожалуйста, введите хотя бы один жанр.");
                continue;
            }
            genres = Arrays.stream(genresStr.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
            if (genres.isEmpty()) {
                System.out.println("Введите хотя бы один корректный жанр.");
                continue;
            }
            break;
        }

        String isbn;
        do {
            System.out.print("ISBN: ");
            isbn = scanner.nextLine().trim();
            if (isbn.isEmpty()) {
                System.out.println("Поле не может быть пустым. Пожалуйста, введите ISBN.");
            }
        } while (isbn.isEmpty());

        return new Book(author, title, year, genres, isbn);
    }

}
