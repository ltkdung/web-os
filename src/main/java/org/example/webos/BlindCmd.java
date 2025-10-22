package org.example.webos;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/contact")
public class BlindCmd extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String userCommand = request.getParameter("command");

        if (userCommand!= null && !userCommand.trim().isEmpty()) {
            String[] cmd = new String[]{"cmd.exe", "/c" , userCommand};

            try {
                long startTime = System.currentTimeMillis();
                Process p = Runtime.getRuntime().exec(cmd);
                p.waitFor(); // Đợi cho lệnh kết thúc

                long endTime = System.currentTimeMillis();
                long elapsedTime = endTime - startTime;

                // Chỉ in thời gian đã trôi qua để kiểm tra sự tồn tại của độ trễ
//                out.println("Elapsed time: " + elapsedTime + " milliseconds<br>");
            } catch (IOException | InterruptedException e) {
                out.println("Error: " + e.getMessage());
            }
        } else {
            out.println("Command is missing<br>");
        }
    }
}
