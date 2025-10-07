package org.example.Controller;

import lombok.extern.slf4j.Slf4j;
import org.example.Entity.FileData;
import org.example.Service.filestorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

//@Slf4j
@CrossOrigin(origins = "http://localhost:8080/fileupload-0.0.1-SNAPSHOT/", allowCredentials = "true")
@RestController
@RequestMapping(value = "/file")
public class filemanagerController {

    @Autowired
    private filestorageService service;

    private static final Logger log = LoggerFactory.getLogger(filemanagerController.class);

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("userId") int userId) {
        if (file.isEmpty()) {
            log.warn("Upload attempt with empty file.");
            return ResponseEntity.badRequest().body("No file selected.");
        }
        try {
            log.info("Uploading file: {} for userId: {}", file.getOriginalFilename(), userId);
            service.saveFile(file, userId);
            return ResponseEntity.ok("File uploaded successfully.");
        } catch (IOException e) {
            log.error("Error uploading file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File upload failed.");
        }
    }


    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(@RequestParam("file") String fileName) {
        try {
            log.info("Downloading file: {}", fileName);
            FileData fileData = service.getFileByName(fileName);

            if (fileData == null || fileData.getFileContent() == null) {
                log.warn("File not found: {}", fileName);
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileData.getFileName() + "\"")
                    .contentLength(fileData.getFileContent().length)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(fileData.getFileContent());
        } catch (Exception e) {
            log.error("Error downloading file: {}", fileName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<FileData>> getAllFilesByUserID(@RequestParam("userId") int userId) {
        log.info("Fetching file list for userId: {}", userId);
        List<FileData> fileList = service.getAllFilesById(userId);
        if (fileList.isEmpty()) {
            log.info("No files found for userId: {}", userId);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(fileList);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id) {
        try {
            log.info("Deleting file with id: {}", id);
            service.deleteFile(id);
            return ResponseEntity.ok("File deleted successfully!");
        } catch (Exception e) {
            log.error("Error deleting file with id: {}", id, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found");
        }
    }

    @DeleteMapping("/deleteall")
    public ResponseEntity<String> deleteAllFile() {
        try {
            log.info("Deleting all files");
            service.deleteAllFile();
            return ResponseEntity.ok("All files deleted successfully!");
        } catch (Exception e) {
            log.error("Error deleting all files", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Files not found");
        }
    }
}
