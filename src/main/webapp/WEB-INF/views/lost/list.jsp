<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>寻物大厅 - 校园失物招领</title>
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
                    <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/lost/list">寻物大厅</a></li>
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/found/list">招领大厅</a></li>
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
                <h5 class="text-primary mb-0">寻物启事</h5>
                <button class="btn btn-primary" @click="goToAdd">发布寻物</button>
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
                        <option value="approved">寻找中</option>
                        <option value="found">已找到</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <button class="btn btn-outline-primary w-100" @click="handleSearch">查询</button>
                </div>
            </div>

            <!-- 表格列表 -->
            <div class="table-responsive">
                <table class="table table-hover align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>物品名称</th>
                            <th>丢失地点</th>
                            <th>丢失时间</th>
                            <th>状态</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-if="loading"><td colspan="5" class="text-center">加载中...</td></tr>
                        <tr v-else-if="list.length === 0"><td colspan="5" class="text-center text-muted">暂无数据</td></tr>
                        <tr v-for="item in list" :key="item.lostId">
                            <td>
                                <div class="d-flex align-items-center">
                                    <img v-if="item.imagePath" :src="contextPath + item.imagePath" class="item-img me-2" alt="物品图片">
                                    <span>{{ item.itemName }}</span>
                                </div>
                            </td>
                            <td>{{ item.lostLocation }}</td>
                            <td>{{ item.lostTime }}</td>
                            <td>
                                <span class="badge" :class="getStatusClass(item.status)">{{ getStatusText(item.status) }}</span>
                            </td>
                            <td>
                                <button class="btn btn-sm btn-outline-info" @click="viewDetail(item)">详情</button>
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
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body">
                        <p><strong>丢失时间：</strong>{{ currentItem.lostTime }}</p>
                        <p><strong>丢失地点：</strong>{{ currentItem.lostLocation }}</p>
                        <p><strong>物品描述：</strong>{{ currentItem.description || '无' }}</p>
                        <p><strong>当前状态：</strong><span class="badge" :class="getStatusClass(currentItem.status)">{{ getStatusText(currentItem.status) }}</span></p>
                        <!-- 判断 contactVisible 是 true 或 1 -->
                        <p v-if="(currentItem.contactVisible === true || currentItem.contactVisible === 1) && currentItem.contactInfo">
                            <strong>联系方式：</strong><span class="text-primary fw-bold">{{ currentItem.contactInfo }}</span>
                        </p>
                        <p v-else>
                            <strong>联系方式：</strong>已隐藏（发布者未公开）
                        </p>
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
                    query: {
                        page: 1,
                        pageSize: 10,
                        keyword: '',
                        categoryId: '',
                        status: ''
                    },
                    currentItem: {},
                    modalInstance: null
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
                this.loadCategories();
                this.fetchList();

            },
            methods:
            {
                loadCategories()
                {
                    apiClient.get('/categories/list')
                        .then(res => { this.categories = res.data; })
                        .catch(err => console.error("获取分类失败", err));
                },
                fetchList()
                {
                    this.loading = true;
                    // 处理空字符串的参数，避免传给后端
                    let params = { page: this.query.page, pageSize: this.query.pageSize };
                    if (this.query.keyword) params.keyword = this.query.keyword;
                    if (this.query.categoryId) params.categoryId = this.query.categoryId;
                    if (this.query.status) params.status = this.query.status;

                    apiClient.get('/lost/list', { params: params })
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
                            alert('加载寻物列表失败');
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
                    if (status === 'found') return 'bg-success';
                    if (status === 'rejected') return 'bg-danger';
                    return 'bg-secondary';
                },
                getStatusText(status)
                {
                    if (status === 'pending') return '待审核';
                    if (status === 'approved') return '寻找中';
                    if (status === 'found') return '已找到';
                    if (status === 'rejected') return '已驳回';
                    return status;
                },
                viewDetail(item)
                {
                    this.currentItem = item;
                    this.modalInstance.show();
                },
                goToAdd()
                {
                    window.location.href = this.contextPath + '/lost/add';
                }
            }
        }).mount('#app');
    </script>
</body>
</html>