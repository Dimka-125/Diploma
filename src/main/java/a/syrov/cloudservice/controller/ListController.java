package a.syrov.cloudservice.controller;

import a.syrov.cloudservice.entity.User;
import a.syrov.cloudservice.service.AuthService;
import a.syrov.cloudservice.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ListController {
    private final AuthService auth;
    private final FileService files;

    @GetMapping("/list")
    public ResponseEntity<?> list(@RequestParam(value = "limit", required = false) Integer limit) {
        var authn = SecurityContextHolder.getContext().getAuthentication();
        String login = (String) authn.getPrincipal();
        User u = auth.getByLogin(login);

        var all = files.list(u);
        var stream = (limit == null) ? all.stream() : all.stream().limit(limit);

        var result = stream.map(f -> Map.of(
                "filename", f.getFilename(),
                "size", (int) f.getSizeBytes()
        )).toList();

        log.info("LIST user={} count={}", login, result.size());
        return ResponseEntity.ok(result);
    }
}
