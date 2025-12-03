package io.spring.application.article;

import io.spring.application.ArticleQueryService;
import io.spring.application.CommentQueryService;
import io.spring.application.data.ArticleData;
import io.spring.application.data.CommentData;
import io.spring.core.article.Article;
import io.spring.core.article.ArticleRepository;
import io.spring.core.comment.Comment;
import io.spring.core.comment.CommentRepository;
import io.spring.core.favorite.ArticleFavorite;
import io.spring.core.favorite.ArticleFavoriteRepository;
import io.spring.core.user.User;
import io.spring.core.user.UserRepository;
import io.spring.infrastructure.DbTestBase;
import io.spring.infrastructure.repository.MyBatisArticleFavoriteRepository;
import io.spring.infrastructure.repository.MyBatisArticleRepository;
import io.spring.infrastructure.repository.MyBatisCommentRepository;
import io.spring.infrastructure.repository.MyBatisUserRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.joda.time.DateTime;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@Import({
        ArticleQueryService.class,
        CommentQueryService.class,
        MyBatisUserRepository.class,
        MyBatisArticleRepository.class,
        MyBatisCommentRepository.class,
        MyBatisArticleFavoriteRepository.class
})
public class ArticleCommentAndFavoriteIntegrationTest extends DbTestBase {

    @Autowired private UserRepository userRepository;

    @Autowired private ArticleRepository articleRepository;

    @Autowired private CommentRepository commentRepository;

    @Autowired private ArticleFavoriteRepository articleFavoriteRepository;

    @Autowired private ArticleQueryService articleQueryService;

    @Autowired private CommentQueryService commentQueryService;

    private User author;
    private User commenterAndFavoriter;
    private Article article;

    @BeforeEach
    public void setUp() {
        // cria usuários
        author = new User("author@test.com", "author", "123", "", "");
        commenterAndFavoriter = new User("userb@test.com", "userb", "123", "", "");
        userRepository.save(author);
        userRepository.save(commenterAndFavoriter);

        // cria artigo
        article =
                new Article(
                        "integration test article",
                        "description",
                        "body",
                        Arrays.asList("java", "spring"),
                        author.getId(),
                        new DateTime());
        articleRepository.save(article);

        // cria comentário do usuário B
        Comment comment =
                new Comment("nice article", commenterAndFavoriter.getId(), article.getId());
        commentRepository.save(comment);

        // cria favorito do usuário B
        ArticleFavorite favorite =
                new ArticleFavorite(article.getId(), commenterAndFavoriter.getId());
        articleFavoriteRepository.save(favorite);
    }

    @Test
    public void should_return_comment_and_favorite_for_article_for_user_b() {
        // consulta comentários do artigo para o usuário B
        List<CommentData> comments =
                commentQueryService.findByArticleId(article.getId(), commenterAndFavoriter);
        Assertions.assertEquals(1, comments.size());
        Assertions.assertEquals("nice article", comments.get(0).getBody());
        Assertions.assertEquals(commenterAndFavoriter.getUsername(),
                comments.get(0).getProfileData().getUsername());

        // consulta artigo para o usuário B (que favoritou)
        Optional<ArticleData> optional =
                articleQueryService.findBySlug(article.getSlug(), commenterAndFavoriter);
        Assertions.assertTrue(optional.isPresent());

        ArticleData articleData = optional.get();
        Assertions.assertEquals(1, articleData.getFavoritesCount());
        Assertions.assertTrue(articleData.isFavorited());
    }

    @Test
    public void should_return_same_favorite_count_but_not_favorited_for_author() {
        // consulta artigo para o autor (que não favoritou)
        Optional<ArticleData> optional =
                articleQueryService.findBySlug(article.getSlug(), author);
        Assertions.assertTrue(optional.isPresent());

        ArticleData articleData = optional.get();
        Assertions.assertEquals(1, articleData.getFavoritesCount());
        Assertions.assertFalse(articleData.isFavorited());
    }
}
