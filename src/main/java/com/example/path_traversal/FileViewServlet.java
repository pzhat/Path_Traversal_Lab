package com.example.path_traversal;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.file.Path;

@WebServlet("/view")
public class FileViewServlet extends HttpServlet {

    private FileModel fileModel;

    @Override
    public void init() throws ServletException {
        this.fileModel = new FileModel(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String fileName = request.getParameter("fileName");

        if (fileName == null || fileName.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("File name parameter is missing or empty.");
            return;
        }

        String level = request.getParameter("level");
        if (level != null) {
            int securityLevel = Integer.parseInt(level);
            switch (securityLevel) {
                case 1:
                    handleLevel1(fileName, response);
                    break;
                case 2:
                    handleLevel2(fileName, response);
                    break;
                case 3:
                    handleLevel3(fileName, response);
                    break;
                default:
                    response.getWriter().println("Invalid level");
                    break;
            }
        } else {
            handleLevel1(fileName, response);
        }
    }

    // Level 1: Không bảo vệ - Cho phép path traversal
    private void handleLevel1(String fileName, HttpServletResponse response) throws IOException {
        String fullPath = "images/" + fileName;
        InputStream in = fileModel.getFileStreamUnsafe(fullPath);

        if (in == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().println("File not found: " + fullPath);
            return;
        }

        System.out.println("[Level 1] Requesting file: " + fullPath);
        response.setContentType(fileModel.getMimeType(fileName));

        try (OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }

    // Level 2: Chặn path traversal, nhưng cho phép absolute path
    private void handleLevel2(String fileName, HttpServletResponse response) throws IOException {
        if (fileName.contains("..")) {
            response.getWriter().println("Hack Detected");
            return;
        }

        if (fileName.startsWith("/")) {
            fileName = fileName.substring(1);
        }
        viewFile(fileName, response);
    }

    // Level 3: Chặn path traversal và thư mục bảo vệ /protected/
    private void handleLevel3(String fileName, HttpServletResponse response) throws IOException {
        if (fileName.contains("..") || fileName.contains("/protected/")) {
            response.getWriter().println("Hack Detected");
            return;
        }

        String decodedFileName = URLDecoder.decode(fileName, "UTF-8");

        viewFile(decodedFileName, response);
    }

    // Dùng cho Level 2–4: xử lý file
    private void viewFile(String fileName, HttpServletResponse response) throws IOException {
        // Nếu fileName bắt đầu với "/", loại bỏ "/" ở đầu
        if (fileName.startsWith("/")) {
            fileName = fileName.substring(1);
        }

        // KHÔNG kiểm tra prefix "images/" hoặc "protected/"
        // Cho phép bất kỳ path nào ở trong webapp

        InputStream in = fileModel.getFileStreamUnsafe(fileName);

        if (in == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().println("File not found or invalid path.");
            return;
        }

        response.setContentType(fileModel.getMimeType(fileName));
        try (OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }
}


