<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Path Traversal Lab</title>
    <style>
        body {
            font-family: monospace;
            background-color: #111;
            color: #eee;
            padding: 40px;
        }

        h1 {
            color: #00ff88;
        }

        label {
            display: block;
            margin-top: 20px;
        }

        input, select {
            padding: 10px;
            font-size: 16px;
            width: 100%;
            margin-top: 5px;
            background-color: #222;
            border: 1px solid #555;
            color: #fff;
        }

        button {
            margin-top: 20px;
            padding: 12px;
            font-size: 18px;
            background-color: #00ff88;
            color: #000;
            border: none;
            cursor: pointer;
        }

        .output-frame {
            margin-top: 30px;
            border: 1px solid #00ff88;
            background-color: #000;
            padding: 20px;
        }

        iframe, img {
            width: 100%;
            max-height: 500px;
            background-color: #000;
        }

        .note {
            margin-top: 10px;
            color: #888;
            font-size: 14px;
        }

        .text-output {
            white-space: pre-wrap;
            background-color: #111;
            padding: 10px;
            border: 1px solid #555;
            color: #00ff88;
            margin-top: 15px;
            font-size: 14px;
            max-height: 500px;
            overflow-y: auto;
        }
    </style>
</head>
<body>

<h1>Path Traversal Lab</h1>

<form method="get">
    <label for="fileName">File Name (input path):</label>
    <input type="text" id="fileName" name="fileName" placeholder="shiba.jpg"
           value="<%= request.getParameter("fileName") != null ? request.getParameter("fileName") : "" %>">

    <label for="level">🛡 Security Level:</label>
    <select id="level" name="level">
        <% for (int i = 1; i <= 3; i++) {
            String selected = ("" + i).equals(request.getParameter("level")) ? "selected" : "";
        %>
        <option value="<%= i %>" <%= selected %>>Level <%= i %></option>
        <% } %>
    </select>

    <button type="submit">Request</button>
</form>

<%
    String fileName = request.getParameter("fileName");
    String level = request.getParameter("level");
    if (fileName != null && !fileName.trim().isEmpty()) {

        // Lấy đuôi file
        String extension = "";
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot != -1) {
            extension = fileName.substring(lastDot + 1).toLowerCase();
        }

        String url = "view?fileName=" + fileName + "&level=" + (level != null ? level : "1");
%>

<div class="output-frame">
    <h2>Response Viewer</h2>

    <% if (extension.equals("jpg") || extension.equals("jpeg") || extension.equals("png") || extension.equals("gif")) { %>
    <img src="<%= url %>" alt="Image">
    <% } else { %>
    <iframe src="<%= url %>"></iframe>
    <% } %>

    <p class="note">💡 Nếu là ảnh: hiển thị ảnh. Nếu là text: iframe sẽ hiển thị nội dung.</p>
</div>

<% } %>

</body>
</html>
