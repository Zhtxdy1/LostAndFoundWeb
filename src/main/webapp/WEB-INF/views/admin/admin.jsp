<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>管理员后台 - 校园失物招领</title>
    <!-- 恢复使用本地静态资源 -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; overflow-x: hidden; }

        /* 后台整体布局 */
        .admin-wrapper { display: flex; height: 100vh; }

        /* 左侧深色侧边栏 */
        .sidebar { width: 250px; background-color: #2b3a4a; color: #b8c7ce; flex-shrink: 0; display: flex; flex-direction: column; }
        .sidebar .brand { padding: 20px; font-size: 20px; font-weight: bold; color: #fff; background-color: #1e2a36; text-align: center; }
        .sidebar-menu { list-style: none; padding: 0; margin: 0; flex: 1; }
        .sidebar-menu li { border-bottom: 1px solid #1e2a36; }
        .sidebar-menu a { display: block; padding: 15px 20px; color: #b8c7ce; text-decoration: none; transition: all 0.3s; }
        .sidebar-menu a:hover, .sidebar-menu a.active { background-color: #1976D2; color: #fff; border-left: 4px solid #fff; padding-left: 16px; }

        /* 右侧主体内容区 */
        .main-content { flex: 1; display: flex; flex-direction: column; overflow-y: auto; }
        .top-header { background-color: #fff; height: 60px; box-shadow: 0 1px 4px rgba(0,21,41,0.08); display: flex; align-items: center; justify-content: space-between; padding: 0 20px; }
        .content-body { padding: 20px; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; }
        [v-cloak] { display: none; }
    </style>
</head>
<body>
    <div id="adminApp" v-cloak>
        <div class="admin-wrapper">
            <!-- 左侧菜单 -->
            <div class="sidebar">
                <div class="brand">校园失物招领后台</div>
                <ul class="sidebar-menu">
                    <li><a href="#" :class="{active: currentView === 'users'}" @click.prevent="switchView('users')">用户管理</a></li>
                    <li><a href="#" :class="{active: currentView === 'categories'}" @click.prevent="switchView('categories')">分类管理</a></li>
                    <li><a href="#" :class="{active: currentView === 'audit'}" @click.prevent="switchView('audit')">审核管理</a></li>
                    <li><a href="#" :class="{active: currentView === 'announcements'}" @click.prevent="switchView('announcements')">公告管理</a></li>
                    <li><a href="#" :class="{active: currentView === 'feedbacks'}" @click.prevent="switchView('feedbacks')">反馈管理</a></li>
                    <li><a href="#" :class="{active: currentView === 'logs'}" @click.prevent="switchView('logs')">系统日志</a></li>
                    <li><a href="#" :class="{active: currentView === 'stats'}" @click.prevent="switchView('stats')">数据统计与工具</a></li>
                    <li><a href="#" :class="{active: currentView === 'settings'}" @click.prevent="switchView('settings')">系统设置与导出</a></li>
                    <li><a href="${pageContext.request.contextPath}/home">返回前台主页</a></li>
                </ul>
            </div>

            <!-- 右侧内容 -->
            <div class="main-content">
                <div class="top-header">
                    <h5 class="mb-0 text-primary">管理员控制台</h5>
                    <div>
                        <span class="me-3">欢迎您，{{ adminInfo.username }}</span>
                        <a href="${pageContext.request.contextPath}/logout" class="btn btn-sm btn-outline-danger">退出登录</a>
                    </div>
                </div>

                <div class="content-body">

                    <!-- ================= 1. 用户管理视图 ================= -->
                    <div class="card p-4" v-if="currentView === 'users'">
                        <div class="d-flex justify-content-between mb-3">
                            <h5 class="text-primary mb-0">用户列表</h5>
                            <div class="d-flex gap-2">
                                <input type="text" class="form-control form-control-sm" placeholder="搜索学号/姓名" v-model="userQuery.keyword" @keyup.enter="loadUsers(1)">
                                <button class="btn btn-sm btn-primary" @click="loadUsers(1)">搜索</button>
                            </div>
                        </div>

                        <div class="table-responsive">
                            <table class="table table-hover align-middle">
                                <thead class="table-light">
                                    <tr>
                                        <th>ID</th>
                                        <th>学号</th>
                                        <th>姓名</th>
                                        <th>院系</th>
                                        <th>联系方式</th>
                                        <th>角色</th>
                                        <th>状态</th>
                                        <th>操作</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-if="loadingUsers"><td colspan="8" class="text-center">加载中...</td></tr>
                                    <tr v-else-if="userList.length === 0"><td colspan="8" class="text-center text-muted">未找到用户</td></tr>
                                    <tr v-for="user in userList" :key="user.userId">
                                        <td>{{ user.userId }}</td>
                                        <td>{{ user.studentId }}</td>
                                        <td>{{ user.username }}</td>
                                        <td>{{ user.department || '-' }}</td>
                                        <td>{{ user.phone }}</td>
                                        <td>
                                            <span class="badge" :class="user.role === 'admin' ? 'bg-danger' : 'bg-secondary'">
                                                {{ user.role === 'admin' ? '管理员' : '普通用户' }}
                                            </span>
                                        </td>
                                        <td>
                                            <span class="badge" :class="user.status === 'active' ? 'bg-success' : 'bg-warning text-dark'">
                                                {{ user.status === 'active' ? '正常' : '禁用' }}
                                            </span>
                                        </td>
                                        <td>
                                            <button class="btn btn-sm"
                                                    :class="user.status === 'active' ? 'btn-outline-warning' : 'btn-outline-success'"
                                                    @click="toggleUserStatus(user)"
                                                    :disabled="user.role === 'admin'">
                                                {{ user.status === 'active' ? '禁用' : '启用' }}
                                            </button>
                                            <button class="btn btn-sm btn-outline-primary ms-1" @click="resetPassword(user)" :disabled="user.role === 'admin'">重置密码</button>
                                            <button class="btn btn-sm btn-outline-danger ms-1" @click="deleteUser(user)" :disabled="user.role === 'admin'">删除</button>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>

                        <nav class="mt-3">
                            <ul class="pagination pagination-sm justify-content-center">
                                <li class="page-item" :class="{ disabled: userQuery.page === 1 }">
                                    <a class="page-link" href="#" @click.prevent="loadUsers(userQuery.page - 1)">上一页</a>
                                </li>
                                <li class="page-item disabled"><span class="page-link">第 {{ userQuery.page }} / {{ userTotalPages }} 页</span></li>
                                <li class="page-item" :class="{ disabled: userQuery.page >= userTotalPages }">
                                    <a class="page-link" href="#" @click.prevent="loadUsers(userQuery.page + 1)">下一页</a>
                                </li>
                            </ul>
                        </nav>
                    </div>

                    <!-- ================= 2. 分类管理视图 ================= -->
                    <div class="card p-4" v-if="currentView === 'categories'">
                        <div class="d-flex justify-content-between mb-3">
                            <h5 class="text-primary mb-0">分类列表</h5>
                            <button class="btn btn-sm btn-primary" @click="openCategoryModal()">新增分类</button>
                        </div>

                        <div class="table-responsive">
                            <table class="table table-hover align-middle w-50">
                                <thead class="table-light">
                                    <tr>
                                        <th>ID</th>
                                        <th>分类名称</th>
                                        <th>操作</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-if="loadingCats"><td colspan="3" class="text-center">加载中...</td></tr>
                                    <tr v-for="cat in categoryList" :key="cat.categoryId">
                                        <td>{{ cat.categoryId }}</td>
                                        <td>{{ cat.categoryName }}</td>
                                        <td>
                                            <button class="btn btn-sm btn-outline-primary me-1" @click="openCategoryModal(cat)">编辑</button>
                                            <button class="btn btn-sm btn-outline-danger" @click="deleteCategory(cat.categoryId)">删除</button>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <!-- ================= 3. 审核管理视图 ================= -->
                    <div class="card p-4" v-if="currentView === 'audit'">
                        <h5 class="text-primary border-bottom pb-2 mb-3">审核中心</h5>

                        <!-- Tab 切换 -->
                        <ul class="nav nav-tabs mb-3">
                            <li class="nav-item">
                                <a class="nav-link" :class="{active: auditTab === 'lost'}" href="#" @click.prevent="switchAuditTab('lost')">寻物审核</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" :class="{active: auditTab === 'found'}" href="#" @click.prevent="switchAuditTab('found')">招领审核</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" :class="{active: auditTab === 'claims'}" href="#" @click.prevent="switchAuditTab('claims')">认领审核</a>
                            </li>
                        </ul>

                        <!-- 3.1 寻物审核 -->
                        <div v-if="auditTab === 'lost'">
                            <table class="table table-hover align-middle text-center">
                                <thead class="table-light">
                                    <tr>
                                        <th>ID</th>
                                        <th>物品名称</th>
                                        <th>丢失地点</th>
                                        <th>丢失时间</th>
                                        <th>操作</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-if="auditLostList.length === 0"><td colspan="5" class="text-muted">暂无待审核寻物</td></tr>
                                    <tr v-for="item in auditLostList" :key="item.lostId">
                                        <td>{{ item.lostId }}</td>
                                        <td>{{ item.itemName }}</td>
                                        <td>{{ item.lostLocation }}</td>
                                        <td>{{ item.lostTime }}</td>
                                        <td>
                                            <button class="btn btn-sm btn-success me-1" @click="auditItem('lost', item.lostId, true)">通过</button>
                                            <button class="btn btn-sm btn-danger" @click="auditItem('lost', item.lostId, false)">驳回</button>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>

                        <!-- 3.2 招领审核 -->
                        <div v-if="auditTab === 'found'">
                            <table class="table table-hover align-middle text-center">
                                <thead class="table-light">
                                    <tr>
                                        <th>ID</th>
                                        <th>物品名称</th>
                                        <th>拾获地点</th>
                                        <th>拾获时间</th>
                                        <th>操作</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-if="auditFoundList.length === 0"><td colspan="5" class="text-muted">暂无待审核招领</td></tr>
                                    <tr v-for="item in auditFoundList" :key="item.foundId">
                                        <td>{{ item.foundId }}</td>
                                        <td>{{ item.itemName }}</td>
                                        <td>{{ item.foundLocation }}</td>
                                        <td>{{ item.foundTime }}</td>
                                        <td>
                                            <button class="btn btn-sm btn-success me-1" @click="auditItem('found', item.foundId, true)">通过</button>
                                            <button class="btn btn-sm btn-danger" @click="auditItem('found', item.foundId, false)">驳回</button>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>

                        <!-- 3.3 认领审核 -->
                        <div v-if="auditTab === 'claims'">
                            <table class="table table-hover align-middle text-center">
                                <thead class="table-light">
                                    <tr>
                                        <th>ID</th>
                                        <th>关联物品</th>
                                        <th>申请人</th>
                                        <th>认领描述</th>
                                        <th>申请时间</th>
                                        <th>操作</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-if="auditClaimList.length === 0"><td colspan="6" class="text-muted">暂无待审核认领</td></tr>
                                    <tr v-for="item in auditClaimList" :key="item.claimId">
                                        <td>{{ item.claimId }}</td>
                                        <td>{{ item.itemName || item.foundId }}</td>
                                        <td>{{ item.username || item.userId }}</td>
                                        <td class="text-truncate" style="max-width: 200px;" :title="item.claimDescription">{{ item.claimDescription }}</td>
                                        <td>{{ item.createdAt }}</td>
                                        <td>
                                            <button class="btn btn-sm btn-success me-1" @click="auditItem('claims', item.claimId, true)">通过</button>
                                            <button class="btn btn-sm btn-danger" @click="auditItem('claims', item.claimId, false)">驳回</button>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                                        <!-- ================= 4. 公告管理视图 ================= -->
                                        <div class="card p-4" v-if="currentView === 'announcements'">
                                            <div class="d-flex justify-content-between mb-3">
                                                <h5 class="text-primary mb-0">公告列表</h5>
                                                <button class="btn btn-sm btn-primary" @click="openAnnModal()">发布新公告</button>
                                            </div>

                                            <div class="table-responsive">
                                                <table class="table table-hover align-middle">
                                                    <thead class="table-light">
                                                        <tr>
                                                            <th>ID</th>
                                                            <th>标题</th>
                                                            <th>内容</th>
                                                            <th>发布时间</th>
                                                            <th>操作</th>
                                                        </tr>
                                                    </thead>
                                                    <tbody>
                                                        <tr v-if="loadingAnn"><td colspan="5" class="text-center">加载中...</td></tr>
                                                        <tr v-else-if="announcementList.length === 0"><td colspan="5" class="text-center text-muted">暂无公告</td></tr>
                                                        <tr v-for="ann in announcementList" :key="ann.announcementId">
                                                            <td>{{ ann.announcementId }}</td>
                                                            <td>{{ ann.title }}</td>
                                                            <td class="text-truncate" style="max-width: 300px;" :title="ann.content">{{ ann.content }}</td>
                                                            <td>{{ ann.createdAt }}</td>
                                                            <td>
                                                                <button class="btn btn-sm btn-outline-primary me-1" @click="openAnnModal(ann)">编辑</button>
                                                                <button class="btn btn-sm btn-outline-danger" @click="deleteAnnouncement(ann.announcementId)">删除</button>
                                                            </td>
                                                        </tr>
                                                    </tbody>
                                                </table>
                                            </div>

                                            <!-- 分页 -->
                                            <nav class="mt-3">
                                                <ul class="pagination pagination-sm justify-content-center">
                                                    <li class="page-item" :class="{ disabled: annQuery.page === 1 }">
                                                        <a class="page-link" href="#" @click.prevent="loadAnnouncements(annQuery.page - 1)">上一页</a>
                                                    </li>
                                                    <li class="page-item disabled"><span class="page-link">第 {{ annQuery.page }} / {{ annTotalPages }} 页</span></li>
                                                    <li class="page-item" :class="{ disabled: annQuery.page >= annTotalPages }">
                                                        <a class="page-link" href="#" @click.prevent="loadAnnouncements(annQuery.page + 1)">下一页</a>
                                                    </li>
                                                </ul>
                                            </nav>
                                        </div>

                                        <!-- ================= 5. 留言反馈管理 ================= -->
                                        <div class="card p-4" v-if="currentView === 'feedbacks'">
                                            <div class="d-flex justify-content-between mb-3">
                                                <h5 class="text-primary mb-0">留言反馈管理</h5>
                                                <div class="d-flex gap-2">
                                                    <select class="form-select form-select-sm" v-model="fbQuery.status" @change="loadFeedbacks(1)">
                                                        <option value="">全部状态</option>
                                                        <option value="unread">未处理</option>
                                                        <option value="replied">已回复</option>
                                                    </select>
                                                </div>
                                            </div>

                                            <div class="table-responsive">
                                                <table class="table table-hover align-middle">
                                                    <thead class="table-light">
                                                        <tr>
                                                            <th>ID</th>
                                                            <th>用户ID</th>
                                                            <th>反馈内容</th>
                                                            <th>状态</th>
                                                            <th>提交时间</th>
                                                            <th>操作</th>
                                                        </tr>
                                                    </thead>
                                                    <tbody>
                                                        <tr v-if="loadingFb"><td colspan="6" class="text-center">加载中...</td></tr>
                                                        <tr v-else-if="feedbackList.length === 0"><td colspan="6" class="text-center text-muted">暂无反馈数据</td></tr>
                                                        <tr v-for="fb in feedbackList" :key="fb.feedbackId">
                                                            <td>{{ fb.feedbackId }}</td>
                                                            <td>{{ fb.userId }}</td>
                                                            <td class="text-truncate" style="max-width: 300px;" :title="fb.content">{{ fb.content }}</td>
                                                            <td>
                                                                <span class="badge" :class="fb.status === 'unread' ? 'bg-danger' : 'bg-success'">
                                                                    {{ fb.status === 'unread' ? '未处理' : '已回复' }}
                                                                </span>
                                                            </td>
                                                            <td>{{ fb.createdAt }}</td>
                                                            <td>
                                                                <button class="btn btn-sm btn-primary me-1" @click="openReplyModal(fb)">回复</button>
                                                                <button class="btn btn-sm btn-outline-danger" @click="deleteFeedback(fb.feedbackId)">删除</button>
                                                            </td>
                                                        </tr>
                                                    </tbody>
                                                </table>
                                            </div>

                                            <!-- 分页 -->
                                            <nav class="mt-3">
                                                <ul class="pagination pagination-sm justify-content-center">
                                                    <li class="page-item" :class="{ disabled: fbQuery.page === 1 }">
                                                        <a class="page-link" href="#" @click.prevent="loadFeedbacks(fbQuery.page - 1)">上一页</a>
                                                    </li>
                                                    <li class="page-item disabled"><span class="page-link">第 {{ fbQuery.page }} / {{ fbTotalPages }} 页</span></li>
                                                    <li class="page-item" :class="{ disabled: fbQuery.page >= fbTotalPages }">
                                                        <a class="page-link" href="#" @click.prevent="loadFeedbacks(fbQuery.page + 1)">下一页</a>
                                                    </li>
                                                </ul>
                                            </nav>
                                        </div>

                                        <!-- ================= 6. 系统日志管理 ================= -->
                                        <div class="card p-4" v-if="currentView === 'logs'">
                                            <h5 class="text-primary border-bottom pb-2 mb-3">系统操作日志</h5>
                                            <div class="table-responsive">
                                                <table class="table table-hover align-middle">
                                                    <thead class="table-light">
                                                        <tr>
                                                            <th>ID</th>
                                                            <th>操作人ID</th>
                                                            <th>操作动作</th>
                                                            <th>操作详情</th>
                                                            <th>操作时间</th>
                                                        </tr>
                                                    </thead>
                                                    <tbody>
                                                        <tr v-if="loadingLog"><td colspan="5" class="text-center">加载中...</td></tr>
                                                        <tr v-else-if="logList.length === 0"><td colspan="5" class="text-center text-muted">暂无日志数据</td></tr>
                                                        <tr v-for="log in logList" :key="log.logId">
                                                            <td>{{ log.logId }}</td>
                                                            <td>{{ log.userId || '系统' }}</td>
                                                            <td><span class="badge bg-secondary">{{ log.action }}</span></td>
                                                            <td class="text-truncate" style="max-width: 400px;" :title="log.content">{{ log.content }}</td>
                                                            <td>{{ log.createdAt }}</td>
                                                        </tr>
                                                    </tbody>
                                                </table>
                                            </div>

                                            <!-- 分页 -->
                                            <nav class="mt-3">
                                                <ul class="pagination pagination-sm justify-content-center">
                                                    <li class="page-item" :class="{ disabled: logQuery.page === 1 }">
                                                        <a class="page-link" href="#" @click.prevent="loadLogs(logQuery.page - 1)">上一页</a>
                                                    </li>
                                                    <li class="page-item disabled"><span class="page-link">第 {{ logQuery.page }} / {{ logTotalPages }} 页</span></li>
                                                    <li class="page-item" :class="{ disabled: logQuery.page >= logTotalPages }">
                                                        <a class="page-link" href="#" @click.prevent="loadLogs(logQuery.page + 1)">下一页</a>
                                                    </li>
                                                </ul>
                                            </nav>
                                        </div>

                                        <!-- ================= 7. 数据统计看板 ================= -->
                                        <div class="card p-4" v-if="currentView === 'stats'">
                                            <h5 class="text-primary border-bottom pb-2 mb-3">数据统计看板</h5>

                                            <!-- 顶部数据卡片 -->
                                            <div class="row g-3 mb-4">
                                                <div class="col-md-3">
                                                    <div class="card bg-primary text-white p-3">
                                                        <h6>今日新增寻物</h6>
                                                        <h3 class="mb-0">{{ stats.todayStats?.lostCount || 0 }}</h3>
                                                    </div>
                                                </div>
                                                <div class="col-md-3">
                                                    <div class="card bg-success text-white p-3">
                                                        <h6>今日新增招领</h6>
                                                        <h3 class="mb-0">{{ stats.todayStats?.foundCount || 0 }}</h3>
                                                    </div>
                                                </div>
                                                <div class="col-md-3">
                                                    <div class="card bg-info text-white p-3">
                                                        <h6>本月寻物总量</h6>
                                                        <h3 class="mb-0">{{ stats.monthStats?.lostCount || 0 }}</h3>
                                                    </div>
                                                </div>
                                                <div class="col-md-3">
                                                    <div class="card bg-warning text-dark p-3">
                                                        <h6>本月招领总量</h6>
                                                        <h3 class="mb-0">{{ stats.monthStats?.foundCount || 0 }}</h3>
                                                    </div>
                                                </div>
                                            </div>

                                            <!-- 图表区域 -->
                                            <div class="row g-4">
                                                <div class="col-md-6">
                                                    <div class="card p-3 h-100">
                                                        <h6 class="text-secondary">近6个月发布趋势</h6>
                                                        <div id="trendChart" style="height: 300px;"></div>
                                                    </div>
                                                </div>
                                                <div class="col-md-6">
                                                    <div class="card p-3 h-100">
                                                        <h6 class="text-secondary">分类物品统计</h6>
                                                        <div id="categoryChart" style="height: 300px;"></div>
                                                    </div>
                                                </div>
                                                <div class="col-md-6">
                                                    <div class="card p-3 h-100">
                                                        <h6 class="text-secondary">热门丢失地点排行 (Top 5)</h6>
                                                        <ul class="list-group list-group-flush mt-2">
                                                            <li class="list-group-item d-flex justify-content-between align-items-center" v-for="(loc, index) in stats.locationStats" :key="index">
                                                                <span><span class="badge bg-secondary me-2">{{ index + 1 }}</span>{{ loc.location }}</span>
                                                                <span class="badge bg-primary rounded-pill">{{ loc.count }} 次</span>
                                                            </li>
                                                        </ul>
                                                    </div>
                                                </div>
                                                <div class="col-md-6">
                                                    <div class="card p-3 h-100">
                                                        <h6 class="text-secondary">用户活跃度/贡献排行榜</h6>
                                                        <ul class="list-group list-group-flush mt-2">
                                                            <li class="list-group-item d-flex justify-content-between align-items-center" v-for="(user, index) in stats.ranking" :key="index">
                                                                <span><span class="badge bg-success me-2">{{ index + 1 }}</span>{{ user.username || ('用户ID: ' + user.userId) }}</span>
                                                                <span class="text-danger fw-bold">{{ user.count }} 条发布</span>
                                                            </li>
                                                        </ul>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- ================= 8. 系统设置与导出 ================= -->
                                        <div class="card p-4" v-if="currentView === 'settings'">
                                            <h5 class="text-primary border-bottom pb-2 mb-4">系统设置与数据管理</h5>

                                            <div class="row g-4">
                                                <div class="col-md-4">
                                                    <div class="card h-100">
                                                        <div class="card-body">
                                                            <h6 class="card-title fw-bold">📊 Excel 数据导出</h6>
                                                            <p class="card-text text-muted small">将系统内的寻物和招领数据导出为 Excel 表格文件，用于存档或分析。</p>
                                                            <div class="d-grid gap-2">
                                                                <button class="btn btn-outline-success" @click="downloadFile('/admin/export/items?type=lost', '寻物数据.xlsx')">导出寻物数据</button>
                                                                <button class="btn btn-outline-success" @click="downloadFile('/admin/export/items?type=found', '招领数据.xlsx')">导出招领数据</button>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>

                                                <div class="col-md-4">
                                                    <div class="card h-100">
                                                        <div class="card-body">
                                                            <h6 class="card-title fw-bold">💾 数据库备份</h6>
                                                            <p class="card-text text-muted small">下载当前系统的完整数据库 SQL 备份文件，以防数据丢失。</p>
                                                            <div class="d-grid gap-2 mt-4">
                                                                <button class="btn btn-outline-primary" @click="downloadFile('/admin/backup/download', 'backup.sql')">下载数据库备份</button>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>

                                                <div class="col-md-4">
                                                    <div class="card h-100">
                                                        <div class="card-body">
                                                            <h6 class="card-title fw-bold">⏱ 手动触发过期检查</h6>
                                                            <p class="card-text text-muted small">立即执行一次过期物品清理，将超过30天未认领的招领启事标记为 expired。</p>
                                                            <div class="d-grid gap-2 mt-4">
                                                                <button class="btn btn-outline-warning" @click="triggerExpireCheck">立即执行检查</button>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>


                </div>
            </div>
        </div>

        <!-- 分类 新增/编辑 弹窗 -->
        <div class="modal fade" id="categoryModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">{{ catForm.categoryId ? '编辑分类' : '新增分类' }}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label">分类名称</label>
                            <input type="text" class="form-control" v-model="catForm.categoryName" required>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button>
                        <button type="button" class="btn btn-primary" @click="saveCategory">保存</button>
                    </div>
                </div>
            </div>
        </div>

                        <!-- 公告 新增/编辑 弹窗 -->
                        <div class="modal fade" id="annModal" tabindex="-1" aria-hidden="true">
                            <div class="modal-dialog modal-lg">
                                <div class="modal-content">
                                    <div class="modal-header">
                                        <h5 class="modal-title">{{ annForm.announcementId ? '编辑公告' : '发布新公告' }}</h5>
                                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                                    </div>
                                    <div class="modal-body">
                                        <div class="mb-3">
                                            <label class="form-label">公告标题 <span class="text-danger">*</span></label>
                                            <input type="text" class="form-control" v-model="annForm.title" required placeholder="请输入公告标题">
                                        </div>
                                        <div class="mb-3">
                                            <label class="form-label">公告内容 <span class="text-danger">*</span></label>
                                            <textarea class="form-control" v-model="annForm.content" rows="5" required placeholder="请输入公告内容..."></textarea>
                                        </div>
                                    </div>
                                    <div class="modal-footer">
                                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button>
                                        <button type="button" class="btn btn-primary" @click="saveAnnouncement">保存并发布</button>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- 回复反馈弹窗 -->
                        <div class="modal fade" id="replyModal" tabindex="-1" aria-hidden="true">
                            <div class="modal-dialog">
                                <div class="modal-content">
                                    <div class="modal-header">
                                        <h5 class="modal-title">回复用户反馈</h5>
                                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                                    </div>
                                    <div class="modal-body">
                                        <div class="alert alert-light border">
                                            <strong>用户反馈：</strong><br>
                                            {{ currentFeedback.content }}
                                        </div>
                                        <div class="mb-3">
                                            <label class="form-label">管理员回复 <span class="text-danger">*</span></label>
                                            <textarea class="form-control" v-model="replyContent" rows="4" placeholder="请输入回复内容..."></textarea>
                                        </div>
                                    </div>
                                    <div class="modal-footer">
                                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button>
                                        <button type="button" class="btn btn-primary" @click="submitReply">发送回复</button>
                                    </div>
                                </div>
                            </div>
                        </div>


    </div>

    <!-- 本地依赖 -->
    <script src="${pageContext.request.contextPath}/js/vue.global.prod.js"></script>
    <script src="${pageContext.request.contextPath}/js/axios.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/common.js"></script>
    <script src="${pageContext.request.contextPath}/js/echarts.min.js"></script>

    <script>
        const { createApp } = Vue;

        createApp(
        {
            data()
            {
                return {
                    currentView: 'users',
                    adminInfo: {},

                    // --- 用户管理数据 ---
                    userList: [],
                    loadingUsers: false,
                    userQuery: { page: 1, pageSize: 10, keyword: '' },
                    userTotalPages: 1,

                    // --- 分类管理数据 ---
                    categoryList: [],
                    loadingCats: false,
                    catForm: { categoryId: null, categoryName: '' },
                    catModalInstance: null,

                    // --- 审核管理数据 ---
                    auditTab: 'lost',
                    auditLostList: [],
                    auditFoundList: [],
                    auditClaimList: [],

                                        // --- 公告管理数据 ---
                                        announcementList: [],
                                        loadingAnn: false,
                                        annQuery: { page: 1, pageSize: 10 },
                                        annTotalPages: 1,
                                        annForm: { announcementId: null, title: '', content: '' },
                                        annModalInstance: null,

                                        // --- 反馈管理数据 ---
                                        feedbackList: [],
                                        loadingFb: false,
                                        fbQuery: { page: 1, pageSize: 10, status: '' },
                                        fbTotalPages: 1,
                                        currentFeedback: {},
                                        replyContent: '',
                                        replyModalInstance: null,

                                        // --- 日志管理数据 ---
                                        logList: [],
                                        loadingLog: false,
                                        logQuery: { page: 1, pageSize: 10 },
                                        logTotalPages: 1,

                                        // --- 数据统计 ---
                                        stats:
                                        {
                                            todayStats: {},
                                            monthStats: {},
                                            locationStats: [],
                                            ranking: []
                                        },
                                        chartInstances:
                                        {
                                            trend: null,
                                            category: null,
                                        },
                                        trendData: [],
                                        categoryData: []

                };
            },
            mounted()
            {
                this.checkAdmin();
                this.loadUsers(1);

                // 初始化弹窗实例
                this.catModalInstance = new bootstrap.Modal(document.getElementById('categoryModal'));
                this.annModalInstance = new bootstrap.Modal(document.getElementById('annModal'));
                this.replyModalInstance = new bootstrap.Modal(document.getElementById('replyModal'));
            },
            methods:
            {
                // ========= 权限与视图 =========
                checkAdmin()
                {
                    apiClient.get('/auth/current').then(res =>
                    {
                        if (res.data.role !== 'admin')
                        {
                            alert('您无权访问后台');
                            window.location.href = '${pageContext.request.contextPath}/home';
                        }
                        else
                        {
                            this.adminInfo = res.data;
                        }
                    });
                },
                switchView(view)
                {
                    this.currentView = view;
                    if (view === 'categories' && this.categoryList.length === 0)
                    {
                        this.loadCategories();
                    }
                    else if (view === 'audit')
                    {
                        this.loadAuditData();
                    }
                    else if (view === 'announcements' && this.announcementList.length === 0) // 新增这块
                    {
                    this.loadAnnouncements(1);
                    }
                    else if (view === 'feedbacks' && this.feedbackList.length === 0)
                    {
                    this.loadFeedbacks(1);
                    }
                    else if (view === 'logs' && this.logList.length === 0)
                    {
                    this.loadLogs(1);
                    }
                    else if (view === 'stats')
                    {
                    this.loadStats();
                    }
                },

                // ========= 用户管理 =========
                loadUsers(page)
                {
                    if (page < 1 || page > this.userTotalPages) return;
                    this.userQuery.page = page;
                    this.loadingUsers = true;
                    apiClient.get('/admin/users/list', { params: this.userQuery })
                        .then(res =>
                        {
                            this.userList = res.data.list;
                            this.userTotalPages = res.data.totalPages;
                            this.loadingUsers = false;
                        })
                        .catch(() => { this.loadingUsers = false; });
                },
                toggleUserStatus(user)
                {
                    let newStatus = user.status === 'active' ? 'disabled' : 'active';
                    let actionText = newStatus === 'disabled' ? '禁用' : '启用';
                    if (!confirm(`确定要${actionText}用户 ${user.username} 吗？`)) return;

                    apiClient.post('/admin/users/status', { userId: user.userId, status: newStatus })
                        .then(() => { alert('操作成功'); this.loadUsers(this.userQuery.page); })
                        .catch(err => alert(err.message || '操作失败'));
                },
                resetPassword(user)
                {
                    if (!confirm(`确定要重置用户 ${user.username} 的密码为 123456 吗？`)) return;
                    apiClient.post('/admin/users/resetPassword', { userId: user.userId })
                        .then(() => { alert('密码已重置为 123456'); })
                        .catch(err => alert(err.message || '重置失败'));
                },
                deleteUser(user)
                {
                    if (!confirm(`【高风险】确定要永久删除用户 ${user.username} 吗？该操作不可逆！`)) return;
                    apiClient.post('/admin/users/delete', { userId: user.userId })
                        .then(() => { alert('删除成功'); this.loadUsers(this.userQuery.page); })
                        .catch(err => alert(err.message || '删除失败'));
                },

                // ========= 分类管理 =========
                loadCategories()
                {
                    this.loadingCats = true;
                    apiClient.get('/admin/categories/list')
                        .then(res =>
                        {
                            this.categoryList = res.data;
                            this.loadingCats = false;
                        })
                        .catch(() => { this.loadingCats = false; });
                },
                openCategoryModal(cat = null)
                {
                    if (cat)
                    {
                        this.catForm = { categoryId: cat.categoryId, categoryName: cat.categoryName };
                    }
                    else
                    {
                        this.catForm = { categoryId: null, categoryName: '' };
                    }
                    this.catModalInstance.show();
                },
                saveCategory()
                {
                    if (!this.catForm.categoryName.trim())
                    {
                        alert('分类名称不能为空');
                        return;
                    }

                    let url = this.catForm.categoryId ? '/admin/categories/update' : '/admin/categories/add';
                    apiClient.post(url, this.catForm)
                        .then(() =>
                        {
                            alert('保存成功');
                            this.catModalInstance.hide();
                            this.loadCategories();
                        })
                        .catch(err => alert(err.message || '保存失败'));
                },
                deleteCategory(catId)
                {
                    if (!confirm('确定要删除该分类吗？如果有物品关联该分类，将无法删除。')) return;

                    apiClient.post('/admin/categories/delete', { categoryId: catId })
                        .then(() =>
                        {
                            alert('删除成功');
                            this.loadCategories();
                        })
                        .catch(err => alert(err.message || '删除失败，可能被引用'));
                },

                // ========= 审核管理 =========
                switchAuditTab(tab)
                {
                    this.auditTab = tab;
                    this.loadAuditData();
                },
                loadAuditData()
                {
                    if (this.auditTab === 'lost')
                    {
                        apiClient.get('/admin/audit/lost/list', { params: { page: 1, pageSize: 50 } })
                            .then(res => { this.auditLostList = res.data.list; })
                            .catch(err => alert('加载寻物审核失败'));
                    }
                    else if (this.auditTab === 'found')
                    {
                        apiClient.get('/admin/audit/found/list', { params: { page: 1, pageSize: 50 } })
                            .then(res => { this.auditFoundList = res.data.list; })
                            .catch(err => alert('加载招领审核失败'));
                    }
                    else if (this.auditTab === 'claims')
                    {
                        apiClient.get('/admin/audit/claims/list', { params: { page: 1, pageSize: 50 } })
                            .then(res => { this.auditClaimList = res.data.list; })
                            .catch(err => alert('加载认领审核失败'));
                    }
                },
                auditItem(type, id, approved)
                {
                    let remark = '';
                    if (!approved)
                    {
                        // 驳回要求填写备注
                        remark = prompt('请输入驳回原因（必填）：');
                        if (remark === null) return; // 用户点击取消
                        if (remark.trim() === '')
                        {
                            alert('驳回原因不能为空');
                            return;
                        }
                    }

                    let url = '/admin/audit/' + (type === 'claims' ? 'claims' : type);
                    let payload = {};

                    // 构造不同的参数名
                    if (type === 'lost') payload.lostId = id;
                    if (type === 'found') payload.foundId = id;
                    if (type === 'claims') payload.claimId = id;

                    payload.approved = approved;
                    payload.remark = remark;

                    apiClient.post(url, payload)
                        .then(() =>
                        {
                            alert('审核操作成功');
                            this.loadAuditData(); // 刷新列表
                        })
                        .catch(err => alert(err.message || '审核失败'));
                },
                                // ========= 公告管理 =========
                                loadAnnouncements(page)
                                {
                                    if (page < 1 || page > this.annTotalPages) return;
                                    this.annQuery.page = page;
                                    this.loadingAnn = true;
                                    apiClient.get('/admin/announcements/list', { params: this.annQuery })
                                        .then(res =>
                                        {
                                            this.announcementList = res.data.list;
                                            this.annTotalPages = res.data.totalPages;
                                            this.loadingAnn = false;
                                        })
                                        .catch(() => { this.loadingAnn = false; });
                                },
                                openAnnModal(ann = null)
                                {
                                    if (ann)
                                    {
                                        this.annForm = {
                                            announcementId: ann.announcementId,
                                            title: ann.title,
                                            content: ann.content
                                        };
                                    }
                                    else
                                    {
                                        this.annForm = { announcementId: null, title: '', content: '' };
                                    }
                                    this.annModalInstance.show();
                                },
                                saveAnnouncement()
                                {
                                    if (!this.annForm.title.trim() || !this.annForm.content.trim())
                                    {
                                        alert('标题和内容不能为空');
                                        return;
                                    }

                                    let url = this.annForm.announcementId ? '/admin/announcements/update' : '/admin/announcements/add';
                                    apiClient.post(url, this.annForm)
                                        .then(() =>
                                        {
                                            alert('保存成功');
                                            this.annModalInstance.hide();
                                            this.loadAnnouncements(this.annQuery.page);
                                        })
                                        .catch(err => alert(err.message || '保存失败'));
                                },
                                deleteAnnouncement(annId)
                                {
                                    if (!confirm('确定要删除该公告吗？')) return;

                                    apiClient.post('/admin/announcements/delete', { announcementId: annId })
                                        .then(() =>
                                        {
                                            alert('删除成功');
                                            this.loadAnnouncements(this.annQuery.page);
                                        })
                                        .catch(err => alert(err.message || '删除失败'));
                                },

                            // ========= 反馈管理 =========
                            loadFeedbacks(page)
                            {
                                if (page < 1 || page > this.fbTotalPages) return;
                                this.fbQuery.page = page;
                                this.loadingFb = true;
                                apiClient.get('/admin/feedbacks/list', { params: this.fbQuery })
                                    .then(res =>
                                    {
                                        this.feedbackList = res.data.list;
                                        this.fbTotalPages = res.data.totalPages;
                                        this.loadingFb = false;
                                    })
                                    .catch(() => { this.loadingFb = false; });
                            },
                            openReplyModal(fb)
                            {
                                this.currentFeedback = fb;
                                this.replyContent = fb.replyContent || ''; // 如果已回复，回显
                                this.replyModalInstance.show();
                            },
                            submitReply()
                            {
                                if (!this.replyContent.trim())
                                {
                                    alert('回复内容不能为空');
                                    return;
                                }

                                apiClient.post('/admin/feedbacks/reply', {
                                    feedbackId: this.currentFeedback.feedbackId,
                                    replyContent: this.replyContent
                                })
                                .then(() =>
                                {
                                    alert('回复成功');
                                    this.replyModalInstance.hide();
                                    this.loadFeedbacks(this.fbQuery.page);
                                })
                                .catch(err => alert(err.message || '回复失败'));
                            },
                            deleteFeedback(fbId)
                            {
                                if (!confirm('确定要删除该反馈吗？')) return;

                                apiClient.post('/admin/feedbacks/delete', { feedbackId: fbId })
                                    .then(() =>
                                    {
                                        alert('删除成功');
                                        this.loadFeedbacks(this.fbQuery.page);
                                    })
                                    .catch(err => alert(err.message || '删除失败'));
                            },

                            // ========= 日志管理 =========
                            loadLogs(page)
                            {
                                if (page < 1 || page > this.logTotalPages) return;
                                this.logQuery.page = page;
                                this.loadingLog = true;
                                apiClient.get('/admin/logs/list', { params: this.logQuery })
                                    .then(res =>
                                    {
                                        this.logList = res.data.list;
                                        this.logTotalPages = res.data.totalPages;
                                        this.loadingLog = false;
                                    })
                                    .catch(() => { this.loadingLog = false; });
                            },

                                // ========= 数据统计 =========
                                loadStats()
                                {
                                    // 1. 获取综合看板数据
                                    apiClient.get('/admin/stats/dashboard').then(res =>
                                    {
                                        this.stats = res.data;
                                        // 数据拉取后，在下一个 tick 渲染图表（确保 DOM 已存在）
                                        this.$nextTick(() =>
                                        {
                                            this.renderTrendChart();
                                            this.renderCategoryChart();
                                        });
                                    }).catch(() => alert('加载看板数据失败'));

                                    // 2. 获取近6个月趋势（覆盖原有趋势数据）
                                    apiClient.get('/admin/stats/trend?months=6').then(res =>
                                    {
                                        this.trendData = res.data;
                                        this.$nextTick(() => { this.renderTrendChart(); });
                                    });

                                    // 3. 获取分类统计
                                    apiClient.get('/admin/stats/category').then(res =>
                                    {
                                        this.categoryData = res.data;
                                        this.$nextTick(() => { this.renderCategoryChart(); });
                                    });
                                },
                                renderTrendChart()
                                {
                                    if (!this.trendData || this.trendData.length === 0) return;

                                    let chartDom = document.getElementById('trendChart');
                                    if (!this.chartInstances.trend)
                                    {
                                        this.chartInstances.trend = echarts.init(chartDom);
                                    }

                                    let months = this.trendData.map(item => item.month);
                                    let lostCounts = this.trendData.map(item => item.lostCount);
                                    let foundCounts = this.trendData.map(item => item.foundCount);

                                    let option = {
                                        tooltip: { trigger: 'axis' },
                                        legend: { data: ['寻物', '招领'] },
                                        xAxis: { type: 'category', data: months },
                                        yAxis: { type: 'value' },
                                        series: [
                                            { name: '寻物', type: 'line', smooth: true, data: lostCounts, itemStyle: { color: '#1976D2' } },
                                            { name: '招领', type: 'line', smooth: true, data: foundCounts, itemStyle: { color: '#28a745' } }
                                        ]
                                    };
                                    this.chartInstances.trend.setOption(option);
                                },
                                renderCategoryChart()
                                {
                                    if (!this.categoryData || this.categoryData.length === 0) return;

                                    let chartDom = document.getElementById('categoryChart');
                                    if (!this.chartInstances.category)
                                    {
                                        this.chartInstances.category = echarts.init(chartDom);
                                    }

                                    let data = this.categoryData.map(item => {
                                        return { value: item.count, name: item.categoryName };
                                    });

                                    let option = {
                                        tooltip: { trigger: 'item' },
                                        legend: { top: '5%', left: 'center' },
                                        series: [
                                            {
                                                name: '分类统计',
                                                type: 'pie',
                                                radius: ['40%', '70%'],
                                                avoidLabelOverlap: false,
                                                itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
                                                label: { show: false, position: 'center' },
                                                emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
                                                data: data
                                            }
                                        ]
                                    };
                                    this.chartInstances.category.setOption(option);
                                },

                                // ========= 文件下载与系统操作 =========
                                downloadFile(url, filename)
                                {
                                    apiClient.get(url, { responseType: 'blob' })
                                        .then(response =>
                                        {
                                            // 此时 response 是完整的 AxiosResponse 对象，真正的文件在 response.data 里
                                            const blob = new Blob([response.data], { type: 'application/octet-stream' });
                                            const downloadUrl = window.URL.createObjectURL(blob);

                                            const link = document.createElement('a');
                                            link.href = downloadUrl;
                                            link.download = filename;

                                            document.body.appendChild(link);
                                            link.click();
                                            document.body.removeChild(link);
                                            window.URL.revokeObjectURL(downloadUrl);
                                        })
                                        .catch(err =>
                                        {
                                            console.error("下载异常", err);
                                            alert('下载失败，请检查控制台或后端是否报错。');
                                        });
                                },
                                triggerExpireCheck()
                                {
                                    if (!confirm('确定要立即执行过期检查吗？')) return;

                                    apiClient.post('/admin/expire/check')
                                        .then(res =>
                                        {
                                            alert('执行成功！本次共处理过期物品：' + (res.data.expiredCount || 0) + ' 条');
                                        })
                                        .catch(err => alert(err.message || '执行失败'));
                                }
            }
        }).mount('#adminApp');
    </script>
</body>
</html>