package com.qiyeoa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.Document;
import com.qiyeoa.entity.DocumentFolder;
import com.qiyeoa.entity.DocumentShare;
import com.qiyeoa.mapper.DocumentFolderMapper;
import com.qiyeoa.mapper.DocumentMapper;
import com.qiyeoa.mapper.DocumentShareMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/document")
public class DocumentController {
    
    @Autowired
    private DocumentMapper documentMapper;
    
    @Autowired
    private DocumentFolderMapper folderMapper;
    
    @Autowired
    private DocumentShareMapper shareMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Value("${file.upload-path:./uploads}")
    private String uploadPath;
    
    @GetMapping("/folder/list")
    public Result<List<DocumentFolder>> getFolderList(
            @RequestParam(required = false) Long parentId,
            @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        LambdaQueryWrapper<DocumentFolder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentFolder::getStatus, 1)
               .eq(DocumentFolder::getOwnerId, userId)
               .eq(parentId != null, DocumentFolder::getParentId, parentId)
               .orderByDesc(DocumentFolder::getCreateTime);
        
        List<DocumentFolder> list = folderMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    @PostMapping("/folder")
    public Result<Void> createFolder(@RequestBody DocumentFolder folder,
                                       @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        String username = jwtUtils.getUsernameFromToken(token);
        
        folder.setOwnerId(userId);
        folder.setOwnerName(username);
        folder.setStatus(1);
        folder.setDeleted(0);
        
        folderMapper.insert(folder);
        return Result.success();
    }
    
    @PutMapping("/folder/{id}")
    public Result<Void> updateFolder(@PathVariable Long id,
                                       @RequestBody DocumentFolder folder,
                                       @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        DocumentFolder existing = folderMapper.selectById(id);
        if (existing == null || !existing.getOwnerId().equals(userId)) {
            return Result.error("文件夹不存在或无权限");
        }
        
        folder.setId(id);
        folder.setUpdateTime(LocalDateTime.now());
        folderMapper.updateById(folder);
        
        return Result.success();
    }
    
    @DeleteMapping("/folder/{id}")
    public Result<Void> deleteFolder(@PathVariable Long id,
                                       @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        DocumentFolder folder = folderMapper.selectById(id);
        if (folder == null || !folder.getOwnerId().equals(userId)) {
            return Result.error("文件夹不存在或无权限");
        }
        
        Long fileCount = documentMapper.selectCount(
            new LambdaQueryWrapper<Document>()
                .eq(Document::getFolderId, id)
                .eq(Document::getDeleted, 0)
        );
        
        if (fileCount > 0) {
            return Result.error("文件夹下有文件，无法删除");
        }
        
        folderMapper.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/list")
    public Result<PageResult<Document>> getDocumentList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long folderId,
            @RequestParam(required = false) String fileType,
            @RequestParam(required = false) String keyword,
            @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Page<Document> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Document::getOwnerId, userId)
               .eq(Document::getDeleted, 0);
        
        if (folderId != null) {
            wrapper.eq(Document::getFolderId, folderId);
        }
        if (fileType != null && !fileType.trim().isEmpty()) {
            wrapper.like(Document::getFileType, fileType);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                .like(Document::getOriginalName, keyword)
                .or()
                .like(Document::getTags, keyword)
                .or()
                .like(Document::getDescription, keyword)
            );
        }
        
        wrapper.orderByDesc(Document::getCreateTime);
        
        Page<Document> result = documentMapper.selectPage(pageParam, wrapper);
        
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @PostMapping("/upload")
    @Transactional
    public Result<Document> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long folderId,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String tags,
            @RequestHeader("Authorization") String authorization) {
        
        if (file.isEmpty()) {
            return Result.error("文件为空");
        }
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        String username = jwtUtils.getUsernameFromToken(token);
        
        try {
            String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            Path directoryPath = Paths.get(uploadPath, datePath);
            Files.createDirectories(directoryPath);
            
            String originalName = file.getOriginalFilename();
            String fileExtension = "";
            String fileName = "";
            
            if (originalName != null && originalName.contains(".")) {
                fileExtension = originalName.substring(originalName.lastIndexOf(".") + 1);
                fileName = UUID.randomUUID() + "." + fileExtension;
            } else {
                fileName = UUID.randomUUID().toString();
            }
            
            Path filePath = directoryPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);
            
            Document document = new Document();
            document.setFileName(fileName);
            document.setOriginalName(originalName);
            document.setFileType(getFileType(fileExtension));
            document.setFileSize(file.getSize());
            document.setFilePath(datePath + "/" + fileName);
            document.setFileExtension(fileExtension);
            document.setFolderId(folderId);
            document.setOwnerId(userId);
            document.setOwnerName(username);
            document.setDescription(description);
            document.setTags(tags);
            document.setDownloadCount(0);
            document.setStatus(1);
            document.setDeleted(0);
            
            documentMapper.insert(document);
            
            return Result.success(document);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/download/{id}")
    public void downloadFile(@PathVariable Long id,
                              HttpServletResponse response,
                              @RequestHeader("Authorization") String authorization) {
        
        try {
            String token = authorization.replace("Bearer ", "");
            Long userId = jwtUtils.getUserIdFromToken(token);
            
            Document document = documentMapper.selectById(id);
            if (document == null) {
                response.sendError(404, "文件不存在");
                return;
            }
            
            if (!document.getOwnerId().equals(userId)) {
                DocumentShare share = shareMapper.selectOne(
                    new LambdaQueryWrapper<DocumentShare>()
                        .eq(DocumentShare::getDocumentId, id)
                        .eq(DocumentShare::getShareTargetIds, userId.toString())
                        .eq(DocumentShare::getStatus, 1)
                );
                
                if (share == null) {
                    response.sendError(403, "无权限下载");
                    return;
                }
                
                if (share.getDownloadLimit() != null && share.getDownloadLimit() > 0) {
                    if (share.getDownloadCount() >= share.getDownloadLimit()) {
                        response.sendError(403, "下载次数已达上限");
                        return;
                    }
                }
                
                if (share.getExpireTime() != null) {
                    if (LocalDateTime.now().isAfter(share.getExpireTime())) {
                        response.sendError(403, "分享已过期");
                        return;
                    }
                }
                
                share.setDownloadCount((share.getDownloadCount() == null ? 0 : share.getDownloadCount()) + 1);
                shareMapper.updateById(share);
            }
            
            document.setDownloadCount((document.getDownloadCount() == null ? 0 : document.getDownloadCount()) + 1);
            documentMapper.updateById(document);
            
            Path filePath = Paths.get(uploadPath, document.getFilePath());
            File file = filePath.toFile();
            
            if (!file.exists()) {
                response.sendError(404, "文件不存在");
                return;
            }
            
            response.setContentType("application/octet-stream");
            response.setContentLength((int) file.length());
            String encodedFileName = URLEncoder.encode(document.getOriginalName(), StandardCharsets.UTF_8.name())
                .replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName);
            
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                
                byte[] buffer = new byte[1024];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
                os.flush();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendError(500, "下载失败: " + e.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteDocument(@PathVariable Long id,
                                         @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Document document = documentMapper.selectById(id);
        if (document == null || !document.getOwnerId().equals(userId)) {
            return Result.error("文件不存在或无权限");
        }
        
        documentMapper.deleteById(id);
        return Result.success();
    }
    
    @PutMapping("/{id}")
    public Result<Void> updateDocument(@PathVariable Long id,
                                         @RequestBody Document document,
                                         @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Document existing = documentMapper.selectById(id);
        if (existing == null || !existing.getOwnerId().equals(userId)) {
            return Result.error("文件不存在或无权限");
        }
        
        document.setId(id);
        document.setUpdateTime(LocalDateTime.now());
        documentMapper.updateById(document);
        
        return Result.success();
    }
    
    @PostMapping("/share")
    public Result<DocumentShare> createShare(@RequestBody DocumentShare share,
                                               @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        String username = jwtUtils.getUsernameFromToken(token);
        
        Document document = documentMapper.selectById(share.getDocumentId());
        if (document == null || !document.getOwnerId().equals(userId)) {
            return Result.error("文件不存在或无权限分享");
        }
        
        share.setShareUserId(userId);
        share.setShareUserName(username);
        share.setDocumentName(document.getOriginalName());
        share.setDownloadCount(0);
        share.setStatus(1);
        share.setShareCode(generateShareCode());
        share.setShareUrl("/document/share/" + share.getShareCode());
        share.setDeleted(0);
        
        shareMapper.insert(share);
        
        return Result.success(share);
    }
    
    @GetMapping("/share/list")
    public Result<List<DocumentShare>> getShareList(
            @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        List<DocumentShare> list = shareMapper.selectList(
            new LambdaQueryWrapper<DocumentShare>()
                .eq(DocumentShare::getShareUserId, userId)
                .eq(DocumentShare::getDeleted, 0)
                .orderByDesc(DocumentShare::getCreateTime)
        );
        
        return Result.success(list);
    }
    
    @GetMapping("/share/received")
    public Result<List<DocumentShare>> getReceivedShareList(
            @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        List<DocumentShare> list = shareMapper.selectList(
            new LambdaQueryWrapper<DocumentShare>()
                .like(DocumentShare::getShareTargetIds, userId.toString())
                .eq(DocumentShare::getStatus, 1)
                .eq(DocumentShare::getDeleted, 0)
                .orderByDesc(DocumentShare::getCreateTime)
        );
        
        return Result.success(list);
    }
    
    @DeleteMapping("/share/{id}")
    public Result<Void> cancelShare(@PathVariable Long id,
                                      @RequestHeader("Authorization") String authorization) {
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        DocumentShare share = shareMapper.selectById(id);
        if (share == null || !share.getShareUserId().equals(userId)) {
            return Result.error("分享不存在或无权限");
        }
        
        share.setStatus(0);
        shareMapper.updateById(share);
        
        return Result.success();
    }
    
    private String getFileType(String extension) {
        if (extension == null) return "other";
        
        String ext = extension.toLowerCase();
        if ("doc".equals(ext) || "docx".equals(ext)) return "document";
        if ("xls".equals(ext) || "xlsx".equals(ext)) return "excel";
        if ("ppt".equals(ext) || "pptx".equals(ext)) return "ppt";
        if ("pdf".equals(ext)) return "pdf";
        if ("jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "gif".equals(ext) || "bmp".equals(ext)) return "image";
        if ("mp4".equals(ext) || "avi".equals(ext) || "mov".equals(ext) || "wmv".equals(ext)) return "video";
        if ("mp3".equals(ext) || "wav".equals(ext) || "flac".equals(ext)) return "audio";
        if ("zip".equals(ext) || "rar".equals(ext) || "7z".equals(ext) || "tar".equals(ext) || "gz".equals(ext)) return "archive";
        
        return "other";
    }
    
    private String generateShareCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
