package io.spring.api;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.hamcrest.core.IsEqual.equalTo;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserArticleCommentFavoriteSystemTest {

    @Autowired private MockMvc mvc;

    @BeforeEach
    public void setUp() {
        RestAssuredMockMvc.mockMvc(mvc);
    }

    @Test
    public void should_execute_full_user_journey_with_article_comment_and_favorite() {
        // 1. Usuário A: registro
        Map<String, Object> userARegister =
                new HashMap<String, Object>() {
                    {
                        put(
                                "user",
                                new HashMap<String, Object>() {
                                    {
                                        put("email", "usera@test.com");
                                        put("username", "usera");
                                        put("password", "password");
                                    }
                                });
                    }
                };

        String tokenA =
                given()
                        .contentType("application/json")
                        .body(userARegister)
                        .when()
                        .post("/users")
                        .then()
                        .statusCode(201)
                        .extract()
                        .path("user.token");

        // 2. Usuário A: criação de artigo
        Map<String, Object> articleParam =
                new HashMap<String, Object>() {
                    {
                        put(
                                "article",
                                new HashMap<String, Object>() {
                                    {
                                        put("title", "System test article");
                                        put("description", "integration of full journey");
                                        put("body", "article body");
                                        put("tagList", new String[] {"java", "spring"});
                                    }
                                });
                    }
                };

        String slug =
                given()
                        .contentType("application/json")
                        .header("Authorization", "Token " + tokenA)
                        .body(articleParam)
                        .when()
                        .post("/articles")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("article.slug");

        // 3. Usuário B: registro
        Map<String, Object> userBRegister =
                new HashMap<String, Object>() {
                    {
                        put(
                                "user",
                                new HashMap<String, Object>() {
                                    {
                                        put("email", "userb@test.com");
                                        put("username", "userb");
                                        put("password", "password");
                                    }
                                });
                    }
                };

        String tokenB =
                given()
                        .contentType("application/json")
                        .body(userBRegister)
                        .when()
                        .post("/users")
                        .then()
                        .statusCode(201)
                        .extract()
                        .path("user.token");

        // 4. Usuário B: adiciona comentário
        Map<String, Object> commentParam =
                new HashMap<String, Object>() {
                    {
                        put(
                                "comment",
                                new HashMap<String, Object>() {
                                    {
                                        put("body", "nice article");
                                    }
                                });
                    }
                };

        given()
                .contentType("application/json")
                .header("Authorization", "Token " + tokenB)
                .body(commentParam)
                .when()
                .post("/articles/{slug}/comments", slug)
                .then()
                .statusCode(201)
                .body("comment.body", equalTo("nice article"));

        // 5. Usuário B: favorita o artigo
        given()
                .contentType("application/json")
                .header("Authorization", "Token " + tokenB)
                .when()
                .post("/articles/{slug}/favorite", slug)
                .then()
                .statusCode(200)
                .body("article.favorited", equalTo(true))
                .body("article.favoritesCount", equalTo(1));

        // 6. Usuário A: consulta artigo
        given()
                .contentType("application/json")
                .header("Authorization", "Token " + tokenA)
                .when()
                .get("/articles/{slug}", slug)
                .then()
                .statusCode(200)
                .body("article.favoritesCount", equalTo(1))
                .body("article.favorited", equalTo(false));

        // 7. Usuário B: consulta artigo
        given()
                .contentType("application/json")
                .header("Authorization", "Token " + tokenB)
                .when()
                .get("/articles/{slug}", slug)
                .then()
                .statusCode(200)
                .body("article.favoritesCount", equalTo(1))
                .body("article.favorited", equalTo(true));
    }
}
