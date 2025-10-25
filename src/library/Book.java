package library;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//Класс Book представляет книгу с автором, названием, годом издания, жанрами и уникальным ISBN.
//Реализует Serializable для возможности сохранения/загрузки объектов.
//Сравнение книг и хэш-код основаны на уникальном ISBN.

public class Book implements Serializable {
    private static final long serialVersionUID = 1L;

    private String author;
    private String title;
    private int year;
    private List<String> genres; //список жанров
    private String isbn; //уникальный идентификатор книги

    public Book(String author_, String title_, int year_, List<String>genres_, String isbn_){
        this.author=author_;
        this.title=title_;
        this.year=year_;
        this.genres=new ArrayList<>(genres_);
        this.isbn=isbn_;
    }
    // Конструктор создает новый объект книги.
    // Список жанров копируется, чтобы защитить внутренние данные от изменений извне.

    public String getAuthor(){return author;}
    public void setAuthor(String author_){this.author=author_;}

    public String getTitle(){return title;}
    public void setTitle(String title_){this.title=title_;}

    public int getYear(){return year;}
    public void setYear(int year_){this.year=year_;}

    public List<String> getGenres() {return genres;}
    public void setGenres(List<String>genres_){this.genres=genres_;}

    public String getIsbn(){return isbn;}
    public void setIsbn(String isbn_){this.isbn=isbn_;}

    @Override
    public String toString(){
        return String.format("Автор: %s | Название: %s | Год: %d | Жанры: %s| ISBN: %s",
                author, title, year, String.join(", ", genres), isbn);
    }
    // Форматированный вывод информации о книге: автор, название, год, жанры и ISBN

    @Override
    public boolean equals(Object object_){
        if(this==object_)return true;
        if(object_==null)return false;
        Book book=(Book) object_;
        return Objects.equals(isbn, book.isbn);
    }
    // Сравнение книг основано на ISBN, предполагается, что ISBN уникален для каждой книги.

    @Override
    public int hashCode(){
        return Objects.hash(isbn);
    }
    // Хэш-код книги формируется на основе ISBN,
    // что соответствует реализации equals() и обеспечивает корректную работу в коллекциях.
}

