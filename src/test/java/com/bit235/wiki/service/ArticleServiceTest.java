package com.bit235.wiki.service;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * JUnit tests for the article rules: creating an article, rejecting invalid
 * input and building the short preview used on the home page.
 */
@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private CategoryRepository categoryRepository;

    private ArticleService articleService;

    private final Category history = new Category("History", "Events that shaped the modern world.");

    @BeforeEach
    void setUp() {
        articleService = new ArticleService(articleRepository, categoryRepository);
    }

    @Test
    @DisplayName("save() creates an article, trims the title and stamps today's date")
    void saveCreatesNewArticle() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(history));
        when(articleRepository.save(any(Article.class))).thenAnswer(call -> call.getArgument(0));

        Article saved = articleService.save(null,
                "   American Revolution   ",
                "The American Revolution was an ideological and political revolution.",
                1L);

        assertEquals("American Revolution", saved.getTitle());
        assertEquals(LocalDate.now(), saved.getCreatedDate());
        assertSame(history, saved.getCategory());
    }

    @Test
    @DisplayName("save() rejects a title that is too short")
    void saveRejectsShortTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> articleService.save(null, "Hi", "A perfectly long enough content body.", 1L));
    }

    @Test
    @DisplayName("save() rejects content that is too short")
    void saveRejectsShortContent() {
        assertThrows(IllegalArgumentException.class,
                () -> articleService.save(null, "Valid title", "too short", 1L));
    }

    @Test
    @DisplayName("save() rejects a category that does not exist")
    void saveRejectsUnknownCategory() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> articleService.save(null, "Valid title", "A perfectly long enough content body.", 99L));
    }

    @Test
    @DisplayName("preview() shortens long content and keeps short content intact")
    void previewShortensLongContent() {
        Article longArticle = new Article("Long", "x".repeat(300), LocalDate.now(), history);
        Article shortArticle = new Article("Short", "Only a few words.", LocalDate.now(), history);

        assertEquals(153, longArticle.preview(150).length()); // 150 characters + "..."
        assertTrueEndsWithDots(longArticle.preview(150));
        assertEquals("Only a few words.", shortArticle.preview(150));
    }

    private void assertTrueEndsWithDots(String value) {
        assertEquals("...", value.substring(value.length() - 3));
    }
}