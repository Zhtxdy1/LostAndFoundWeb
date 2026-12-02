<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>注册成功</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <meta http-equiv="refresh" content="3;url=${pageContext.request.contextPath}/login">
    <style>body { background-color: #f5f7fa; height: 100vh; display: flex; align-items: center; justify-content: center; }</style>
</head>
<body>
    <div class="alert alert-success p-5 text-center shadow-sm" style="border-radius: 8px;">
        <h3 class="mb-3">🎉 注册成功！</h3>
        <p class="mb-0 text-muted">系统将在 <span class="text-danger font-weight-bold" id="countdown">3</span> 秒后自动跳转到登录页面...</p>
        <div class="mt-3">
            <a href="${pageContext.request.contextPath}/login" class="btn btn-success">立即跳转</a>
        </div>
    </div>
    <script>
        let time = 3;
        let timer = setInterval(
            function()
            {
                time--;
                document.getElementById('countdown').innerText = time;
                if (time <= 0)
                {
                    clearInterval(timer);
                }
            }, 1000);
    </script>
</body>
</html>