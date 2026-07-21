package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.MedicalExam;
import com.life.helper.service.MedicalExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/medical-exam")
public class MedicalExamController {
    
    @Autowired
    private MedicalExamService medicalExamService;
    
    private static final Logger logger = LoggerFactory.getLogger(MedicalExamController.class);
    
    private String getUploadDir() {
        String userDir = System.getProperty("user.dir");
        Path uploadPath = Paths.get(userDir, "uploads").toAbsolutePath();
        logger.info("Upload directory: {}", uploadPath);
        return uploadPath.toString();
    }
    
    @GetMapping("/list")
    public Result<List<MedicalExam>> listExams(@RequestParam Long userId) {
        List<MedicalExam> list = medicalExamService.listAll(userId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<MedicalExam> getExam(@PathVariable Long id, @RequestParam Long userId) {
        MedicalExam exam = medicalExamService.getById(id, userId);
        return Result.success(exam);
    }
    
    @PostMapping("/add")
    public Result<MedicalExam> addExam(@RequestBody MedicalExam exam) {
        MedicalExam result = medicalExamService.addExam(exam);
        return Result.success("新增成功", result);
    }
    
    @PostMapping("/add-with-file")
    public Result<MedicalExam> addExamWithFile(
            @RequestParam("title") String title,
            @RequestParam("examDate") String examDate,
            @RequestParam(value = "hospital", required = false) String hospital,
            @RequestParam(value = "summary", required = false) String summary,
            @RequestParam(value = "followUpDate", required = false) String followUpDate,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam("userId") Long userId) {
        
        MedicalExam exam = new MedicalExam();
        exam.setTitle(title);
        exam.setExamDate(java.time.LocalDate.parse(examDate));
        exam.setHospital(hospital);
        exam.setSummary(summary);
        if (followUpDate != null && !followUpDate.isEmpty()) {
            exam.setFollowUpDate(java.time.LocalDate.parse(followUpDate));
        }
        
        if (file != null && !file.isEmpty()) {
            try {
                String fileInfo = saveFile(file);
                exam.setFilePath(fileInfo);
                exam.setFileName(file.getOriginalFilename());
                exam.setFileType(getFileType(file.getOriginalFilename()));
            } catch (IOException e) {
                return Result.error("文件上传失败: " + e.getMessage());
            }
        }
        
        exam.setUserId(userId);
        MedicalExam result = medicalExamService.addExam(exam);
        return Result.success("新增成功", result);
    }
    
    @PutMapping("/update")
    public Result<MedicalExam> updateExam(@RequestBody MedicalExam exam) {
        MedicalExam result = medicalExamService.updateExam(exam);
        return Result.success("修改成功", result);
    }
    
    @PutMapping("/update-with-file")
    public Result<MedicalExam> updateExamWithFile(
            @RequestParam("id") Long id,
            @RequestParam("title") String title,
            @RequestParam("examDate") String examDate,
            @RequestParam(value = "hospital", required = false) String hospital,
            @RequestParam(value = "summary", required = false) String summary,
            @RequestParam(value = "followUpDate", required = false) String followUpDate,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam("userId") Long userId) {
        
        MedicalExam exam = medicalExamService.getById(id, userId);
        if (exam == null) {
            return Result.error("记录不存在");
        }
        
        exam.setTitle(title);
        exam.setExamDate(java.time.LocalDate.parse(examDate));
        exam.setHospital(hospital);
        exam.setSummary(summary);
        if (followUpDate != null && !followUpDate.isEmpty()) {
            exam.setFollowUpDate(java.time.LocalDate.parse(followUpDate));
        } else {
            exam.setFollowUpDate(null);
        }
        
        if (file != null && !file.isEmpty()) {
            try {
                String fileInfo = saveFile(file);
                exam.setFilePath(fileInfo);
                exam.setFileName(file.getOriginalFilename());
                exam.setFileType(getFileType(file.getOriginalFilename()));
            } catch (IOException e) {
                return Result.error("文件上传失败: " + e.getMessage());
            }
        }
        
        MedicalExam result = medicalExamService.updateExam(exam);
        return Result.success("修改成功", result);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteExam(@PathVariable Long id, @RequestParam Long userId) {
        MedicalExam exam = medicalExamService.getById(id, userId);
        if (exam != null && exam.getFilePath() != null) {
            deleteFile(exam.getFilePath());
        }
        medicalExamService.deleteExam(id, userId);
        return Result.success("删除成功", null);
    }
    
    @PostMapping("/upload")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        try {
            String fileInfo = saveFile(file);
            return Result.success("上传成功", fileInfo);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
    
    private String saveFile(MultipartFile file) throws IOException {
        String uploadDir = getUploadDir();
        Path uploadPath = Paths.get(uploadDir);
        
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            logger.info("Created upload directory: {}", uploadPath);
        }
        
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        String newFilename = UUID.randomUUID().toString() + extension;
        Path filePath = uploadPath.resolve(newFilename);
        logger.info("Saving file to: {}", filePath);
        
        try {
            file.transferTo(filePath.toFile());
            logger.info("File saved successfully");
        } catch (IOException e) {
            logger.error("Failed to save file: {}", e.getMessage());
            throw e;
        }
        
        return "/uploads/" + newFilename;
    }
    
    private void deleteFile(String filePath) {
        if (filePath != null && filePath.startsWith("/uploads/")) {
            String filename = filePath.substring("/uploads/".length());
            Path path = Paths.get(getUploadDir(), filename);
            try {
                Files.deleteIfExists(path);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    private String getFileType(String filename) {
        if (filename == null) return "other";
        String ext = filename.toLowerCase();
        if (ext.endsWith(".jpg") || ext.endsWith(".jpeg") || ext.endsWith(".png") || 
            ext.endsWith(".gif") || ext.endsWith(".bmp") || ext.endsWith(".webp")) {
            return "image";
        }
        if (ext.endsWith(".pdf")) {
            return "pdf";
        }
        if (ext.endsWith(".doc") || ext.endsWith(".docx")) {
            return "word";
        }
        return "other";
    }
}