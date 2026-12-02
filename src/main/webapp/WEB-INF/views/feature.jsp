<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>特色内容 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; }
        .navbar { background-color: #1976D2 !important; }
        .navbar-brand, .nav-link, .navbar-text { color: #fff !important; }

        .feature-wrapper { display: flex; margin-top: 20px; gap: 20px; }

        /* 左侧按钮菜单 */
        .feature-sidebar { width: 250px; flex-shrink: 0; }
        .feature-sidebar .btn-menu {
            display: block; width: 100%; text-align: left; padding: 15px 20px;
            background-color: #fff; border: 1px solid #e0e0e0; border-radius: 8px;
            margin-bottom: 10px; font-weight: bold; color: #333; text-decoration: none;
            transition: all 0.3s; box-shadow: 0 2px 6px rgba(0,0,0,0.02);
        }
        .feature-sidebar .btn-menu:hover, .feature-sidebar .btn-menu.active {
            background-color: #1976D2; color: #fff; border-color: #1976D2;
            box-shadow: 0 4px 10px rgba(25,118,210,0.3);
        }

        /* 右侧主体 */
        .feature-content { flex: 1; min-width: 0; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; }

        /* 匹配分数圆环 */
        .match-score-box {
            display: inline-block; width: 60px; height: 60px; border-radius: 50%;
            background-color: #e3f2fd; color: #1976D2; font-weight: bold;
            line-height: 60px; text-align: center; font-size: 20px;
        }
        .match-score-box.high-score { background-color: #d4edda; color: #28a745; }
        .match-score-box.mid-score { background-color: #fff3cd; color: #856404; }

        /* 分类卡片 */
        .category-card {
            background: #fff; border-radius: 8px; padding: 20px; text-align: center;
            border: 1px solid #ebeef5; cursor: pointer; transition: all 0.3s;
            height: 100%;
        }
        .category-card:hover {
            transform: translateY(-5px); box-shadow: 0 8px 20px rgba(0,0,0,0.08);
            border-color: #1976D2;
        }
        [v-cloak] { display: none; }
    </style>
</head>
<body>
    <div id="app" v-cloak>
        <!-- 导航栏 -->
        <nav class="navbar navbar-expand-lg">
            <div class="container-fluid px-4">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/home">校园失物招领系统</a>
                <div class="collapse navbar-collapse">
                    <ul class="navbar-nav me-auto">
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/lost/list">寻物大厅</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/found/list">招领大厅</a></li>
                        <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/feature">特色内容</a></li>
                    </ul>
                    <div class="d-flex align-items-center">
                        <a href="${pageContext.request.contextPath}/home" class="text-white me-3 text-decoration-none">返回主页</a>
                        <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">退出</a>
                    </div>
                </div>
            </div>
        </nav>

        <!-- 主体区域 -->
        <div class="container-fluid px-4">
            <div class="feature-wrapper">
                <!-- 左侧菜单 -->
                <div class="feature-sidebar">
                    <a href="#" class="btn-menu" :class="{active: currentMenu === 'match'}" @click.prevent="currentMenu = 'match'">
                        🎯 智能匹配推荐
                    </a>
                    <a href="#" class="btn-menu" :class="{active: currentMenu === 'categories'}" @click.prevent="currentMenu = 'categories'; loadCategories()">
                        🔥 热门分类
                    </a>
                </div>

                <!-- 右侧内容区 -->
                <div class="feature-content">

                    <!-- ================= 1. 智能匹配 ================= -->
                    <div class="card p-4" v-if="currentMenu === 'match'">
                        <h4 class="text-primary border-bottom pb-2 mb-4">智能匹配推荐</h4>

                        <div class="row mb-4 align-items-end">
                            <div class="col-md-3">
                                <label class="form-label fw-bold">匹配类型</label>
                                <select class="form-select" v-model="matchType" @change="loadMyItemsForMatch">
                                    <option value="lost">为我的寻物找招领</option>
                                    <option value="found">为我的招领找寻物</option>
                                </select>
                            </div>
                            <div class="col-md-5">
                                <label class="form-label fw-bold">选择我的物品</label>
                                <select class="form-select" v-model="selectedMatchItemId">
                                    <option value="">-- 请选择一条记录 --</option>
                                    <option v-for="item in myItemsForMatch" :key="item.id" :value="item.id">
                                        {{ item.name }} (发布于: {{ item.time.split(' ')[0] }})
                                    </option>
                                </select>
                            </div>
                            <div class="col-md-2">
                                <button class="btn btn-primary w-100 fw-bold" @click="startMatch" :disabled="!selectedMatchItemId || isMatching">
                                    {{ isMatching ? '匹配中...' : '开始匹配' }}
                                </button>
                            </div>
                        </div>

                        <!-- 匹配结果 -->
                        <div v-if="matchResults.length > 0">
                            <h5 class="mb-3 text-success">为您找到 {{ matchResults.length }} 条匹配结果</h5>
                            <div class="list-group mb-3" v-for="match in matchResults" :key="match.targetId">
                                <div class="list-group-item list-group-item-action flex-column align-items-start p-3 mb-2 rounded shadow-sm" style="border: 1px solid #e0e0e0;">
                                    <div class="d-flex w-100 justify-content-between align-items-center">
                                        <div class="d-flex align-items-center gap-3">
                                            <!-- 分数：大于80绿，60-80黄 -->
                                            <div class="match-score-box"
                                                 :class="{'high-score': match.totalScore >= 80, 'mid-score': match.totalScore >= 60 && match.totalScore < 80}">
                                                {{ match.totalScore }}
                                            </div>
                                            <div>
                                                <h5 class="mb-1 text-primary">{{ match.itemName }}</h5>
                                                <p class="mb-1 text-muted small">
                                                    <span class="me-3">📍 {{ match.location }}</span>
                                                    <span>🕒 {{ match.time }}</span>
                                                </p>
                                            </div>
                                        </div>
                                        <div class="text-end">
                                            <span class="badge bg-secondary mb-2 d-inline-block">分类: {{ match.categoryName }}</span>
                                            <br>
                                            <button class="btn btn-sm btn-outline-primary" @click="goToDetail(match)">去大厅查看</button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div v-else-if="hasSearched && !isMatching" class="text-center text-muted py-5">
                            没有找到匹配度较高的物品
                        </div>
                    </div>

                    <!-- ================= 2. 热门分类 ================= -->
                    <div class="card p-4" v-if="currentMenu === 'categories'">
                        <h4 class="text-primary border-bottom pb-2 mb-4">热门分类 Top 5</h4>
                        <div class="row g-4" v-if="categories.length > 0">
                            <div class="col-md-4" v-for="(cat, index) in categories" :key="cat.categoryId">
                                <div class="category-card" @click="goToCategory(cat.categoryId)">

                                    <h1 class="text-primary fw-bold mb-2" style="font-size: 36px;">
                                        <span class="text-danger">No.</span>{{ index + 1 }}
                                    </h1>
                                    <h5 class="mb-0 text-dark">{{ cat.categoryName }}</h5>
                                </div>
                            </div>
                        </div>
                        <div v-else class="text-muted text-center py-5">暂无分类数据</div>
                    </div>

                </div>
            </div>
        </div>
    </div>

    <!-- 本地依赖 -->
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
                    contextPath: '${pageContext.request.contextPath}',
                    currentMenu: 'match',

                    // 热门分类
                    categories: [],

                    // 智能匹配
                    matchType: 'lost',
                    myItemsForMatch: [],
                    selectedMatchItemId: '',
                    isMatching: false,
                    hasSearched: false,
                    matchResults: []
                };
            },
            mounted()
            {
                // 默认加载自己的物品列表
                this.loadMyItemsForMatch();
            },
            methods:
            {
                // ========= 智能匹配 =========
                loadMyItemsForMatch()
                {
                    this.myItemsForMatch = [];
                    this.selectedMatchItemId = '';
                    this.matchResults = [];
                    this.hasSearched = false;

                    let url = this.matchType === 'lost' ? '/lost/my' : '/found/my';
                    apiClient.get(url, { params: { page: 1, pageSize: 100 } })
                        .then(res =>
                        {
                            // 过滤掉已解决的状态（比如 found, returned），只匹配活跃的
                            let validItems = res.data.list.filter(item =>
                            {
                                if (this.matchType === 'lost') return item.status === 'approved' || item.status === 'pending';
                                if (this.matchType === 'found') return item.status === 'approved';
                                return true;
                            });

                            this.myItemsForMatch = validItems.map(item =>
                            {
                                return {
                                    id: this.matchType === 'lost' ? item.lostId : item.foundId,
                                    name: item.itemName,
                                    time: this.matchType === 'lost' ? item.lostTime : item.foundTime
                                };
                            });
                        })
                        .catch(err => console.error('获取我的列表失败', err));
                },
                startMatch()
                {
                    if (!this.selectedMatchItemId) return;

                    this.isMatching = true;
                    this.matchResults = [];

                    let url = this.matchType === 'lost'
                        ? '/match/for-lost?lostId=' + this.selectedMatchItemId
                        : '/match/for-found?foundId=' + this.selectedMatchItemId;

                    apiClient.get(url)
                        .then(res =>
                        {
                            let rawData = res.data;

                            // 🌟 前端数据清洗：根据 targetId 去重，保留分数最高的一条
                            let bestMatches = new Map();

                            rawData.forEach(item =>
                            {
                                // 如果还没有这个ID，或者当前分数比记录的分数高，就覆盖
                                if (!bestMatches.has(item.targetId) || bestMatches.get(item.targetId).totalScore < item.totalScore)
                                {
                                    bestMatches.set(item.targetId, item);
                                }
                            });

                            // 将 Map 转回数组，并按分数从高到低排序
                            let cleanedResults = Array.from(bestMatches.values());
                            cleanedResults.sort((a, b) => b.totalScore - a.totalScore);

                            this.matchResults = cleanedResults;
                            this.isMatching = false;
                            this.hasSearched = true;
                        })
                        .catch(err =>
                        {
                            alert('匹配失败：' + (err.message || '后端接口异常'));
                            this.isMatching = false;
                        });
                },
                goToDetail(match)
                {
                    // 🌟 核心修改：直接根据当前匹配的上下文（this.matchType）决定目标大厅
                    // 如果是为寻物匹配，结果就是招领，去招领大厅；反之亦然
                    let targetPath = this.matchType === 'lost' ? '/found/list' : '/lost/list';

                    // 携带关键字跳转，让大厅自动搜索该物品
                    window.location.href = this.contextPath + targetPath + '?keyword=' + encodeURIComponent(match.itemName);
                },

                // ========= 热门分类 =========
                loadCategories()
                {
                    if (this.categories.length > 0) return; // 已经加载过就不重复请求

                    apiClient.get('/categories/list').then(res =>
                    {
                        // 取前 5 个作为热门分类（如果你后端有专门的统计接口，可以换成那个）
                        this.categories = res.data.slice(0, 5);
                    });
                },
                goToCategory(catId)
                {
                    // 跳转到大厅，并携带分类ID参数（假设大厅支持 categoryId 参数）
                    window.location.href = this.contextPath + '/found/list?categoryId=' + catId;
                }
            }
        }).mount('#app');
    </script>
</body>
</html>