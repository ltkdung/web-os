package org.example.webos;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/outputcmd")
public class OutputCmd extends HttpServlet {
    private static final long serialVersionUID = 1L;
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        // Lấy đầu vào từ người dùng
        String userInput = request.getParameter("command");

        // Tạo lệnh hệ điều hành bằng cách kết hợp đầu vào của người dùng
        String command = "cmd /c " + userInput;

        try {
            // Thực thi lệnh hệ điều hành
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();

            // Đọc kết quả từ đầu ra của lệnh
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                out.println(line);
            }
            out.println("</pre>");
            out.println("</body></html>");
        } catch (Exception e) {
            e.printStackTrace(out);
        } finally {
            out.close();
        }
    }
}
