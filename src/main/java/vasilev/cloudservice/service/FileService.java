package vasilev.cloudservice.service;

import vasilev.cloudservice.entity.FileMeta;
import vasilev.cloudservice.entity.User;
import vasilev.cloudservice.repo.FileMetaRepository;
import vasilev.cloudservice.storage.FileStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private final FileMetaRepository files;
    private final FileStorage storage;

    private String userFolder(User u) {
        return "u_" + u.getId();
    }

    @Transactional
    public void upload(User user, String filename, MultipartFile file) throws IOException {
        long size = storage.save(userFolder(user), filename, file);

        FileMeta meta = files.findFirstByUserAndFilename(user, filename);
        if (meta == null) {
            meta = FileMeta.builder()
                    .user(user)
                    .filename(filename)
                    .sizeBytes(size)
                    .build();
        } else {
            meta.setSizeBytes(size);
        }

        files.save(meta);
    }

    public byte[] download(User user, String filename) throws IOException {
        return storage.load(userFolder(user), filename);
    }

    @Transactional
    public void delete(User user, String filename) throws IOException {
        try {
            storage.delete(userFolder(user), filename);
        } catch (IOException e) {
            log.warn("File not found on disk, skipping delete: {}", filename);
        }

        files.deleteByUserAndFilename(user, filename);
    }

    @Transactional
    public void rename(User user, String filename, String newName) throws IOException {
        FileMeta meta = files.findFirstByUserAndFilename(user, filename);
        if (meta == null) {
            throw new IllegalArgumentException("File not found: " + filename);
        }

        try {
            storage.rename(userFolder(user), filename, newName);
        } catch (IOException e) {
            log.warn("File not found on disk, renaming only DB: {}", filename);
        }

        meta.setFilename(newName);
        files.save(meta);
    }

    public List<FileMeta> list(User user) {
        return files.findByUserOrderByIdDesc(user);
    }
}
