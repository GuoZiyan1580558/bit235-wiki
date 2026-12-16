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

    @Test
    @DisplayName("recordView() adds one view and saves the article again")
    void recordViewIncrementsTheCounter() {
        Article article = new Article("Mars", "Mars is the fourth planet from the Sun.", LocalDate.now(), history);
        when(articleRepository.findById(7L)).thenReturn(Optional.of(article));
        when(articleRepository.save(any(Article.class))).thenAnswer(call -> call.getArgument(0));

        Article updated = articleService.recordView(7L);

        assertEquals(1, updated.getViews());
        assertEquals(1, article.getViews());
    }

    @Test
    @DisplayName("searchPage() returns six articles per page and clamps the page number")
    void searchPageSplitsTheList() {
        java.util.List<Article> all = new java.util.ArrayList<>();
        for (int i = 0; i < 14; i++) {
            all.add(new Article("Article " + i, "Body number " + i + " with enough text.", LocalDate.now(), history));
        }
        when(articleRepository.findAllByOrderByCreatedDateDesc()).thenReturn(all);

        PageResult<Article> first = articleService.searchPage(null, null, 1, 6);
        PageResult<Article> last = articleService.searchPage(null, null, 99, 6);

        assertEquals(6, first.items().size());
        assertEquals(3, first.totalPages());
        assertEquals(14, first.totalItems());
        assertEquals(2, last.items().size());   // page 3 holds the remaining two
        assertEquals(3, last.page());           // page 99 is clamped to the last page
    }

    @Test
    @DisplayName("search() matches title, content and category name, ignoring case")
    void searchMatchesSeveralFields() {
        Article byTitle = new Article("SQL basics", "Querying tables.", LocalDate.now(), history);
        Article byContent = new Article("Planets", "This mentions sql in the body.", LocalDate.now(), history);
        Article byCategory = new Article("Ancient Rome", "An empire.", LocalDate.now(),
                new Category("OOP", "Objects."));
        when(articleRepository.findAllByOrderByCreatedDateDesc())
                .thenReturn(java.util.List.of(byTitle, byContent, byCategory));

        java.util.List<Article> hits = articleService.search("SQL", null);

        assertEquals(2, hits.size());
        assertEquals(1, articleService.search("oop", null).size());
    }
}