<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>403 无权限 - 校园失物招领</title>
    <!-- 使用本地样式，与你之前的页面保持一致 -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body
        {
            background-color: #f5f7fa;
            height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .error-card
        {
            max-width: 500px;
            width: 100%;
            border-radius: 12px;
            box-shadow: 0 8px 24px rgba(0,0,0,0.08);
            border: none;
            padding: 40px 30px;
            text-align: center;
            background-color: #fff;
        }
        .error-icon
        {
            font-size: 80px;
            color: #dc3545;
            margin-bottom: 20px;
        }
        .error-code
        {
            font-size: 48px;
            font-weight: bold;
            color: #1976D2;
            margin-bottom: 10px;
        }
        .error-message
        {
            font-size: 18px;
            color: #6c757d;
            margin-bottom: 30px;
        }
    </style>
</head>
<body>
    <div class="error-card">
        <!-- 这里用了一个简单的 SVG 图标，无需引入外部图片 -->
        <div class="error-icon">
            <svg xmlns="http://www.w3.org/2000/svg" width="80" height="80" fill="currentColor" class="bi bi-shield-lock-fill" viewBox="0 0 16 16">
                <path fill-rule="evenodd" d="M8 0a2 2 0 0 0-2 2v.5a.5.5 0 0 0 1 0V2a1 1 0 0 1 2 0v.5a.5.5 0 0 0 1 0V2a2 2 0 0 0-2-2z"/>
                <path d="M8 9a1 1 0 1 0 0 2 1 1 0 0 0 0-2z"/>
                <path d="M11.5 3H4.5A1.5 1.5 0 0 0 3 4.5v4A1.5 1.5 0 0 0 4.5 10h7a1.5 1.5 0 0 0 1.5-1.5v-4A1.5 1.5 0 0 0 11.5 3zm-6 1a.5.5 0 0 1 .5.5v1a.5.5 0 0 1-1 0v-1a.5.5 0 0 1 .5-.5zm5 0a.5.5 0 0 1 .5.5v1a.5.5 0 0 1-1 0v-1a.5.5 0 0 1 .5-.5z"/>
                <path d="M3 11.5A1.5 1.5 0 0 0 4.5 13h7a1.5 1.5 0 0 0 1.5-1.5V11H3v.5z"/>
            </svg>
        </div>
        <div class="error-code">403 Forbidden</div>
        <div class="error-message">抱歉，您没有权限访问该页面或执行此操作。</div>

        <div class="d-grid gap-2 col-8 mx-auto">
            <button class="btn btn-primary" onclick="window.location.href='${pageContext.request.contextPath}/home'">
                返回系统主页
            </button>
            <button class="btn btn-outline-secondary" onclick="window.location.href='${pageContext.request.contextPath}/logout'">
                切换账号登录
            </button>
        </div>
    </div>
</body>
</html>