package com.example.path_traversal;

import jakarta.servlet.ServletContext;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileModel {

    private final ServletContext context;

    public FileModel(ServletContext context) {
        this.context = context;
    }

    // Level 1: Không bảo vệ - Cho phép path traversal
    public InputStream getFileStreamUnsafe(String fileName) {
        try {
            return context.getResourceAsStream("/" + fileName); // giữ nguyên, fullPath truyền vào
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean fileExistsUnsafe(String fileName) {
        try {
            return context.getResource("/" + fileName) != null;
        } catch (Exception e) {
            return false;
        }
    }

    // Dùng cho level 2–4: chỉ từ /images/
    public InputStream getFileStreamSafe(String fileName) {
        try {
            return context.getResourceAsStream("/" + fileName);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean fileExistsSafe(String fileName) {
        try {
            return context.getResource("/" + fileName) != null;
        } catch (Exception e) {
            return false;
        }
    }

    // Kiểm tra xem file có hợp lệ không
    public Path resolveSafePath(String fileName) throws SecurityException {
        // Chặn path traversal, nhưng cho phép absolute path
        if (fileName.contains("..") || fileName.contains("\\") || fileName.contains("/")) {
            throw new SecurityException("Path traversal detected.");
        }

        // Nếu fileName bắt đầu với "/" (absolute path), xử lý như một đường dẫn tuyệt đối từ thư mục webapp
        if (fileName.startsWith("/")) {
            fileName = fileName.substring(1); // Loại bỏ dấu "/" ở đầu
        }

        // Đảm bảo rằng chỉ có file trong thư mục images được phép
        Path basePath = Paths.get(context.getRealPath("/webapps")).toAbsolutePath().normalize();
        Path targetPath = Paths.get(context.getRealPath("/webapps/" + fileName)).toAbsolutePath().normalize();

        // Kiểm tra nếu file vượt qua thư mục images
        if (!targetPath.startsWith(basePath)) {
            throw new SecurityException("Invalid file path. Path traversal detected.");
        }

        return targetPath;
    }

    // Trả về MIME type của file
    public String getMimeType(String fileName) {
        String mime = context.getMimeType(fileName);
        if (mime == null) {
            if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) return "image/jpeg";
            if (fileName.endsWith(".png")) return "image/png";
            if (fileName.endsWith(".gif")) return "image/gif";
            if (fileName.endsWith(".txt")) return "text/plain";
            return "application/octet-stream";
        }
        return mime;
    }
}
