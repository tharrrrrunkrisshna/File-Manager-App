package org.example.Repository;

import org.example.Entity.FileData;
import org.example.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FileDataRepository extends JpaRepository<FileData, Long> {
    Optional<FileData> findByFileName(String fileName);
    List<FileData> findByUser(User user);
    List<FileData> findByUser_UserId(int userId);
}
