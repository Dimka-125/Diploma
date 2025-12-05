package vasilev.cloudservice.repo;

import vasilev.cloudservice.entity.FileMeta;
import vasilev.cloudservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

public interface FileMetaRepository extends JpaRepository<FileMeta, Long> {

    List<FileMeta> findByUserOrderByIdDesc(User user);

    @Modifying
    @Transactional
    void deleteByUserAndFilename(User user, String filename);

    boolean existsByUserAndFilename(User user, String filename);

    FileMeta findFirstByUserAndFilename(User user, String filename);
}

