package library;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

//Класс Library представляет библиотеку книг.
//Хранит книги в двух структурах:
// - TreeSet sortedBooks для сортированного вывода по автору и названию,
// - HashMap booksByIsbn для быстрого поиска по уникальному ISBN.
//Позволяет добавлять, редактировать, удалять книги,
//искать книги по различным атрибутам, сохранять/загружать библиотеку в файл.

public class Library implements Serializable {
    private static final long serialVersionUID = 1L;

    private final TreeSet<Book> sortedBooks; // сортированные книги для удобного вывода
    private final HashMap<String, Book> booksByIsbn; // быстрый поиск по ISBN


    public Library(){
        // Сортировка сначала по автору, затем по названию книги
        this.sortedBooks=new TreeSet<>(Comparator.comparing(Book::getAuthor).thenComparing(Book::getTitle));
        this.booksByIsbn=new HashMap<>();
    }

    // Возвращает список всех книг в библиотеке
    public List<Book> getLibrary(){
        return new ArrayList<>(sortedBooks);
    }

    // Добавляет книгу, если её ISBN ещё не существует
    public boolean addBook(Book book_){
        if (booksByIsbn.containsKey(book_.getIsbn())) return false;
        booksByIsbn.put(book_.getIsbn(),book_);
        sortedBooks.add(book_);
        return true;
    }

    // Редактирует существующую книгу по ISBN
    public boolean editBook(String isbn_, Book newData_){
        Book existing=booksByIsbn.get(isbn_);
        if(existing==null) return false;

        // Убираем книгу из TreeSet перед изменением, чтобы избежать нарушений сортировки
        sortedBooks.remove(existing);

        existing.setTitle(newData_.getTitle());
        existing.setAuthor(newData_.getAuthor());
        existing.setYear(newData_.getYear());
        existing.setGenres(newData_.getGenres());

        sortedBooks.add(existing);
        return true;
    }

    // Удаляет книгу по ISBN
    public boolean removeBook(String isbn_){
        Book removed = booksByIsbn.remove(isbn_);
        if (removed != null){
            sortedBooks.remove(removed);
            return true;
        }
        return false;
    }

    // Поиск книги по ISBN
    public Book findByIsbn(String isbn_){
        return booksByIsbn.get(isbn_);
    }

    // Поиск книг по автору (частичное совпадение, без учета регистра)
    public List<Book> findByAuthor(String author_){
        String query = author_.toLowerCase();
        return sortedBooks.stream().filter(book -> book.getAuthor().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    // Поиск книг по названию
    public List<Book> findByTitle (String title_){
        String query = title_.toLowerCase();
        return sortedBooks.stream().filter(book -> book.getTitle().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    // Поиск книг по году издания
    public List<Book> findByYear(int year_){
        return sortedBooks.stream().filter(book -> book.getYear()==year_)
                .collect(Collectors.toList());
    }

    // Поиск книг по жанру
    public List<Book>findByGenre(String genre_){
        return sortedBooks.stream().filter(book -> book.getGenres().contains(genre_))
                .collect(Collectors.toList());
    }

    // Вывод всех книг на экран
    public void printLibrary(){
        if (sortedBooks.isEmpty()){
            System.out.println("Библиотека пуста.");
            return;
        }
        sortedBooks.forEach(System.out::println);
    }

    // Очистка библиотеки
    public void clear(){
        booksByIsbn.clear();
        sortedBooks.clear();
    }

    // Сохраняет библиотеку в файл
    public void saveToFile (String filename_) throws IOException{
        try (ObjectOutputStream out=new ObjectOutputStream(new FileOutputStream(filename_))){
            out.writeObject(new ArrayList<>(sortedBooks));
        }
    }

    // Сохраняет указанный список книг в файл
    public void saveToFile(String filename_, List<Book> booksToSave_) throws IOException{
        if (booksToSave_==null||booksToSave_.isEmpty()){
            System.out.println("Список книг пуст, файл не создан.");
            return;
        }
        try (ObjectOutputStream out=new ObjectOutputStream(new FileOutputStream(filename_))){
            out.writeObject(new ArrayList<>(booksToSave_));
        }
    }

    // Загружает книги из файла, с возможностью замены текущей библиотеки
    @SuppressWarnings("unchecked")
    public void loadFromFile(String filename_, boolean replace_) throws IOException, ClassNotFoundException{
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename_))){
            List<Book> loaded = (List<Book>) in.readObject();
            if(replace_)
                clear();
            for (Book book:loaded)
                addBook(book);
        }
    }
}

