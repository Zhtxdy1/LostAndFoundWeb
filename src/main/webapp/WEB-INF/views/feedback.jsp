<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>留言反馈 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; }
        .navbar { background-color: #1976D2 !important; }
        .navbar-brand, .nav-link { color: #fff !important; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; }
        .sidebar-menu a { display: block; padding: 10px 15px; color: #333; text-decoration: none; border-radius: 4px; margin-bottom: 5px; }
        .sidebar-menu a:hover, .sidebar-menu a.active { background-color: #e3f2fd; color: #1976D2; }
        .reply-box { background-color: #f8f9fa; border-left: 4px solid #1976D2; padding: 10px; margin-top: 10px; }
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
                        <a href="${pageContext.request.contextPath}/messages">我的消息</a>
                        <a href="${pageContext.request.contextPath}/feedback" class="active">留言反馈</a>
                    </div>
                </div>
            </div>

            <div class="col-md-9">
                <!-- 提交反馈 -->
                <div class="card p-4 mb-4">
                    <h5 class="text-primary border-bottom pb-2 mb-3">提交新反馈</h5>
                    <form @submit.prevent="submitFeedback">
                        <div class="mb-3">
                            <label class="form-label">反馈内容</label>
                            <textarea class="form-control" v-model="newContent" rows="4" required placeholder="请描述您遇到的问题或建议..."></textarea>
                        </div>
                        <div class="text-end">
                            <button type="submit" class="btn btn-primary" :disabled="submitting">
                                {{ submitting ? '提交中...' : '提交反馈' }}
                            </button>
                        </div>
                    </form>
                </div>

                                <!-- 历史记录 -->
                                <div class="card p-4">
                                    <div class="d-flex justify-content-between border-bottom pb-2 mb-3">
                                        <h5 class="text-primary mb-0">我的反馈记录</h5>
                                        <button class="btn btn-sm btn-outline-secondary" @click="loadFeedbackList">刷新</button>
                                    </div>

                                    <div v-if="loadingList" class="text-center text-muted py-4">加载中...</div>
                                    <div v-else-if="list.length === 0" class="text-center text-muted py-4">暂无反馈记录</div>
                                    <div v-else>
                                        <div class="border-bottom pb-3 mb-3" v-for="fb in list" :key="fb.feedbackId">
                                            <div class="d-flex justify-content-between">
                                                <span class="text-secondary small">{{ fb.createdAt }}</span>
                                                <span class="badge" :class="fb.status === 'replied' ? 'bg-success' : 'bg-secondary'">
                                                    {{ fb.status === 'replied' ? '已回复' : '待处理' }}
                                                </span>
                                            </div>
                                            <p class="mt-2 mb-0">{{ fb.content }}</p>

                                            <!-- 管理员回复 -->
                                            <div class="reply-box mt-2" v-if="fb.replyContent">
                                                <strong class="text-primary">管理员回复：</strong>
                                                <p class="mb-0 mt-1 text-dark">{{ fb.replyContent }}</p>
                                            </div>
                                        </div>
                                    </div>

                                    <!-- 新增：分页 -->
                                    <nav class="mt-4" v-if="totalPages > 1">
                                        <ul class="pagination pagination-sm justify-content-center mb-0">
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
    </div>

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
                    newContent: '',
                    submitting: false,
                    list: [],
                    loadingList: false,
                    page: 1,
                    pageSize: 5,
                    totalPages: 1
                };
            },
            mounted()
            {
                this.loadFeedbackList();
            },
            methods:
            {
                submitFeedback()
                {
                    if (!this.newContent.trim())
                    {
                        alert('反馈内容不能为空');
                        return;
                    }
                    this.submitting = true;
                    // 根据 API 文档，提交接口为 POST /api/feedback/add
                    apiClient.post('/feedback/add', { content: this.newContent })
                        .then(res =>
                        {
                            alert('反馈提交成功！');
                            this.newContent = '';
                            this.submitting = false;
                            this.loadFeedbackList(); // 刷新列表
                        })
                        .catch(err =>
                        {
                            alert('提交失败：' + (err.message || '未知错误'));
                            this.submitting = false;
                        });
                },
                // 修改：解构 data.list，并加上分页参数
                loadFeedbackList()
                {
                    this.loadingList = true;
                    apiClient.get('/feedback/my', { params: { page: this.page, pageSize: this.pageSize } })
                        .then(res =>
                        {
                            // 🌟 核心修复：取 res.data.list
                            this.list = res.data.list || [];
                            this.totalPages = res.data.totalPages || 1;
                            this.loadingList = false;
                        })
                        .catch(err =>
                        {
                            console.error("加载反馈记录失败", err);
                            this.loadingList = false;
                        });
                },
                // 新增：翻页
                changePage(newPage)
                {
                    if (newPage >= 1 && newPage <= this.totalPages)
                    {
                        this.page = newPage;
                        this.loadFeedbackList();
                    }
                }
            }
        }).mount('#app');
    </script>
</body>
</html>