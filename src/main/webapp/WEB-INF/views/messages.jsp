<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的消息 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; }
        .navbar { background-color: #1976D2 !important; }
        .navbar-brand, .nav-link { color: #fff !important; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; }
        .sidebar-menu a { display: block; padding: 10px 15px; color: #333; text-decoration: none; border-radius: 4px; margin-bottom: 5px; }
        .sidebar-menu a:hover, .sidebar-menu a.active { background-color: #e3f2fd; color: #1976D2; }
        .unread-row { font-weight: bold; background-color: #fffde7; }
    </style>
</head>
<body>
    <nav class="navbar navbar-expand-lg">
        <div class="container">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/home">校园失物招领系统</a>
            <div class="ms-auto">
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">退出</a>
            </div>
        </div>
    </nav>

    <div class="container mt-4" id="app">
        <div class="row">
            <div class="col-md-3">
                <div class="card p-3">
                    <div class="sidebar-menu">
                        <a href="${pageContext.request.contextPath}/home">返回主页</a>
                        <a href="${pageContext.request.contextPath}/profile">个人信息</a>
                        <a href="${pageContext.request.contextPath}/messages" class="active">我的消息</a>
                        <a href="${pageContext.request.contextPath}/feedback">留言反馈</a>
                    </div>
                </div>
            </div>

            <div class="col-md-9">
                <div class="card p-4">
                    <div class="d-flex justify-content-between align-items-center border-bottom pb-2 mb-3">
                        <h5 class="text-primary mb-0">消息列表</h5>
                        <div>
                            <!-- 新增：一键已读按钮。只有在存在未读消息时才可点击 -->
                            <button class="btn btn-sm btn-outline-success me-2" @click="markAllAsRead" :disabled="!hasUnread">
                                一键已读
                            </button>
                            <button class="btn btn-sm btn-outline-secondary" @click="loadMessages">刷新</button>
                        </div>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th>状态</th>
                                    <th>标题</th>
                                    <th>时间</th>
                                    <th>操作</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-if="list.length === 0"><td colspan="4" class="text-center text-muted">暂无消息</td></tr>
                                <tr v-for="msg in list" :key="msg.messageId" :class="{ 'unread-row': isUnread(msg) }">
                                    <td>
                                        <span class="badge" :class="isUnread(msg) ? 'bg-danger' : 'bg-secondary'">
                                            {{ isUnread(msg) ? '未读' : '已读' }}
                                        </span>
                                    </td>
                                    <td>{{ msg.title }}</td>
                                    <td>{{ msg.createdAt }}</td>
                                    <td>
                                        <button class="btn btn-sm btn-outline-primary" @click="openMessage(msg)">查看</button>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>

                    <!-- 分页 -->
                    <nav class="mt-3">
                        <ul class="pagination justify-content-center">
                            <li class="page-item" :class="{ disabled: page === 1 }">
                                <a class="page-link" href="#" @click.prevent="changePage(page - 1)">上一页</a>
                            </li>
                            <li class="page-item disabled"><span class="page-link">第 {{ page }} / {{ totalPages }} 页</span></li>
                            <li class="page-item" :class="{ disabled: page >= totalPages }">
                                <a class="page-link" href="#" @click.prevent="changePage(page + 1)">下一页</a>
                            </li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>

        <!-- 消息详情弹窗 (Bootstrap Modal) -->
        <div class="modal fade" id="msgModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">{{ currentMsg.title }}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body">
                        <p style="white-space: pre-wrap;">{{ currentMsg.content }}</p>
                        <small class="text-muted">发送时间：{{ currentMsg.createdAt }}</small>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">关闭</button>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/vue.global.prod.js"></script>
    <script src="${pageContext.request.contextPath}/js/axios.min.js"></script>
    <!-- 引入 Bootstrap JS 用于弹窗 -->
    <script src="${pageContext.request.contextPath}/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/common.js"></script>
    <script>
        const { createApp } = Vue;

        createApp(
                {
                    data()
                    {
                        return {
                            list: [],
                            page: 1,
                            pageSize: 10,
                            totalPages: 0,
                            currentMsg: {},
                            modalInstance: null
                        };
                    },
                    computed:
                    {
                        // 计算属性：当前列表中是否还有未读消息
                        hasUnread()
                        {
                            // 只要数组里有一个 isUnread 为 true，就返回 true
                            return this.list.some(msg => msg.isRead === false || msg.isRead === 0);
                        }
                    },
                    mounted()
                    {
                        this.loadMessages();
                        this.modalInstance = new bootstrap.Modal(document.getElementById('msgModal'));
                    },
                    methods:
                    {
                        isUnread(msg)
                        {
                            return msg.isRead === false || msg.isRead === 0;
                        },
                        loadMessages()
                        {
                            apiClient.get('/messages/list', { params: { page: this.page, pageSize: this.pageSize } })
                                .then(res =>
                                {
                                    this.list = res.data.list;
                                    this.totalPages = res.data.totalPages;
                                });
                        },
                        changePage(newPage)
                        {
                            if (newPage >= 1 && newPage <= this.totalPages)
                            {
                                this.page = newPage;
                                this.loadMessages();
                            }
                        },
                        openMessage(msg)
                        {
                            this.currentMsg = msg;
                            this.modalInstance.show();

                            if (this.isUnread(msg))
                            {
                                apiClient.post('/messages/read', { messageId: msg.messageId })
                                    .then(() =>
                                    {
                                        msg.isRead = true;
                                    })
                                    .catch(err => console.error("标记已读失败", err));
                            }
                        },
                        // 新增：一键全部已读方法
                        markAllAsRead()
                        {
                            if (!confirm('确定要将所有消息标记为已读吗？'))
                            {
                                return;
                            }

                            // 调用批量已读接口
                            apiClient.post('/messages/readAll')
                                .then(res =>
                                {
                                    alert('已全部标记为已读');
                                    // 方法一：直接刷新列表
                                    // this.loadMessages();

                                    //方法二（可选，更好的体验）：如果不重新请求后端，直接在前端把本地数据都改掉
                                     this.list.forEach(msg => msg.isRead = true);
                                })
                                .catch(err =>
                                {
                                    alert('操作失败：' + (err.message || '后端接口未就绪'));
                                });
                        }
                    }
                }).mount('#app');
    </script>
</body>
</html>