package vasilev.cloudservice.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

@Component
public class FileStorage {

    private final Path root;

    public FileStorage(@Value("${storage.location}") String location) throws IOException {
        this.root = Paths.get(location);
        Files.createDirectories(this.root);
    }

    public long save(String userFolder, String filename, MultipartFile file) throws IOException {
        Path dir = root.resolve(userFolder);
        Files.createDirectories(dir);
        Path target = dir.resolve(filename).normalize();
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return Files.size(target);
    }

    public byte[] load(String userFolder, String filename) throws IOException {
        Path path = root.resolve(userFolder).resolve(filename).normalize();
        return Files.readAllBytes(path);
    }

    public void delete(String userFolder, String filename) throws IOException {
        Path path = root.resolve(userFolder).resolve(filename).normalize();
        Files.deleteIfExists(path);
    }

    public void rename(String userFolder, String oldName, String newName) throws IOException {
        Path dir = root.resolve(userFolder);
        Files.move(dir.resolve(oldName), dir.resolve(newName), StandardCopyOption.REPLACE_EXISTING);
    }

    public void deleteAllUserFiles(String userFolder) throws IOException {
        FileSystemUtils.deleteRecursively(root.resolve(userFolder));
    }
}
