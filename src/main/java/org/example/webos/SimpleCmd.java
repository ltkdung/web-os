package org.example.webos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/simplecmd")
public class SimpleCmd extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userCommand = request.getParameter("command");

        // Không kiểm tra hoặc làm sạch dữ liệu người dùng

        if (userCommand == null || userCommand.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Empty command");
            return;
        }

        // Thực thi lệnh người dùng nhập vào mà không kiểm tra
        Process process = Runtime.getRuntime().exec("cmd /c" + userCommand);

        // Đọc đầu ra của lệnh
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line;
        StringBuilder output = new StringBuilder();

        while ((line = reader.readLine()) != null) {
            output.append(line).append("\n");
        }

        // Gửi kết quả lệnh về trình duyệt
        response.setContentType("text/plain");
        response.getWriter().write(output.toString());
    }
}
