package com.literalura.literalura;

import com.literalura.literalura.dto.BookDTO;
import com.literalura.literalura.model.Author;
import com.literalura.literalura.model.Book;
import com.literalura.literalura.repository.AuthorRepository;
import com.literalura.literalura.repository.BookRepository;
import com.literalura.literalura.service.GutendexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@SpringBootApplication
public class LiteraluraApplication implements CommandLineRunner {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private GutendexService gutendexService;

    public static void main(String[] args) {
        SpringApplication.run(LiteraluraApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        int option = -1;

        while (option != 0) {
            System.out.println("Escolha uma opção:");
            System.out.println("1 - Buscar livro pelo título");
            System.out.println("2 - Listar livros registrados");
            System.out.println("3 - Listar autores registrados");
            System.out.println("4 - Listar autores vivos em um determinado ano");
            System.out.println("5 - Listar livros em um determinado idioma");
            System.out.println("0 - Sair");

            option = scanner.nextInt();
            scanner.nextLine();

            switch (option) {
                case 1:
                    searchBookByTitle(scanner);
                    break;
                case 2:
                    listRegisteredBooks();
                    break;
                case 3:
                    listRegisteredAuthors();
                    break;
                case 4:
                    listAuthorsAliveInYear(scanner);
                    break;
                case 5:
                    listBooksByLanguage(scanner);
                    break;
                case 0:
                    System.out.println("Saindo...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private void searchBookByTitle(Scanner scanner) {
        System.out.println("Digite o título do livro:");
        String title = scanner.nextLine();
        try {
            List<BookDTO> bookDTOs = gutendexService.searchBooks(title);
            if (bookDTOs.isEmpty()) {
                System.out.println("Livro não encontrado.");
                return;
            }

            BookDTO bookDTO = bookDTOs.get(0);
            Book book = new Book();
            book.setTitle(bookDTO.title());
            book.setLanguage(bookDTO.languages().get(0));
            book.setDownloadCount(bookDTO.downloadCount());

            if (bookDTO.authors() != null && !bookDTO.authors().isEmpty()) {
                String authorName = bookDTO.authors().get(0).name();
                Optional<Author> existingAuthor = authorRepository.findByNameContainingIgnoreCase(authorName);

                Author author;
                if (existingAuthor.isPresent()) {
                    author = existingAuthor.get();
                } else {
                    author = new Author();
                    author.setName(authorName);
                    author.setBirthYear(bookDTO.authors().get(0).birthYear());
                    author.setDeathYear(bookDTO.authors().get(0).deathYear());
                    authorRepository.save(author);
                }
                book.setAuthor(author);
            }

            bookRepository.save(book);
            System.out.println("Livro salvo com sucesso: " + book);

        } catch (Exception e) {
            System.out.println("Erro ao buscar o livro: " + e.getMessage());
        }
    }

    private void listRegisteredBooks() {
        List<Book> books = bookRepository.findAll();
        if (books.isEmpty()) {
            System.out.println("Nenhum livro registrado.");
        } else {
            books.forEach(System.out::println);
        }
    }

    private void listRegisteredAuthors() {
        List<Author> authors = authorRepository.findAll();
        if (authors.isEmpty()) {
            System.out.println("Nenhum autor registrado.");
        } else {
            authors.forEach(System.out::println);
        }
    }

    private void listAuthorsAliveInYear(Scanner scanner) {
        System.out.println("Digite o ano:");
        int year = scanner.nextInt();
        scanner.nextLine();
        List<Author> authors = authorRepository.findAuthorsAliveInYear(year);
        if (authors.isEmpty()) {
            System.out.println("Nenhum autor vivo encontrado nesse ano.");
        } else {
            authors.forEach(System.out::println);
        }
    }

    private void listBooksByLanguage(Scanner scanner) {
        System.out.println("Digite o idioma (ex: en, pt, es, fr):");
        String language = scanner.nextLine();
        List<Book> books = bookRepository.findByLanguage(language);
        if (books.isEmpty()) {
            System.out.println("Nenhum livro encontrado nesse idioma.");
        } else {
            books.forEach(System.out::println);
        }
    }
}
