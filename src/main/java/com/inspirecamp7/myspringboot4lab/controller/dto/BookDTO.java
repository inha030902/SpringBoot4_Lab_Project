package com.inspirecamp7.myspringboot4lab.controller.dto;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

public class BookDTO {

    // 도서 생성 요청 DTO
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookCreateRequest {
        @NotBlank(message = "제목은 필수 입력값입니다.")
        @Size(max = 200, message = "제목은 200자를 넘을 수 없습니다.")
        private String title;

        @NotBlank(message = "저자는 필수 입력값입니다.")
        @Size(max = 100, message = "저자는 100자를 넘을 수 없습니다.")
        private String author;

        @NotBlank(message = "ISBN은 필수 입력값입니다.")
        @Pattern(regexp = "^\\d{10}(\\d{3})?$", message = "ISBN은 숫자 10자리 또는 13자리여야 합니다.")
        private String isbn;

        @NotNull(message = "가격은 필수 입력값입니다.")
        @PositiveOrZero(message = "가격은 0 이상이어야 합니다.")
        private Integer price;

        @NotNull(message = "출판일자는 필수 입력값입니다.")
        private LocalDate publishDate;

        public Book toEntity() {
            return Book.builder()
                    .title(title)
                    .author(author)
                    .isbn(isbn)
                    .price(price)
                    .publishDate(publishDate)
                    .build();
        }
    }

    // 도서 수정 요청 DTO - 값이 들어온 필드만 수정하므로 모든 필드가 선택 입력이다
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookUpdateRequest {
        @Pattern(regexp = ".*\\S.*", message = "제목은 공백일 수 없습니다.")
        @Size(max = 200, message = "제목은 200자를 넘을 수 없습니다.")
        private String title;

        @Pattern(regexp = ".*\\S.*", message = "저자는 공백일 수 없습니다.")
        @Size(max = 100, message = "저자는 100자를 넘을 수 없습니다.")
        private String author;

        @PositiveOrZero(message = "가격은 0 이상이어야 합니다.")
        private Integer price;

        private LocalDate publishDate;
    }

    // 클라이언트에게 반환하는 도서 정보 DTO
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookResponse {
        private Long id;
        private String title;
        private String author;
        private String isbn;
        private Integer price;
        private LocalDate publishDate;

        public static BookResponse fromEntity(Book book) {
            return BookResponse.builder()
                    .id(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .isbn(book.getIsbn())
                    .price(book.getPrice())
                    .publishDate(book.getPublishDate())
                    .build();
        }
    }
}
