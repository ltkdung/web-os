package org.example.webos;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

@WebServlet("/path")
public class ImageCmd extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String BASE_DIR = "E:\\Java\\web-os\\src\\main\\webapp\\images";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String filename = req.getParameter("filename");
        if (filename == null || filename.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Filename parameter is missing");
            return;
        }

        // Tạo đối tượng File với đường dẫn tuyệt đối
        File file;
//        if (filename.startsWith(":") || filename.startsWith("/")) {
        if (filename.startsWith("/")) {
            file = new File(filename); // Đường dẫn tuyệt đối
        } else {
            file = new File(BASE_DIR, filename); // Đường dẫn tương đối
        }

        if (file.exists() && file.isFile()) {
            String contentType = getServletContext().getMimeType(file.getName());
            if (contentType == null) {
                contentType = "application/octet-stream"; // Loại MIME mặc định
            }
            resp.setContentType(contentType);
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = resp.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "404 Not Found");
        }
    }
}
