package vasilev.cloudservice.it;

import vasilev.cloudservice.entity.FileMeta;
import vasilev.cloudservice.entity.User;
import vasilev.cloudservice.repo.FileMetaRepository;
import vasilev.cloudservice.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

//Интеграционный тест с использованием настоящей MySQL через Testcontainers

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FileMetaRepositoryIT extends PostgreSqlContainerBase {

    @Autowired
    private FileMetaRepository fileRepo;

    @Autowired
    private UserRepository userRepo;

    private User user;

    @BeforeEach
    void setup() {
        user = userRepo.findByLogin("user")
                .orElseGet(() -> userRepo.save(
                        User.builder()
                                .login("user")
                                .password("password")
                                .build()
                ));
    }

    @Test
    void testSaveAndFindByUser() {
        // given
        FileMeta meta = FileMeta.builder()
                .user(user)
                .filename("test.txt")
                .sizeBytes(1234)
                .build();

        fileRepo.save(meta);

        // when
        List<FileMeta> files = fileRepo.findByUserOrderByIdDesc(user);

        // then
        assertThat(files).hasSize(1);
        assertThat(files.get(0).getFilename()).isEqualTo("test.txt");
    }

    @Test
    void testExistsAndDeleteByUserAndFilename() {
        // given
        FileMeta meta = FileMeta.builder()
                .user(user)
                .filename("delete_me.txt")
                .sizeBytes(500)
                .build();

        fileRepo.save(meta);

        // when
        boolean exists = fileRepo.existsByUserAndFilename(user, "delete_me.txt");

        // then
        assertThat(exists).isTrue();

        // when delete
        fileRepo.deleteByUserAndFilename(user, "delete_me.txt");

        // then
        assertThat(fileRepo.existsByUserAndFilename(user, "delete_me.txt")).isFalse();
    }

    @Test
    void testFindFirstByUserAndFilename() {
        // given
        fileRepo.save(FileMeta.builder()
                .user(user)
                .filename("sample.txt")
                .sizeBytes(321)
                .build());

        // when
        FileMeta found = fileRepo.findFirstByUserAndFilename(user, "sample.txt");

        // then
        assertThat(found).isNotNull();
        assertThat(found.getFilename()).isEqualTo("sample.txt");
    }
}
