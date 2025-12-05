package vasilev.cloudservice.it;

import vasilev.cloudservice.CloudServiceApplication;
import vasilev.cloudservice.entity.User;
import vasilev.cloudservice.repo.UserRepository;
import vasilev.cloudservice.storage.FileStorage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//Интеграционный сквозной тест

@SpringBootTest(classes = CloudServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class CloudApiIT extends PostgreSqlContainerBase {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @Autowired UserRepository users;

    private String token;

    @TestConfiguration
    static class TestStorageConfig {

        @Bean
        @Primary
        FileStorage fileStorage() {
            try {
                Path tempRoot = Files.createTempDirectory("cloud-it-");
                return new FileStorage(tempRoot.toString());
            } catch (IOException e) {
                throw new RuntimeException("Cannot create temp storage dir", e);
            }
        }
    }

    @BeforeEach
    void initUserAndLogin() throws Exception {
        // гарантируем наличие пользователя
        users.findByLogin("user").orElseGet(() ->
                users.save(User.builder().login("user").password("password").build())
        );

        var resp = mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"user\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = om.readTree(resp.getResponse().getContentAsByteArray());
        token = json.get("auth-token").asText();
        assertThat(token).isNotBlank();
    }

    @Test
    void fullFlow_upload_list_rename_download_delete() throws Exception {
        // 1) upload
        MockMultipartFile mf = new MockMultipartFile(
                "file", "hello.txt", "text/plain", "hi".getBytes()
        );

        mvc.perform(multipart("/file")
                        .file(mf)
                        .param("filename", "test.txt")
                        .header("auth-token", "Bearer " + token))
                .andExpect(status().isOk());

        // 2) list
        var listResp = mvc.perform(get("/list")
                        .param("limit", "10")
                        .header("auth-token", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(listResp.getResponse().getContentAsString())
                .contains("test.txt");

        // 3) rename (JSON-тело)
        mvc.perform(put("/file")
                        .param("filename", "test.txt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"renamed.txt\"}")
                        .header("auth-token", "Bearer " + token))
                .andExpect(status().isOk());

        // 4) download renamed.txt
        mvc.perform(get("/file")
                        .param("filename", "renamed.txt")
                        .header("auth-token", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().bytes("hi".getBytes()));

        // 5) delete
        mvc.perform(delete("/file")
                        .param("filename", "renamed.txt")
                        .header("auth-token", "Bearer " + token))
                .andExpect(status().isOk());

        // 6) list -> пусто
        var listAfter = mvc.perform(get("/list")
                        .param("limit", "10")
                        .header("auth-token", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(listAfter.getResponse().getContentAsString())
                .doesNotContain("renamed.txt");
    }
}
