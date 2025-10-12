package a.syrov.cloudservice.controller;

import a.syrov.cloudservice.dto.ErrorResponse;
import a.syrov.cloudservice.entity.User;
import a.syrov.cloudservice.service.AuthService;
import a.syrov.cloudservice.service.FileService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class FileController {

    private final AuthService auth;
    private final FileService files;

    // === Upload ===
    @PostMapping("/file")
    public ResponseEntity<?> upload(@RequestParam("filename") String filename,
                                    @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            var authn = SecurityContextHolder.getContext().getAuthentication();
            String login = (String) authn.getPrincipal();
            User u = auth.getByLogin(login);

            if (file == null || file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ErrorResponse("Error input data", 400));
            }

            files.upload(u, filename, file);
            System.out.println(">>> FILE UPLOAD user=" + login + " file=" + filename);
            return ResponseEntity.ok().build();

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Unauthorized error", 401));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error upload file", 500));
        }
    }

    // === Download ===
    @GetMapping("/file")
    public ResponseEntity<?> download(@RequestParam("filename") String filename) {
        try {
            var authn = SecurityContextHolder.getContext().getAuthentication();
            String login = (String) authn.getPrincipal();
            User u = auth.getByLogin(login);

            byte[] data = files.download(u, filename);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Unauthorized error", 401));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error upload file", 500));
        }
    }

    // === Delete ===
    @DeleteMapping("/file")
    public ResponseEntity<?> delete(@RequestParam("filename") String filename) {
        try {
            var authn = SecurityContextHolder.getContext().getAuthentication();
            String login = (String) authn.getPrincipal();
            User u = auth.getByLogin(login);

            if (filename == null || filename.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ErrorResponse("Error input data", 400));
            }

            try {
                files.delete(u, filename);
            } catch (IOException e) {
                System.out.println("File missing on disk, deleted only DB record.");
            }

            return ResponseEntity.ok().build();

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Unauthorized error", 401));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error delete file", 500));
        }
    }

    // === Rename ===
    @PutMapping(value = "/file", consumes = {"multipart/form-data", "application/json"})
    public ResponseEntity<?> rename(
            @RequestParam("filename") String filename,
            @RequestPart(value = "name", required = false) String formName,
            @RequestBody(required = false) RenameRequest body
    ) {
        try {
            var authn = SecurityContextHolder.getContext().getAuthentication();
            String login = (String) authn.getPrincipal();
            User u = auth.getByLogin(login);

            // определяем новое имя
            String newName = null;
            if (body != null) {
                if (body.getName() != null && !body.getName().isBlank()) {
                    newName = body.getName();
                } else if (body.getFilename() != null && !body.getFilename().isBlank()) {
                    newName = body.getFilename();
                }
            } else if (formName != null && !formName.isBlank()) {
                newName = formName;
            }

            // если фронт ничего не передал, просто вернем 200 и всё
            if (newName == null || newName.isBlank()) {
                System.out.println("PUT /file — empty name received, ignoring rename");
                return ResponseEntity.ok().build();
            }

            files.rename(u, filename, newName);
            System.out.println(">>> FILE RENAME user=" + login + " " + filename + " -> " + newName);
            return ResponseEntity.ok().build();

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Unauthorized error", 401));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error rename file", 500));
        }
    }

    @Data
    public static class RenameRequest {
        private String name;
        private String filename;
    }
}
