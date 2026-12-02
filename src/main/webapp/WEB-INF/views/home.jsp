<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>主页 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; }
        .navbar { background-color: #1976D2 !important; }
        .navbar-brand, .nav-link, .navbar-text { color: #fff !important; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; }
        .announcement-item { border-bottom: 1px dashed #ebeef5; padding: 15px 0; }
        .announcement-item:last-child { border-bottom: none; }
        .badge-dot { position: absolute; top: -5px; right: -10px; padding: 3px 6px; border-radius: 50%; background-color: #dc3545; font-size: 10px; color: white; }
        [v-cloak] { display: none; }
    </style>
</head>
<body>
    <div id="app" v-cloak>
        <!-- 导航栏 -->
        <nav class="navbar navbar-expand-lg">
            <div class="container">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/home">校园失物招领系统</a>
                <div class="collapse navbar-collapse">
                    <ul class="navbar-nav me-auto">
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/lost/list">寻物大厅</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/found/list">招领大厅</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/feature">特色内容</a></li>
                    </ul>
                    <div class="d-flex align-items-center">
                        <span class="navbar-text me-4">
                            欢迎，<strong>{{ userInfo.username || '用户' }}</strong>
                            <span class="badge bg-light text-dark ms-1" v-if="userInfo.role === 'admin'">管理员</span>
                        </span>
                        <!-- 只有管理员才能看到这个按钮 -->
                        <a href="${pageContext.request.contextPath}/admin" class="btn btn-warning btn-sm me-3 fw-bold" v-if="userInfo.role === 'admin'">进入管理员后台</a>
                        <a href="${pageContext.request.contextPath}/messages" class="text-white me-4 position-relative text-decoration-none">
                            我的消息
                            <span class="badge-dot" v-if="unreadCount > 0">{{ unreadCount }}</span>
                        </a>
                        <a href="${pageContext.request.contextPath}/profile" class="text-white me-4 text-decoration-none">个人信息</a>
                        <a href="${pageContext.request.contextPath}/my/lost" class="text-white me-4 text-decoration-none">我的寻物</a>
                        <a href="${pageContext.request.contextPath}/my/found" class="text-white me-4 text-decoration-none">我的招领</a>
                        <a href="${pageContext.request.contextPath}/my/claims" class="text-white me-4 text-decoration-none">我的认领</a>
                        <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">退出</a>
                    </div>
                </div>
            </div>
        </nav>

        <!-- 主体内容 -->
        <div class="container mt-4">
            <div class="row">
                <div class="col-md-8">
                    <div class="card p-4">
                        <h4 class="mb-3 text-primary">📢 系统公告</h4>
                        <div v-if="loadingAnnouncements" class="text-muted">加载中...</div>
                        <div v-else-if="announcements.length === 0" class="text-muted">暂无公告</div>
                        <div v-else>
                            <div class="announcement-item" v-for="ann in announcements" :key="ann.announcementId">
                                <h5 class="mb-1">{{ ann.title }}</h5>
                                <p class="text-muted mb-1" style="font-size: 14px;">{{ ann.content }}</p>
                                <small class="text-secondary">发布时间：{{ ann.createdAt }}</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card p-4">
                        <h4 class="mb-3">快捷入口</h4>
                        <div class="d-grid gap-2">
                            <button class="btn btn-outline-primary" onclick="window.location.href='${pageContext.request.contextPath}/lost/add'">发布寻物启事</button>
                            <button class="btn btn-outline-success" onclick="window.location.href='${pageContext.request.contextPath}/found/publish'">发布招领启事</button>
                            <button class="btn btn-outline-info" onclick="window.location.href='${pageContext.request.contextPath}/feedback'">留言反馈</button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- 引入 Vue 和 Axios -->
    <script src="${pageContext.request.contextPath}/js/vue.global.prod.js"></script>
    <script src="${pageContext.request.contextPath}/js/axios.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/common.js"></script>

    <script>
        const { createApp } = Vue;

        createApp(
        {
            data()
            {
                return {
                    userInfo: {},
                    unreadCount: 0,
                    announcements: [],
                    loadingAnnouncements: false
                };
            },
            mounted()
            {
                this.getCurrentUser();
                this.getUnreadCount();
                this.getAnnouncements();
            },
            methods:
            {
                getCurrentUser()
                {
                    apiClient.get('/auth/current').then(res => { this.userInfo = res.data; });
                },
                getUnreadCount()
                {
                    apiClient.get('/messages/unreadCount')
                        .then(res => { this.unreadCount = res.data.count; })
                        .catch(() => { this.unreadCount = 0; });
                },
                getAnnouncements()
                {
                    this.loadingAnnouncements = true;
                    apiClient.get('/announcements/list', { params: { page: 1, pageSize: 5 } })
                        .then(res =>
                        {
                            this.announcements = res.data.list;
                            this.loadingAnnouncements = false;
                        })
                        .catch(() => {
                            this.loadingAnnouncements = false;
                        });
                }
            }
        }).mount('#app');
    </script>
</body>
</html>