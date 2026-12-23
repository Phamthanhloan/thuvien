# Mẫu cấu hình: chép thành env.ps1 rồi sửa DB_USER, DB_PASS.  Copy-Item env.example.ps1 env.ps1
# env.ps1 chứa mật khẩu thật nên đã được .gitignore bỏ qua, không đưa lên GitHub.
# Cách dùng (trong thư mục thuvien):  . .\env.ps1
# Dấu chấm đầu dòng là bắt buộc để biến có hiệu lực trong cửa sổ PowerShell hiện tại.

# --- Thông tin MySQL: sửa cho khớp máy của bạn ---
$env:DB_USER = "root"
$env:DB_PASS = "MAT_KHAU_MYSQL_CUA_BAN"
$env:DB_URL  = "jdbc:mysql://localhost:3306/thuvien?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh"

# --- JDK/Maven portable trong ..\.tools (bỏ qua nếu đã cài sẵn trên máy) ---
$tools = Join-Path $PSScriptRoot "..\.tools"
if (Test-Path $tools) {
    $jdk = Get-ChildItem $tools -Directory -Filter "jdk*" | Select-Object -First 1
    $mvn = Join-Path $tools "apache-maven-3.9.9\bin"
    if ($jdk) {
        $env:JAVA_HOME = $jdk.FullName
        $env:PATH = "$($jdk.FullName)\bin;$mvn;$env:PATH"
    }
}

Write-Host "DB_USER=$env:DB_USER  JAVA_HOME=$env:JAVA_HOME"
Write-Host "Run: mvn spring-boot:run   (add `"-Dspring-boot.run.profiles=h2`" to use H2)"
