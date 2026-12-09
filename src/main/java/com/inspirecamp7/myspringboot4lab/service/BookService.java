package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookDetailRepository;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final BookDetailRepository bookDetailRepository;

    public List<BookDTO.Response> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    public BookDTO.Response getBookById(Long id) {
        Book book = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Book", "id", id));
        return BookDTO.Response.fromEntity(book);
    }

    public BookDTO.Response getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbnWithBookDetail(isbn)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Book", "ISBN", isbn));
        return BookDTO.Response.fromEntity(book);
    }

    public List<BookDTO.Response> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    public List<BookDTO.Response> getBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    @Transactional
    public BookDTO.Response createBook(BookDTO.Request request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(ErrorCode.ISBN_DUPLICATE, request.getIsbn());
        }

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .build();

        BookDTO.BookDetailDTO detailRequest = request.getDetailRequest();
        if (detailRequest != null) {
            BookDetail bookDetail = BookDetail.builder()
                    .description(detailRequest.getDescription())
                    .language(detailRequest.getLanguage())
                    .pageCount(detailRequest.getPageCount())
                    .publisher(detailRequest.getPublisher())
                    .coverImageUrl(detailRequest.getCoverImageUrl())
                    .edition(detailRequest.getEdition())
                    .book(book)
                    .build();
            // 양쪽 모두 연결해야 cascade 로 함께 저장되고, 저장 직후 응답에도 상세 정보가 담긴다
            book.setBookDetail(bookDetail);
        }

        return BookDTO.Response.fromEntity(bookRepository.save(book));
    }

    // PUT : 전체 수정. 트랜잭션이 끝날 때 변경 감지(Dirty Checking)로 update 된다.
    @Transactional
    public BookDTO.Response updateBook(Long id, BookDTO.Request request) {
        Book book = getExistBookWithDetail(id);
        checkIsbnDuplicate(book, request.getIsbn());

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setPublishDate(request.getPublishDate());

        BookDTO.BookDetailDTO detailRequest = request.getDetailRequest();
        if (detailRequest != null) {
            BookDetail bookDetail = getOrCreateBookDetail(book);
            bookDetail.setDescription(detailRequest.getDescription());
            bookDetail.setLanguage(detailRequest.getLanguage());
            bookDetail.setPageCount(detailRequest.getPageCount());
            bookDetail.setPublisher(detailRequest.getPublisher());
            bookDetail.setCoverImageUrl(detailRequest.getCoverImageUrl());
            bookDetail.setEdition(detailRequest.getEdition());
        }

        return BookDTO.Response.fromEntity(book);
    }

    // [선택] PATCH : 값이 들어온 필드만 수정하고, 나머지는 기존 값을 유지한다
    @Transactional
    public BookDTO.Response patchBook(Long id, BookDTO.PatchRequest request) {
        Book book = getExistBookWithDetail(id);

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }
        if (request.getIsbn() != null) {
            checkIsbnDuplicate(book, request.getIsbn());
            book.setIsbn(request.getIsbn());
        }
        if (request.getPrice() != null) {
            book.setPrice(request.getPrice());
        }
        if (request.getPublishDate() != null) {
            book.setPublishDate(request.getPublishDate());
        }
        if (request.getDetailRequest() != null) {
            applyDetailPatch(getOrCreateBookDetail(book), request.getDetailRequest());
        }

        return BookDTO.Response.fromEntity(book);
    }

    // [선택] PATCH /detail : BookDetail 의 일부 필드만 수정한다
    @Transactional
    public BookDTO.Response patchBookDetail(Long id, BookDTO.BookDetailPatchRequest request) {
        Book book = getExistBookWithDetail(id);
        applyDetailPatch(getOrCreateBookDetail(book), request);
        return BookDTO.Response.fromEntity(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        // cascade = ALL 이므로 BookDetail 도 함께 삭제된다
        bookRepository.delete(getExistBookWithDetail(id));
    }

    private Book getExistBookWithDetail(Long id) {
        return bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Book", "id", id));
    }

    // ISBN 을 바꾸지 않으면 검사하지 않고, 다른 책이 이미 쓰는 ISBN 으로 바꾸려 할 때만 409 로 막는다
    private void checkIsbnDuplicate(Book book, String newIsbn) {
        if (!book.getIsbn().equals(newIsbn) && bookRepository.existsByIsbn(newIsbn)) {
            throw new BusinessException(ErrorCode.ISBN_DUPLICATE, newIsbn);
        }
    }

    // 상세 정보가 없던 책이면 새로 만들어 연결한다.
    // 바로 save 해야 id 가 생겨서 응답에 detail.id 가 null 로 나가지 않는다
    private BookDetail getOrCreateBookDetail(Book book) {
        if (book.getBookDetail() == null) {
            BookDetail bookDetail = bookDetailRepository.save(BookDetail.builder().book(book).build());
            book.setBookDetail(bookDetail);
        }
        return book.getBookDetail();
    }

    private void applyDetailPatch(BookDetail bookDetail, BookDTO.BookDetailPatchRequest request) {
        if (request.getDescription() != null) {
            bookDetail.setDescription(request.getDescription());
        }
        if (request.getLanguage() != null) {
            bookDetail.setLanguage(request.getLanguage());
        }
        if (request.getPageCount() != null) {
            bookDetail.setPageCount(request.getPageCount());
        }
        if (request.getPublisher() != null) {
            bookDetail.setPublisher(request.getPublisher());
        }
        if (request.getCoverImageUrl() != null) {
            bookDetail.setCoverImageUrl(request.getCoverImageUrl());
        }
        if (request.getEdition() != null) {
            bookDetail.setEdition(request.getEdition());
        }
    }
}
