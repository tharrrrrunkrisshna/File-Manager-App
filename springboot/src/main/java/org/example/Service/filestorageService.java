package org.example.Service;

import org.example.Controller.filemanagerController;
import org.example.Entity.FileData;
import org.example.Entity.User;
import org.example.Repository.FileDataRepository;
import org.example.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class filestorageService {
    @Autowired
    UserRepository userRepository;
    @Autowired
    private FileDataRepository repo;

    private static final Logger log = LoggerFactory.getLogger(filemanagerController.class);

    public static final String Storage_dir = "C:\\Users\\plohith\\upload";

    public void saveFile(MultipartFile file, int userId) throws IOException {
        var targetFile = new File(Storage_dir + File.separator + file.getOriginalFilename());
        FileData filedata = new FileData();
        // Fetch the User entity by userId
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        if (!Objects.equals(targetFile.getParent(), Storage_dir)) {
            throw new SecurityException("Directory is not matching");
        }
        Files.copy(file.getInputStream(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        filedata.setFilePath(String.valueOf(targetFile));
        filedata.setFileName(file.getOriginalFilename());
        filedata.setModified(LocalDateTime.now());
        filedata.setFileContent(file.getBytes());
        filedata.setFormattedSize(formatSize(file.getSize()));
        String fileType = file.getOriginalFilename().contains(".")
                ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."))
                : "unknown";
        filedata.setFileType(fileType);
        filedata.setUser(user);
        repo.save(filedata);
        log.info("file uploaded successfully");
    }

    private String formatSize(long size) {
        if (size < 1024 * 1024) {
            return (size / 1024) + " KB"; // Less than 1MB → Store in KB
        } else if (size < 1024 * 1024 * 1024) {
            return (size / (1024 * 1024)) + " MB"; // Less than 1GB → Store in MB
        } else {
            return (size / (1024 * 1024 * 1024)) + " GB"; // 1GB or larger → Store in GB
        }
    }

    public File getFile(String fileName) {
        if (fileName == null)
        {
            log.error("File name is not found");
            throw new NullPointerException("File name is not found");
        }
        var downloadFile = new File(Storage_dir + File.separator + fileName);
        if (!Objects.equals(downloadFile.getParent(), Storage_dir) || !downloadFile.exists())
        {
            log.error("Incorrect file name or File not found");
            throw new SecurityException("Incorrect file name or File not found");
        }

        return downloadFile;

    }

    public FileData getFileByName(String fileName) {
        return repo.findByFileName(fileName).orElse(null);
    }

    public List<FileData> getAllFiles() {
        return repo.findAll();
    }

    public List<FileData> getAllFilesById(int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> {log.error("User not found with ID: {}", id);
            return new IllegalArgumentException("User not found with ID: " + id);});

        return repo.findByUser_UserId(id);
    }


    public void deleteFile(Long id) {
        Optional<FileData> fileData = repo.findById(id);
        if (fileData.isPresent()) {
            repo.deleteById(id);
        } else {
            log.error("File not found");
            throw new RuntimeException("File not found");
        }
    }

    public List<FileData> getFilesByExtension(String extension) {
        List<FileData> allFiles = getAllFiles();
        return allFiles.stream()
                .filter(file -> file.getFileName().endsWith(extension))
                .collect(Collectors.toList());
    }

    public void deleteAllFile() {
        List<FileData> fileData = repo.findAll();
        if (fileData.isEmpty()) {
            log.error("File not found");
            throw new RuntimeException("File not found");
        } else {
            repo.deleteAll();
        }
    }

}