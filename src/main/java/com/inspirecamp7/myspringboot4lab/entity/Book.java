package com.inspirecamp7.myspringboot4lab.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

// @Data 대신 @Getter @Setter 를 쓴다.
// Book <-> BookDetail 양방향 관계에서 @Data 의 toString(), equals(), hashCode() 는 서로를 계속 호출해 StackOverflowError 가 난다.
@Entity
@Table(name = "books")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(unique = true, nullable = false)
    private String isbn;

    private LocalDate publishDate;

    private Integer price;

    // mappedBy = "book" : 외래 키(book_id)는 BookDetail 이 가지므로 Book 은 관계의 주인이 아니다.
    // cascade = ALL : Book 을 저장/삭제하면 BookDetail 도 함께 저장/삭제된다.
    @OneToOne(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private BookDetail bookDetail;
}
