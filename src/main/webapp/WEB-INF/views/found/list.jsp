<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>招领大厅 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; }
        .navbar { background-color: #1976D2 !important; }
        .navbar-brand, .nav-link { color: #fff !important; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; }
        .table-hover tbody tr:hover { background-color: #f1f8ff; }
        .item-img { width: 50px; height: 50px; object-fit: cover; border-radius: 4px; }
    </style>
</head>
<body>
    <nav class="navbar navbar-expand-lg">
        <div class="container">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/home">校园失物招领系统</a>
            <div class="collapse navbar-collapse">
                <ul class="navbar-nav me-auto">
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/lost/list">寻物大厅</a></li>
                    <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/found/list">招领大厅</a></li>
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/feature">特色内容</a></li>
                </ul>
                <a href="${pageContext.request.contextPath}/profile" class="text-white me-4 text-decoration-none">个人信息</a>
                <a href="${pageContext.request.contextPath}/my/lost" class="text-white me-4 text-decoration-none">我的寻物</a>
                <a href="${pageContext.request.contextPath}/my/found" class="text-white me-4 text-decoration-none">我的招领</a>
                <a href="${pageContext.request.contextPath}/my/claims" class="text-white me-4 text-decoration-none">我的认领</a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">退出</a>
            </div>
        </div>
    </nav>

    <div class="container mt-4" id="app">
        <div class="card p-4">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="text-success mb-0">招领启事</h5>
                <button class="btn btn-success" onclick="window.location.href='${pageContext.request.contextPath}/found/publish'">发布招领</button>
            </div>

            <!-- 搜索栏 -->
            <div class="row mb-3 g-2">
                <div class="col-md-3">
                    <input type="text" class="form-control" v-model="query.keyword" placeholder="物品名称/描述" @keyup.enter="handleSearch">
                </div>
                <div class="col-md-2">
                    <select class="form-select" v-model="query.categoryId">
                        <option value="">全部分类</option>
                        <option v-for="cat in categories" :key="cat.categoryId" :value="cat.categoryId">{{ cat.categoryName }}</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <select class="form-select" v-model="query.status">
                        <option value="">全部状态</option>
                        <option value="approved">待认领</option>
                        <option value="claimed">已认领</option>
                        <option value="returned">已归还</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <button class="btn btn-outline-success w-100" @click="handleSearch">查询</button>
                </div>
            </div>

            <!-- 列表 -->
            <div class="table-responsive">
                <table class="table table-hover align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>物品名称</th>
                            <th>拾获地点</th>
                            <th>拾获时间</th>
                            <th>状态</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-if="loading"><td colspan="5" class="text-center">加载中...</td></tr>
                        <tr v-else-if="list.length === 0"><td colspan="5" class="text-center text-muted">暂无数据</td></tr>
                        <tr v-for="item in list" :key="item.foundId">
                            <td>
                                <div class="d-flex align-items-center">
                                    <!-- 只有当自己是发布者或管理员时，才显示缩略图 -->
                                    <img v-if="item.imagePath && (item.userId === currentUserId || userInfo.role === 'admin')" :src="contextPath + item.imagePath" class="item-img me-2" alt="物品图片">
                                    <span>{{ item.itemName }}</span>
                                </div>
                            </td>
                            <td>{{ item.foundLocation }}</td>
                            <td>{{ item.foundTime }}</td>
                            <td>
                                <span class="badge" :class="getStatusClass(item.status)">{{ getStatusText(item.status) }}</span>
                            </td>
                            <td>
                                <button class="btn btn-sm btn-outline-info me-1" @click="viewDetail(item)">详情</button>
                                <!-- 只有状态为 approved(待认领) 且不是自己的物品时，才显示申请认领 -->
                                <button class="btn btn-sm btn-warning" v-if="item.status === 'approved' && item.userId !== currentUserId" @click="applyClaim(item)">申请认领</button>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <!-- 分页 -->
            <nav class="mt-3">
                <ul class="pagination justify-content-center">
                    <li class="page-item" :class="{ disabled: query.page === 1 }">
                        <a class="page-link" href="#" @click.prevent="changePage(query.page - 1)">上一页</a>
                    </li>
                    <li class="page-item disabled"><span class="page-link">第 {{ query.page }} / {{ totalPages }} 页 (共 {{ total }} 条)</span></li>
                    <li class="page-item" :class="{ disabled: query.page >= totalPages }">
                        <a class="page-link" href="#" @click.prevent="changePage(query.page + 1)">下一页</a>
                    </li>
                </ul>
            </nav>
        </div>

        <!-- 详情弹窗 -->
        <div class="modal fade" id="detailModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">{{ currentItem.itemName }}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <!-- 图片展示：严格使用 currentItem，并且走下载接口 -->
                        <div class="text-center mb-3" v-if="currentItem.imagePath && (currentItem.userId === currentUserId || userInfo.role === 'admin')">
                            <img :src="contextPath + '/api/file/download?foundId=' + currentItem.foundId"
                                 class="img-fluid rounded"
                                 style="max-height: 200px; object-fit: contain;"
                                 alt="物品图片">
                        </div>
                        <p v-else-if="currentItem.imagePath">
                            <strong>物品图片：</strong><span class="text-muted">受保护，需通过认领审核后方可查看</span>
                        </p>

                        <p><strong>拾获时间：</strong>{{ currentItem.foundTime }}</p>
                        <p><strong>拾获地点：</strong>{{ currentItem.foundLocation }}</p>
                        <p><strong>暂存位置：</strong>{{ currentItem.storageLocation || '未填写' }}</p>
                        <p><strong>物品描述：</strong>{{ currentItem.description || '无' }}</p>
                        <p>
                            <strong>当前状态：</strong>
                            <span class="badge" :class="getStatusClass(currentItem.status)">{{ getStatusText(currentItem.status) }}</span>
                        </p>

                        <!-- 联系方式保护逻辑 -->
                        <p>
                            <strong>联系方式：</strong>
                            <span class="text-danger" v-if="currentItem.userId !== currentUserId && userInfo.role !== 'admin'">
                                受保护。如需联系，请发起认领申请，通过审核后系统将自动展示联系方式。
                            </span>
                            <span class="text-primary fw-bold" v-else>
                                {{ currentItem.contactInfo }} (仅自己/管理员可见)
                            </span>
                        </p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">关闭</button>
                    </div>
                </div>
            </div>
        </div>
                <!-- 申请认领弹窗 -->
                <div class="modal fade" id="claimModal" tabindex="-1" aria-hidden="true">
                    <div class="modal-dialog modal-dialog-centered">
                        <div class="modal-content">
                            <div class="modal-header">
                                <h5 class="modal-title">申请认领物品</h5>
                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                            </div>
                            <div class="modal-body">
                                <div class="alert alert-warning py-2" style="font-size: 14px;">
                                    ⚠️ 请详细描述该物品的隐藏特征（如内部物品、刮痕、特殊标记等），以证明您是失主。管理员审核通过后，您将获得发布者的联系方式。
                                </div>
                                <form id="claimForm" @submit.prevent="submitClaim">
                                    <div class="mb-3">
                                        <label class="form-label">防冒领描述 <span class="text-danger">*</span></label>
                                        <textarea class="form-control" v-model="claimForm.claimDescription" rows="4" required placeholder="例如：包里有我的一张尾号1234的银行卡，以及一本写了我名字的笔记本..."></textarea>
                                    </div>
                                </form>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button>
                                <button type="button" class="btn btn-primary" @click="submitClaim" :disabled="isSubmittingClaim">
                                    {{ isSubmittingClaim ? '提交中...' : '提交申请' }}
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/vue.global.prod.js"></script>
    <script src="${pageContext.request.contextPath}/js/axios.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/common.js"></script>
    <script>
        const { createApp } = Vue;

        createApp(
        {
            data()
            {
                return {
                    contextPath: '${pageContext.request.contextPath}',
                    list: [],
                    categories: [],
                    loading: false,
                    total: 0,
                    totalPages: 0,
                    userInfo: {},
                    currentUserId: null,
                    query: {
                        page: 1,
                        pageSize: 10,
                        keyword: '',
                        categoryId: '',
                        status: ''
                    },
                    currentItem: {},
                    modalInstance: null,
                    // 认领申请相关
                    claimForm: {
                        foundId: null,
                        claimDescription: ''
                    },
                    isSubmittingClaim: false,
                    claimModalInstance: null,
                };
            },
            mounted()
            {
                // 获取 URL 参数自动填充搜索条件
                                let urlParams = new URLSearchParams(window.location.search);
                                if (urlParams.has('keyword'))
                                {
                                    this.query.keyword = urlParams.get('keyword');
                                }
                                if (urlParams.has('categoryId'))
                                {
                                    this.query.categoryId = urlParams.get('categoryId');
                                }
                                this.fetchList();

                this.modalInstance = new bootstrap.Modal(document.getElementById('detailModal'));
                this.claimModalInstance = new bootstrap.Modal(document.getElementById('claimModal'));
                this.getCurrentUser();
                this.loadCategories();
                this.fetchList();

            },
            methods:
            {
                getCurrentUser()
                {
                    apiClient.get('/auth/current').then(res =>
                    {
                    this.userInfo = res.data;
                    this.currentUserId = res.data.userId;
                    });
                },
                loadCategories()
                {
                    apiClient.get('/categories/list').then(res => { this.categories = res.data; });
                },
                fetchList()
                {
                    this.loading = true;
                    let params = { page: this.query.page, pageSize: this.query.pageSize };
                    if (this.query.keyword) params.keyword = this.query.keyword;
                    if (this.query.categoryId) params.categoryId = this.query.categoryId;
                    if (this.query.status) params.status = this.query.status;

                    apiClient.get('/found/list', { params: params })
                        .then(res =>
                        {
                            this.list = res.data.list;
                            this.total = res.data.total;
                            this.totalPages = res.data.totalPages;
                            this.loading = false;
                        })
                        .catch(() =>
                        {
                            this.loading = false;
                            alert('加载招领列表失败');
                        });
                },
                handleSearch()
                {
                    this.query.page = 1;
                    this.fetchList();
                },
                changePage(newPage)
                {
                    if (newPage >= 1 && newPage <= this.totalPages)
                    {
                        this.query.page = newPage;
                        this.fetchList();
                    }
                },
                getStatusClass(status)
                {
                    if (status === 'pending') return 'bg-warning text-dark';
                    if (status === 'approved') return 'bg-primary';
                    if (status === 'claimed') return 'bg-info text-dark';
                    if (status === 'returned') return 'bg-success';
                    if (status === 'expired') return 'bg-secondary';
                    if (status === 'rejected') return 'bg-danger';
                    return 'bg-secondary';
                },
                getStatusText(status)
                {
                    if (status === 'pending') return '待审核';
                    if (status === 'approved') return '待认领';
                    if (status === 'claimed') return '已认领';
                    if (status === 'returned') return '已归还';
                    if (status === 'expired') return '已过期';
                    if (status === 'rejected') return '已驳回';
                    return status;
                },
                viewDetail(item)
                {
                    this.currentItem = item;
                    this.modalInstance.show();
                },
                applyClaim(item)
                {
                    // 记录当前要认领的物品ID，并清空之前的输入
                    this.claimForm.foundId = item.foundId;
                    this.claimForm.claimDescription = '';
                    this.claimModalInstance.show(); // 打开弹窗
                },

                // 新增：提交认领申请
                submitClaim()
                {
                    if (!this.claimForm.claimDescription.trim())
                    {
                        alert('请填写防冒领描述');
                        return;
                    }

                    this.isSubmittingClaim = true;

                    // 请求后端接口提交认领
                    // 注：如果后端的路径不是 /claim/apply，请在这里修改
                    apiClient.post('/claim/apply', this.claimForm)
                        .then(res =>
                        {
                            alert('认领申请已提交，请等待管理员审核！');
                            this.claimModalInstance.hide();
                            this.isSubmittingClaim = false;
                        })
                        .catch(err =>
                        {
                            alert('提交失败：' + (err.message || '未知错误'));
                            this.isSubmittingClaim = false;
                        });
                }
            }
        }).mount('#app');
    </script>
</body>
</html>