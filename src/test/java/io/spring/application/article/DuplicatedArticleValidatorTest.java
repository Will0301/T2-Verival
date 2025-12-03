package io.spring.application.article;

import static org.mockito.Mockito.when;

import io.spring.application.ArticleQueryService;
import io.spring.application.data.ArticleData;
import java.lang.reflect.Field;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class DuplicatedArticleValidatorTest {

    @Mock
    private ArticleQueryService articleQueryService;

    private DuplicatedArticleValidator validator;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        validator = new DuplicatedArticleValidator();

        Field field = DuplicatedArticleValidator.class.getDeclaredField("articleQueryService");
        field.setAccessible(true);
        field.set(validator, articleQueryService);
    }

    @Test
    public void should_be_valid_when_article_slug_does_not_exist() {
        when(articleQueryService.findBySlug(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(Optional.empty());

        boolean valid = validator.isValid("Some new title", null);

        Assertions.assertTrue(valid);
    }

    @Test
    public void should_be_invalid_when_article_slug_already_exists() {
        // arrange: já existe artigo com o slug gerado
        when(articleQueryService.findBySlug(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(Optional.of(org.mockito.Mockito.mock(ArticleData.class)));

        boolean valid = validator.isValid("Some new title", null);
        Assertions.assertFalse(valid);
    }
}
