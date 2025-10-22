<%@ page import="java.io.File" %>
<!DOCTYPE html>
<html>
<head>
    <title>View Files</title>
</head>
<body>
<h1>Uploaded Files</h1>
<ul>
    <%
        String baseDir = "E:\\Java\\web-path\\src\\main\\webapp\\images";
        File folder = new File(baseDir);
        File[] listOfFiles = folder.listFiles();

        if (listOfFiles != null) {
            for (File file : listOfFiles) {
                if (file.isFile()) {
                    String fileName = file.getName();
    %>
    <li><a href="path?filename=<%= fileName %>"><%= fileName %></a></li>
    <%
            }
        }
    } else {
    %>
    <li>No files found.</li>
    <%
        }
    %>
</ul>
</body>
</html>
