package org.example.webos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/runcommand")
public class BypassCmd extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userCommand = request.getParameter("command");

        if (userCommand == null || userCommand.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Empty command");
            return;
        }

        userCommand = userCommand.replace("&", "").replace("|", "");

        try {
            Process process = Runtime.getRuntime().exec("cmd /c" + userCommand);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            StringBuilder output = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            response.setContentType("text/plain");
            response.getWriter().write(output.toString());
        } catch (IOException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error executing command");
        }
    }

//    private boolean isValidCommand(String command) {
//        // Ví dụ: Chỉ cho phép lệnh "dir"
//        return "dir".equalsIgnoreCase(command.trim());
//    }
}
