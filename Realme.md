
# Realme.md — Tài liệu chi tiết dự án web-os (Tiếng Việt)

Phiên bản: lấy theo `pom.xml` — `web-os:1.0-SNAPSHOT` (packaging: war, target Java 1.8)

Mô tả chung
-----------
`web-os` là một ứng dụng web Java (WAR) mẫu phục vụ mục đích học tập/demo. Dự án gồm một số JSP trình bày giao diện và một tập các servlet minh họa (một vài servlet cho phép thực thi lệnh hệ điều hành hoặc đọc file từ hệ thống tập tin). DO ĐIỀU NÀY RẤT NGUY HIỂM nếu dùng trong môi trường public — xem phần bảo mật bên dưới.

Mục tiêu tài liệu này
- Mô tả cấu trúc dự án và các file quan trọng.
- Tài liệu chi tiết từng servlet/JSP (mapping, tham số, hành vi).
- Hướng dẫn build/run trên Windows và script deploy mẫu.
- Các ví dụ request (curl) và hướng dẫn kiểm thử local.
- Phân tích rủi ro bảo mật và gợi ý sửa.

1) Cấu trúc dự án (tập trung vào nguồn)
---------------------------------------
- `pom.xml` — metadata Maven (artifactId, version, packaging, dependencies)
- `src/main/java/org/example/webos/` — các lớp servlet:
  - `HelloServlet.java`     — mapping `/hello-servlet` (GET), trả về HTML "Hello World!".
  - `BlindCmd.java`         — mapping `/contact` (POST), thực thi lệnh từ tham số `command` bằng `Runtime.exec(new String[]{"cmd.exe","/c", userCommand})` nhưng không trả output (chỉ chờ kết thúc và in lỗi nếu có).
  - `BypassCmd.java`        — mapping `/runcommand` (POST), thực thi `Runtime.getRuntime().exec("cmd /c" + userCommand)` sau khi loại bỏ `&` và `|`, đọc output và trả về text/plain.
  - `ImageCmd.java`         — mapping `/path` (GET), tham số `filename` — nếu bắt đầu bằng `/` xem là đường dẫn tuyệt đối, nếu không sẽ nối với `BASE_DIR` (trong code: E:\\Java\\web-os\\src\\main\\webapp\\images). Trả file nếu tồn tại, hoặc 404 nếu không tìm thấy.
  - `OutputCmd.java`        — mapping `/outputcmd` (POST), thực thi `cmd /c` + input, chờ `process.waitFor()`, đọc output và in ra HTML (giải thích: đóng gói output trong trang html).
  - `SimpleCmd.java`        — mapping `/simplecmd` (POST), thực thi `Runtime.getRuntime().exec("cmd /c" + userCommand)` mà không sanitize, đọc output và trả về text/plain.
- `src/main/webapp/` — các JSP và tài nguyên tĩnh:
  - `index.jsp` — trang chính với các link tới các form.
  - `simple.jsp` — form POST tới `/simplecmd` (fields: name, email, command)
  - `contact.jsp` — form POST tới `/runcommand` (fields: name, email, command)
  - `bypass.jsp`  — form POST tới `/runcommand` (giao diện khác)
  - `output.jsp`  — form POST tới `/outputcmd` (fields: name, email, command), kèm giao diện lớn hơn
  - `contactoutput.jsp` — (không tìm thấy mapping cụ thể trong servlet; có thể là trang tĩnh dùng để hiện output trong một số luồng)
  - `src/main/webapp/images/` — chứa tài nguyên mẫu (hiii.html, index.jsp, test.jsp, view.jsp)

2) Mapping và hành vi mỗi endpoint (chi tiết)
---------------------------------------------
Lưu ý: `{context}` là tên context khi deploy WAR lên Tomcat, mặc định là `web-os-1.0-SNAPSHOT` nếu deploy file WAR nguyên gốc.

- GET /{context}/hello-servlet
  - Class: `HelloServlet`
  - Phương thức: GET
  - Mô tả: Trả về một trang HTML đơn giản chứa "Hello World!".

- POST /{context}/contact
  - Class: `BlindCmd`
  - Tham số form: `command` (text)
  - Hành vi: Nếu `command` không rỗng, thực thi `cmd.exe /c {command}` và chờ kết thúc. Không trả output lệnh về client; chỉ in lỗi nếu có.
  - Rủi ro: cho phép thực thi lệnh tùy ý — nghiêm trọng.

- POST /{context}/runcommand
  - Class: `BypassCmd`
  - Tham số form: `command` (text)
  - Hành vi: Loại bỏ ký tự `&` và `|` khỏi input (cố gắng ngăn nối lệnh), sau đó gọi `Runtime.exec("cmd /c" + userCommand)` và trả output `stdout` dưới dạng text/plain.
  - Rủi ro: vẫn cho phép thực thi nhiều lệnh nếu attacker tìm cách bypass lọc — nguy hiểm.

- GET /{context}/path?filename=...
  - Class: `ImageCmd`
  - Tham số query: `filename` — nếu bắt đầu bằng `/` sẽ coi là đường dẫn tuyệt đối, nếu không thì nối với `BASE_DIR` (cứng trong code).
  - Hành vi: đọc file và trả binary cùng MIME type (nếu được xác định). Nếu file không tồn tại trả 404.
  - Rủi ro: cho phép đọc file tùy ý nếu truyền đường dẫn tuyệt đối; có thể gây rò rỉ nội dung nhạy cảm hoặc path traversal nếu có thiếu kiểm tra.

- POST /{context}/outputcmd
  - Class: `OutputCmd`
  - Tham số form: `command`
  - Hành vi: Thực thi `cmd /c {command}`, đợi kết thúc, đọc `stdout` và in ra trong trang HTML.
  - Rủi ro: tương tự (RCE-like) và có thể hiển thị thông tin hệ thống.

- POST /{context}/simplecmd
  - Class: `SimpleCmd`
  - Tham số form: `command`
  - Hành vi: Thực thi `cmd /c{command}` (không sanitize), đọc `stdout` và trả về `text/plain`.
  - Rủi ro: nghiêm trọng.

3) Hướng dẫn build & deploy (Windows)
------------------------------------
Yêu cầu:
- Java 8 JDK (hoặc compatible)
- Maven wrapper (`mvnw.cmd` có sẵn trong repo) hoặc Maven cài sẵn
- Tomcat 9.x (hoặc bất kỳ servlet container tương thích Servlet 4.0)

Build:

```cmd
cd \path\to\project\root
mvnw.cmd clean package
```

Sau khi build thành công, file WAR tạo tại: `target\web-os-1.0-SNAPSHOT.war`.

Deploy thủ công vào Tomcat:
- Copy file WAR vào `%TOMCAT_HOME%\webapps\` và khởi động Tomcat. Tomcat sẽ tự giải nén và deploy.

Script deploy mẫu (run-deploy.cmd)
--------------------------------
Bạn có thể lưu script dưới đây thành `run-deploy.cmd` trong thư mục gốc dự án rồi chạy bằng cmd:

```cmd
@echo off
setlocal enableextensions enabledelayedexpansion
set "DEFAULT_CONTEXT=web-os-1.0-SNAPSHOT"
if "%~1"=="" (
  set "CONTEXT=%DEFAULT_CONTEXT%"
) else (
  set "CONTEXT=%~1"
)
if not exist "%~dp0mvnw.cmd" (
  echo ERROR: mvnw.cmd khong tim thay trong %~dp0
  goto :EOF
)
pushd "%~dp0"
mvnw.cmd clean package
if errorlevel 1 (
  echo Build failed.
  popd
  goto :EOF
)
popd
set "WAR_SRC=%~dp0target\web-os-1.0-SNAPSHOT.war"
if not exist "%WAR_SRC%" (
  echo ERROR: Khong tim thay WAR
  goto :EOF
)
if "%TOMCAT_HOME%"=="" (
  echo ERROR: TOMCAT_HOME chua duoc dat
  goto :EOF
)
set "WAR_DEST=%TOMCAT_HOME%\webapps\%CONTEXT%.war"
if exist "%WAR_DEST%" copy /Y "%WAR_DEST%" "%WAR_DEST%.bak" >nul
copy /Y "%WAR_SRC%" "%WAR_DEST%"
echo DONE
endlocal

```

Chạy:

```cmd
set TOMCAT_HOME=C:\\path\\to\\tomcat
run-deploy.cmd
```

4) Ví dụ request (Windows cmd / curl)
------------------------------------
Giả sử Tomcat chạy ở `http://localhost:8080/{context}`

- Gọi HelloServlet:

```cmd
curl -X GET "http://localhost:8080/{context}/hello-servlet"
```

- Gọi SimpleCmd (POST form):

```cmd
curl -X POST -d "command=dir C:\\" "http://localhost:8080/{context}/simplecmd"
```

- Gọi BypassCmd (POST form) từ `contact.jsp`/`bypass.jsp`:

```cmd
curl -X POST -d "name=me&email=a@b.com&command=dir C:\\" "http://localhost:8080/{context}/runcommand"
```

- Lấy file từ `ImageCmd` (GET file trong images):

```cmd
curl -X GET "http://localhost:8080/{context}/path?filename=test.jsp" -o downloaded
```

5) Phân tích bảo mật (quan trọng)
--------------------------------
Tổng quan: nhiều servlet cho phép thực thi lệnh hệ điều hành hoặc truy cập file hệ thống dựa hoàn toàn vào input từ client. Đây là rủi ro nghiêm trọng (RCE, file disclosure).

Vấn đề cụ thể & mức độ rủi ro:
- `SimpleCmd`, `BypassCmd`, `OutputCmd`, `BlindCmd`: RCE (Remote Code Execution) — mức độ nghiêm trọng cao. Bất kỳ ai có quyền truy cập endpoints này đều có thể chạy lệnh hệ điều hành trên máy chủ (tùy vào cách filter/kết nối). `BypassCmd` chỉ loại bỏ `&` và `|` — không đủ để an toàn.
- `ImageCmd`: Cho phép đọc file bằng đường dẫn tuyệt đối — có thể leak các file cấu hình hoặc các file nhạy cảm. Cần giới hạn thư mục base và từ chối đường dẫn bắt đầu bằng `/` hoặc chứa `..`.
- Các JSP hiển thị output raw từ lệnh — có thể dẫn tới LFI/RCE kết hợp.

Khuyến nghị vá (ưu tiên thực hiện):
1. Gỡ bỏ hoặc disable tất cả endpoint thực thi lệnh trong production.
2. Nếu cần chức năng chạy lệnh, chỉ cho phép lệnh đã được whitelist (ví dụ chỉ `dir`, `type` với tham số cố định), không cho phép input raw.
3. Không dùng `Runtime.exec(String)` với input chưa lọc; dùng API an toàn hoặc service riêng có quyền giới hạn.
4. Với `ImageCmd`: chỉ cho phép đường dẫn relative và validate (no `..`, no drive letters, no leading `/`), hoặc tốt hơn: chỉ serve files từ classpath/resources.
5. Thêm authentication & authorization: giới hạn access endpoints nhạy cảm bằng login và role-based access.
6. Ghi log có kiểm soát và giới hạn quyền người dùng OS (người chạy Tomcat không nên có quyền root/administrator)
7. Thực hiện code review, static analysis (SpotBugs/FindSecBugs), và scan dependencies.

6) Test & phát triển local (gợi ý)
---------------------------------
- Dùng Tomcat cục bộ: tải Tomcat 9, đặt `TOMCAT_HOME`, copy WAR và start Tomcat bằng `bin\startup.bat`.
- Debugging: có thể chạy Tomcat tích hợp (maven plugin) nhưng project hiện không có plugin cấu hình. Bạn có thể tạm thêm `tomcat7-maven-plugin` hoặc `jetty-maven-plugin` để chạy từ maven.

7) Các file chính (tóm tắt)
---------------------------
- `pom.xml` — cấu hình war, dependency `javax.servlet-api:4.0.1` (scope: compile). Java target 1.8.
- Servlets: `HelloServlet.java`, `BlindCmd.java`, `BypassCmd.java`, `ImageCmd.java`, `OutputCmd.java`, `SimpleCmd.java`.
- JSPs: `index.jsp`, `simple.jsp`, `contact.jsp`, `bypass.jsp`, `output.jsp`, `contactoutput.jsp` và thư mục `images/`.

8) Gợi ý cải tiến (kỹ thuật)
---------------------------
- Refactor: tách phần thực thi lệnh ra service riêng (và disable/trả stub ở môi trường production).
- Validation: implement input sanitizer, whitelist commands, escape arguments.
- I/O: tránh trả trực tiếp output command vào HTML; nếu cần, trả JSON đã escape.
- Configuration: di chuyển `BASE_DIR` từ hardcode sang property trong `application.properties` hoặc `context-param` trong `web.xml`.
- Tests: thêm unit/integration tests cho servlet (MockMvc hoặc HttpUnit), và thêm scripts CI để build/test tự động.

9) Lời kết
-----------
Tài liệu này miêu tả chi tiết cấu trúc và rủi ro bảo mật của dự án `web-os`. Nếu bạn muốn, tôi có thể:
- Thêm một file `SECURITY.md` riêng với checklist vá lỗi.
- Tạo branch và sửa code để loại bỏ các endpoint nguy hiểm (ví dụ: comment/stub các servlet exec), hoặc
- Thêm plugin maven để chạy Tomcat/Jetty cho dev.

Bạn muốn tôi tiếp tục với phần nào: auto-fix code (disable endpoints), tạo `SECURITY.md`, hay thêm plugin dev (Jetty/Tomcat) và test run?

