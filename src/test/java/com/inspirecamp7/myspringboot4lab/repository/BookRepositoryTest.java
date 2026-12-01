package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

// 각 테스트는 트랜잭션 안에서 실행되고 끝나면 Rollback 되므로 lab_db의 실제 데이터는 바뀌지 않는다.
@SpringBootTest
@Transactional
class BookRepositoryTest {
    @Autowired
    BookRepository bookRepository;

    Book book1;
    Book book2;

    @BeforeEach
    void setUp() {
        // Postman 등으로 미리 넣어 둔 같은 ISBN 데이터와 Unique 제약이 충돌하지 않도록 비운다 (Rollback 됨)
        bookRepository.deleteAllInBatch();

        book1 = Book.builder()
                .title("스프링 부트 입문")
                .author("홍길동")
                .isbn("9788956746425")
                .price(30000)
                .publishDate(LocalDate.of(2025, 5, 7))
                .build();
        book2 = Book.builder()
                .title("JPA 프로그래밍")
                .author("박둘리")
                .isbn("9788956746432")
                .price(35000)
                .publishDate(LocalDate.of(2025, 4, 30))
                .build();
    }

    @Test
    void testCreateBook() {
        Book savedBook = bookRepository.save(book1);

        assertThat(savedBook.getId()).isNotNull();
        assertThat(savedBook.getTitle()).isEqualTo("스프링 부트 입문");
        assertThat(savedBook.getAuthor()).isEqualTo("홍길동");
        assertThat(savedBook.getIsbn()).isEqualTo("9788956746425");
        assertThat(savedBook.getPrice()).isEqualTo(30000);
        assertThat(savedBook.getPublishDate()).isEqualTo(LocalDate.of(2025, 5, 7));
    }

    @Test
    void testFindByIsbn() {
        bookRepository.save(book1);
        bookRepository.save(book2);

        Optional<Book> foundBook = bookRepository.findByIsbn("9788956746432");

        assertThat(foundBook).isPresent();
        assertThat(foundBook.get().getTitle()).isEqualTo("JPA 프로그래밍");
        assertThat(bookRepository.findByIsbn("0000000000000")).isEmpty();
    }

    @Test
    void testFindByAuthor() {
        bookRepository.save(book1);
        bookRepository.save(book2);

        List<Book> books = bookRepository.findByAuthor("홍길동");

        assertThat(books).hasSize(1);
        assertThat(books.get(0).getIsbn()).isEqualTo("9788956746425");
    }

    @Test
    void testUpdateBook() {
        Book savedBook = bookRepository.save(book1);

        savedBook.setPrice(32000);
        savedBook.setTitle("스프링 부트 입문 2판");
        bookRepository.flush();

        Book updatedBook = bookRepository.findById(savedBook.getId()).orElseThrow();
        assertThat(updatedBook.getPrice()).isEqualTo(32000);
        assertThat(updatedBook.getTitle()).isEqualTo("스프링 부트 입문 2판");
    }

    @Test
    void testDeleteBook() {
        Book savedBook = bookRepository.save(book2);

        bookRepository.delete(savedBook);
        bookRepository.flush();

        assertThat(bookRepository.findById(savedBook.getId())).isEmpty();
        assertThat(bookRepository.findByIsbn("9788956746432")).isEmpty();
    }
}
