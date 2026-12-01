package com.inspirecamp7.myspringboot4lab.controller;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookRestController {
    private final BookRepository bookRepository;

    // POST /api/books : 새 도서 등록
    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new BusinessException(ErrorCode.ISBN_DUPLICATE, book.getIsbn());
        }
        return new ResponseEntity<>(bookRepository.save(book), HttpStatus.CREATED);
    }

    // GET /api/books : 모든 도서 조회
    @GetMapping
    public List<Book> getBooks() {
        return bookRepository.findAll();
    }

    // GET /api/books/{id} : ID로 특정 도서 조회 - Optional의 map() / orElse() 사용
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        return bookRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/books/isbn/{isbn}/ : ISBN으로 도서 조회 - BusinessException 사용
    @GetMapping({"/isbn/{isbn}", "/isbn/{isbn}/"})
    public Book getBookByIsbn(@PathVariable String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Book", "ISBN", isbn));
    }

    // PUT /api/books/{id} : 도서 정보 수정
    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book bookDetail) {
        Book book = getExistBook(id);
        bookRepository.findByIsbn(bookDetail.getIsbn())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BusinessException(ErrorCode.ISBN_DUPLICATE, bookDetail.getIsbn());
                });
        book.setTitle(bookDetail.getTitle());
        book.setAuthor(bookDetail.getAuthor());
        book.setIsbn(bookDetail.getIsbn());
        book.setPrice(bookDetail.getPrice());
        book.setPublishDate(bookDetail.getPublishDate());
        return bookRepository.save(book);
    }

    // DELETE /api/books/{id} : 도서 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBook(@PathVariable Long id) {
        Book book = getExistBook(id);
        bookRepository.delete(book);
        return ResponseEntity.ok("ID = " + id + " Book이 삭제 되었습니다.");
    }

    private Book getExistBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Book", "id", id));
    }
}
