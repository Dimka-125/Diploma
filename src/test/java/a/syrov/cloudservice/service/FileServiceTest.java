package a.syrov.cloudservice.service;

import a.syrov.cloudservice.entity.FileMeta;
import a.syrov.cloudservice.entity.User;
import a.syrov.cloudservice.repo.FileMetaRepository;
import a.syrov.cloudservice.storage.FileStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    FileMetaRepository fileRepo;

    @Mock
    FileStorage storage;

    @InjectMocks
    FileService fileService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder().id(10L).login("user").password("password").build();
    }

    @Test
    void upload_new_createsMeta_andSaves() throws IOException {
        MultipartFile mf = mock(MultipartFile.class);
        when(storage.save("u_10", "a.txt", mf)).thenReturn(123L);
        when(fileRepo.findFirstByUserAndFilename(user, "a.txt")).thenReturn(null);

        fileService.upload(user, "a.txt", mf);

        ArgumentCaptor<FileMeta> captor = ArgumentCaptor.forClass(FileMeta.class);
        verify(fileRepo).save(captor.capture());
        FileMeta meta = captor.getValue();
        assertThat(meta.getUser()).isEqualTo(user);
        assertThat(meta.getFilename()).isEqualTo("a.txt");
        assertThat(meta.getSizeBytes()).isEqualTo(123L);
    }

    @Test
    void upload_existing_updatesSize() throws IOException {
        MultipartFile mf = mock(MultipartFile.class);
        when(storage.save("u_10", "a.txt", mf)).thenReturn(555L);
        FileMeta existed = FileMeta.builder().id(1L).user(user).filename("a.txt").sizeBytes(1L).build();
        when(fileRepo.findFirstByUserAndFilename(user, "a.txt")).thenReturn(existed);

        fileService.upload(user, "a.txt", mf);

        verify(fileRepo).save(existed);
        assertThat(existed.getSizeBytes()).isEqualTo(555L);
    }

    @Test
    void download_ok_returnsBytes() throws IOException {
        byte[] bytes = "hi".getBytes();
        when(storage.load("u_10", "a.txt")).thenReturn(bytes);

        byte[] out = fileService.download(user, "a.txt");

        assertThat(out).isEqualTo(bytes);
        verify(storage).load("u_10", "a.txt");
    }

    @Test
    void delete_ok_callsStorageAndRepo_evenIfFileMissing() throws IOException {
        doThrow(new IOException("not found")).when(storage).delete("u_10", "a.txt");

        fileService.delete(user, "a.txt");

        verify(storage).delete("u_10", "a.txt");
        verify(fileRepo).deleteByUserAndFilename(user, "a.txt");
    }

    @Test
    void rename_metaMissing_throws() {
        when(fileRepo.findFirstByUserAndFilename(user, "a.txt")).thenReturn(null);

        assertThatThrownBy(() -> fileService.rename(user, "a.txt", "b.txt"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("File not found");
        verifyNoInteractions(storage);
    }

    @Test
    void rename_ok_updatesStorageAndDb() throws IOException {
        FileMeta meta = FileMeta.builder().id(1L).user(user).filename("a.txt").sizeBytes(10L).build();
        when(fileRepo.findFirstByUserAndFilename(user, "a.txt")).thenReturn(meta);

        fileService.rename(user, "a.txt", "b.txt");

        verify(storage).rename("u_10", "a.txt", "b.txt");
        assertThat(meta.getFilename()).isEqualTo("b.txt");
        verify(fileRepo).save(meta);
    }

    @Test
    void rename_storageMissing_updatesOnlyDb() throws IOException {
        FileMeta meta = FileMeta.builder().id(1L).user(user).filename("a.txt").sizeBytes(10L).build();
        when(fileRepo.findFirstByUserAndFilename(user, "a.txt")).thenReturn(meta);
        doThrow(new IOException("missing")).when(storage).rename("u_10", "a.txt", "b.txt");

        fileService.rename(user, "a.txt", "b.txt");

        verify(storage).rename("u_10", "a.txt", "b.txt");
        verify(fileRepo).save(meta);
        assertThat(meta.getFilename()).isEqualTo("b.txt");
    }

    @Test
    void list_returnsRepoData() {
        List<FileMeta> data = List.of(
                FileMeta.builder().id(2L).user(user).filename("2").sizeBytes(2).build(),
                FileMeta.builder().id(1L).user(user).filename("1").sizeBytes(1).build()
        );
        when(fileRepo.findByUserOrderByIdDesc(user)).thenReturn(data);

        List<FileMeta> out = fileService.list(user);

        assertThat(out).containsExactlyElementsOf(data);
        verify(fileRepo).findByUserOrderByIdDesc(user);
    }
}
