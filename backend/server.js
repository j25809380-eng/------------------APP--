/**
 * 体育场馆预约系统 - 后端API服务器
 * 作业展示用，Node.js + Express
 * 启动: npm install && node server.js
 * 访问: http://localhost:3000
 */

const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

const DATA_DIR = path.join(__dirname, 'data');

function readData(filename) {
    try { return JSON.parse(fs.readFileSync(path.join(DATA_DIR, filename), 'utf-8')); }
    catch (e) { return []; }
}
function writeData(filename, data) {
    fs.writeFileSync(path.join(DATA_DIR, filename), JSON.stringify(data, null, 2), 'utf-8');
}
function generateId(prefix) {
    return prefix + Date.now().toString(36) + Math.random().toString(36).substr(2, 4);
}

function getVenueCapacity(type) {
    const map = { 'FOOTBALL': 12, 'SWIMMING': 12, 'GYM': 12, 'SKATING': 12, 'YOGA': 8, 'BOXING': 8, 'ARCHERY': 8 };
    return map[type] || 4;
}
function calculatePrice(type, slotIndex) {
    const types = ['BASKETBALL','FOOTBALL','BADMINTON','SWIMMING','TENNIS','TABLE_TENNIS','GYM','VOLLEYBALL','YOGA','BOXING','CLIMBING','SQUASH','BILLIARDS','SKATING','ARCHERY'];
    return 30 + types.indexOf(type) * 4 + (slotIndex >= 3 ? 15 : 0);
}

function ensureUpcomingSessions() {
    const sessions = readData('sessions.json');
    const venues = readData('venues.json');
    const SLOTS = [
        { start: '08:00', end: '09:30' }, { start: '09:30', end: '11:00' },
        { start: '11:00', end: '12:30' }, { start: '14:00', end: '15:30' },
        { start: '15:30', end: '17:00' }, { start: '18:00', end: '19:30' }
    ];
    const today = new Date();
    let changed = false;
    for (let d = 0; d < 7; d++) {
        const date = new Date(today); date.setDate(date.getDate() + d);
        const dateStr = date.toISOString().split('T')[0];
        for (const venue of venues) {
            for (const slot of SLOTS) {
                const exists = sessions.some(s =>
                    s.venueId === venue.id && s.date === dateStr && s.startTime === slot.start
                );
                if (!exists) {
                    const cap = getVenueCapacity(venue.type);
                    sessions.push({
                        id: generateId('s'), venueId: venue.id, date: dateStr,
                        startTime: slot.start, endTime: slot.end,
                        price: calculatePrice(venue.type, SLOTS.indexOf(slot)),
                        totalCount: cap, bookedCount: Math.floor(Math.random() * Math.min(3, cap)),
                        status: 'AVAILABLE'
                    });
                    changed = true;
                }
            }
        }
    }
    if (changed) writeData('sessions.json', sessions);
}

// ==================== HTML 仪表盘页面 (浏览器展示) ====================
function getDashboardHTML() {
    const venues = readData('venues.json');
    const users = readData('users.json');
    const sessions = readData('sessions.json');
    const orders = readData('orders.json');
    const reviews = readData('reviews.json');
    const serverUptime = Math.floor(process.uptime());

    const formatUptime = (s) => {
        const m = Math.floor(s / 60), h = Math.floor(m / 60);
        return h > 0 ? `${h}时${m % 60}分${s % 60}秒` : `${m}分${s % 60}秒`;
    };

    return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>体育场馆预约系统 - API 管理面板</title>
<style>
* { margin:0; padding:0; box-sizing:border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif; background: #F5F6FA; color: #1D1D1F; min-height:100vh; }
/* 顶部导航 */
.topbar { background: linear-gradient(135deg, #11162B 0%, #2E38A3 50%, #3A7BD5 100%); padding: 28px 40px; color: #fff; }
.topbar h1 { font-size: 26px; font-weight: 700; letter-spacing: -0.5px; }
.topbar .sub { margin-top: 6px; font-size: 14px; opacity: 0.75; }
.topbar .status-row { display:flex; gap: 16px; margin-top: 18px; flex-wrap:wrap; }
.topbar .stat-chip { background: rgba(255,255,255,0.12); backdrop-filter: blur(10px); border: 1px solid rgba(255,255,255,0.15); border-radius: 12px; padding: 14px 20px; min-width: 110px; }
.topbar .stat-chip .val { font-size: 28px; font-weight: 700; }
.topbar .stat-chip .lbl { font-size: 11px; opacity: 0.7; margin-top: 2px; }
.topbar .dot { display:inline-block; width:8px; height:8px; border-radius:50%; background:#5CF09C; margin-right:6px; animation:pulse 2s infinite; }
@keyframes pulse { 0%,100%{opacity:1} 50%{opacity:0.3} }
.container { max-width: 1200px; margin: 0 auto; padding: 24px 40px 60px; }
/* 标题 */
.section-title { font-size: 20px; font-weight: 700; margin: 28px 0 14px; display:flex; align-items:center; gap:10px; }
.section-title::before { content:''; width:4px; height:22px; background: linear-gradient(180deg, #6C63FF, #3A7BD5); border-radius:2px; }
/* 统计卡片行 */
.stats-row { display:grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 14px; margin-bottom: 10px; }
.stat-card { background:#fff; border-radius: 14px; padding: 20px 22px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); transition: transform .15s; }
.stat-card:hover { transform: translateY(-2px); }
.stat-card .icon { font-size: 28px; margin-bottom: 6px; }
.stat-card .num { font-size: 30px; font-weight: 700; color: #1D1D1F; }
.stat-card .label { font-size: 13px; color: #86868B; margin-top: 2px; }
/* API 列表 */
.api-list { display:flex; flex-direction:column; gap:6px; }
.api-item { background:#fff; border-radius:12px; padding: 16px 20px; display:flex; align-items:center; gap:14px; box-shadow: 0 1px 3px rgba(0,0,0,0.03); cursor:pointer; transition: all .15s; border: 1.5px solid transparent; }
.api-item:hover { border-color:#D6D2FF; background: #FAFAFF; }
.api-item.active { border-color:#6C63FF; background:#F8F7FF; }
.api-method { display:inline-block; padding:5px 10px; border-radius:6px; font-size:11px; font-weight:700; letter-spacing:.5px; min-width:52px; text-align:center; }
.method-get { background:#E8F5E9; color:#2E7D32; }
.method-post { background:#FFF3E0; color:#E65100; }
.method-put { background:#E3F2FD; color:#1565C0; }
.method-delete { background:#FFEBEE; color:#C62828; }
.api-path { font-family:'SF Mono','Fira Code','Consolas',monospace; font-size:14px; font-weight:500; color:#1D1D1F; flex:1; }
.api-desc { font-size:12px; color:#86868B; min-width:100px; text-align:right; }
/* 响应面板 */
.response-panel { background:#1E1E2E; border-radius:14px; margin-top: 16px; overflow:hidden; display:none; }
.response-panel.show { display:block; }
.response-header { display:flex; justify-content:space-between; align-items:center; padding: 14px 20px; background:#2A2A3E; }
.response-header span { color:#AEAEB2; font-size:13px; }
.response-header .status-badge { padding:4px 10px; border-radius:20px; font-size:11px; font-weight:600; }
.status-ok { background:rgba(92,240,156,0.15); color:#5CF09C; }
.status-err { background:rgba(255,107,107,0.15); color:#FF6B6B; }
.response-body { padding: 20px; overflow-x:auto; }
.response-body pre { color:#E0E0F0; font-family:'SF Mono','Fira Code','Consolas',monospace; font-size:13px; line-height:1.7; white-space:pre-wrap; word-break:break-all; margin:0; }
.json-key { color:#82AAFF; }
.json-string { color:#C3E88D; }
.json-number { color:#F78C6C; }
.json-boolean { color:#FF5370; }
.json-null { color:#AEAEB2; }
.json-bracket { color:#89DDFF; }
.try-btn { padding:7px 16px; border-radius:8px; border:none; background: linear-gradient(135deg, #6C63FF, #4A3ED6); color:#fff; font-size:12px; font-weight:600; cursor:pointer; transition: opacity .15s; }
.try-btn:hover { opacity:0.85; }
/* 控制台日志 */
.log-area { background:#1E1E2E; border-radius:14px; padding:16px 20px; max-height:240px; overflow-y:auto; margin-top:10px; }
.log-area .log-line { font-family:'SF Mono','Fira Code','Consolas',monospace; font-size:12px; color:#AEAEB2; padding:3px 0; border-bottom:1px solid rgba(255,255,255,0.03); }
.log-area .log-line .time { color:#636366; margin-right:10px; }
.log-area .log-line .tag { font-weight:600; margin-right:8px; }
.tag-login { color:#FFB340; } .tag-venues { color:#82AAFF; } .tag-sessions { color:#C3E88D; }
.tag-order { color:#F78C6C; } .tag-review { color:#FF5370; }
/* 页脚 */
.footer { text-align:center; padding:30px; color:#AEAEB2; font-size:12px; }
/* 响应式 */
@media (max-width:768px) {
    .topbar { padding:20px; }
    .container { padding:16px; }
    .api-item { flex-wrap:wrap; gap:8px; }
    .api-desc { display:none; }
    .stats-row { grid-template-columns: repeat(2,1fr); }
}
</style>
</head>
<body>

<div class="topbar">
    <h1>🏟️ 体育场馆预约系统</h1>
    <div class="sub">API 管理面板 · 前后端分离架构演示</div>
    <div class="status-row">
        <div class="stat-chip">
            <div class="val"><span class="dot"></span>运行中</div>
            <div class="lbl">服务状态</div>
        </div>
        <div class="stat-chip">
            <div class="val">v1.0.0</div>
            <div class="lbl">API 版本</div>
        </div>
        <div class="stat-chip">
            <div class="val">${formatUptime(serverUptime)}</div>
            <div class="lbl">运行时长</div>
        </div>
        <div class="stat-chip">
            <div class="val">Node.js</div>
            <div class="lbl">运行环境 · Express</div>
        </div>
    </div>
</div>

<div class="container">

    <!-- 数据概览 -->
    <div class="section-title">📊 数据概览</div>
    <div class="stats-row">
        <div class="stat-card">
            <div class="icon">🏟️</div>
            <div class="num">${venues.length}</div>
            <div class="label">场馆总数</div>
        </div>
        <div class="stat-card">
            <div class="icon">👤</div>
            <div class="num">${users.length}</div>
            <div class="label">注册用户</div>
        </div>
        <div class="stat-card">
            <div class="icon">📅</div>
            <div class="num">${sessions.length}</div>
            <div class="label">可约场次</div>
        </div>
        <div class="stat-card">
            <div class="icon">📋</div>
            <div class="num">${orders.length}</div>
            <div class="label">订单总数</div>
        </div>
        <div class="stat-card">
            <div class="icon">⭐</div>
            <div class="num">${reviews.length}</div>
            <div class="label">用户评价</div>
        </div>
        <div class="stat-card">
            <div class="icon">🔌</div>
            <div class="num">10</div>
            <div class="label">API 端点</div>
        </div>
    </div>

    <!-- API 接口列表 -->
    <div class="section-title">🔗 API 接口（点击调用）</div>
    <div class="api-list" id="apiList">
        ${buildAPIItem('GET', '/api/venues', '场馆列表', '获取全部15个场馆')}
        ${buildAPIItem('GET', '/api/venues/v001', '场馆详情', '天河篮球中心详情')}
        ${buildAPIItem('GET', '/api/venues/v001/sessions', '场馆场次', '篮球中心可约时段')}
        ${buildAPIItem('GET', '/api/login', '用户登录', '演示登录 user1/123456')}
        ${buildAPIItem('GET', '/api/orders/user/u001', '用户订单', '张三的订单列表')}
        ${buildAPIItem('GET', '/api/orders', '创建订单', '演示创建订单示例')}
        ${buildAPIItem('GET', '/api/orders/o001/status', '订单状态变更', '演示确认/取消/退款')}
        ${buildAPIItem('GET', '/api/reviews', '提交评价', '演示评价示例')}
        ${buildAPIItem('GET', '/api/venues/v001/reviews', '场馆评价', '篮球中心用户评价')}
    </div>

    <!-- 响应面板 -->
    <div class="response-panel" id="responsePanel">
        <div class="response-header">
            <span id="respUrl">GET /api/venues</span>
            <span class="status-badge status-ok" id="respStatus">200 OK</span>
        </div>
        <div class="response-body">
            <pre id="respBody">点击上方接口查看响应</pre>
        </div>
    </div>

    <!-- 服务日志 -->
    <div class="section-title">📝 服务日志（实时）</div>
    <div class="log-area" id="logArea">
        <div class="log-line"><span class="time">--:--:--</span> 等待请求...</div>
    </div>

</div>

<div class="footer">
    体育场馆预约系统 © 2026 · 前后端分离架构 · Node.js + Express + Android
</div>

<script>
// ===== JSON 语法高亮 =====
function syntaxHighlight(json) {
    if (typeof json !== 'string') json = JSON.stringify(json, null, 2);
    return json.replace(/("(?:\\.|[^"\\\\])*")\\s*:/g, '<span class="json-key">$1</span>:')
        .replace(/"((?:\\.|[^"\\\\])*)"/g, '<span class="json-string">"$1"</span>')
        .replace(/\\b(true|false)\\b/g, '<span class="json-boolean">$1</span>')
        .replace(/\\b(null)\\b/g, '<span class="json-null">$1</span>')
        .replace(/\\b(\\d+(?:\\.\\d+)?(?:[eE][+\\-]?\\d+)?)\\b/g, '<span class="json-number">$1</span>')
        .replace(/([\\[\\]{}])/g, '<span class="json-bracket">$1</span>');
}

// ===== API 调用 =====
async function callAPI(url) {
    const panel = document.getElementById('responsePanel');
    const respUrl = document.getElementById('respUrl');
    const respStatus = document.getElementById('respStatus');
    const respBody = document.getElementById('respBody');

    panel.classList.add('show');
    respUrl.textContent = 'GET ' + url;

    try {
        const start = Date.now();
        const res = await fetch(url);
        const elapsed = Date.now() - start;
        const data = await res.json();

        respStatus.textContent = res.status + ' OK · ' + elapsed + 'ms';
        respStatus.className = 'status-badge ' + (res.ok ? 'status-ok' : 'status-err');
        respBody.innerHTML = syntaxHighlight(data);
    } catch (e) {
        respStatus.textContent = 'ERROR';
        respStatus.className = 'status-badge status-err';
        respBody.textContent = '请求失败: ' + e.message;
    }
    panel.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// ===== 初始化 API 列表点击 =====
document.querySelectorAll('.api-item').forEach(item => {
    item.addEventListener('click', function() {
        document.querySelectorAll('.api-item').forEach(i => i.classList.remove('active'));
        this.classList.add('active');
        callAPI(this.dataset.url);
    });
});

// ===== 模拟日志更新 =====
function addLog(tag, msg) {
    const logArea = document.getElementById('logArea');
    const now = new Date();
    const time = now.toTimeString().substring(0,8);
    const line = document.createElement('div');
    line.className = 'log-line';
    line.innerHTML = '<span class="time">' + time + '</span><span class="tag tag-' + tag + '">[' + tag.toUpperCase() + ']</span>' + msg;
    logArea.appendChild(line);
    logArea.scrollTop = logArea.scrollHeight;
}

// 初始日志
addLog('system', '服务器启动完成，端口 ${PORT}');
addLog('venues', '已加载 ${venues.length} 个场馆');
addLog('sessions', '已生成 ' + ${sessions.length} + ' 个场次（含未来7天）');
addLog('system', 'API 管理面板已就绪 ✓');
</script>
</body>
</html>`;
}

function buildAPIItem(method, url, name, desc) {
    const methodClass = 'method-' + method.toLowerCase();
    return `<div class="api-item" data-url="${url}">
        <span class="api-method ${methodClass}">${method}</span>
        <span class="api-path">${url}</span>
        <span class="api-desc">${name} · ${desc}</span>
        <button class="try-btn">调用</button>
    </div>`;
}

// ==================== 路由 ====================

// 首页 → HTML 仪表盘
app.get('/', (req, res) => {
    res.set('Content-Type', 'text/html; charset=utf-8');
    res.send(getDashboardHTML());
});

// API: 登录 (GET=演示, POST=实际调用)
app.get('/api/login', (req, res) => {
    console.log(`[LOGIN] 🔍 浏览器演示 - 返回测试登录结果`);
    const users = readData('users.json');
    const user = users.find(u => u.phone === 'user1');
    const { password: _, ...info } = user;
    res.json({ _demo: 'GET方式演示，实际请用POST', user: info });
});
app.post('/api/login', (req, res) => {
    const { phone, password } = req.body;
    const users = readData('users.json');
    const user = users.find(u => u.phone === phone && u.password === password);
    if (user) {
        console.log(`[LOGIN] ✅ 用户 ${user.name} (${user.phone}) 登录成功`);
        const { password: _, ...info } = user;
        res.json(info);
    } else {
        console.log(`[LOGIN] ❌ 登录失败: ${phone}`);
        res.status(401).json({ error: '手机号或密码错误' });
    }
});

// API: 场馆列表
app.get('/api/venues', (req, res) => {
    const venues = readData('venues.json');
    console.log(`[VENUES] 📋 返回 ${venues.length} 个场馆`);
    res.json(venues);
});

// API: 场馆详情
app.get('/api/venues/:id', (req, res) => {
    const venue = readData('venues.json').find(v => v.id === req.params.id);
    if (venue) { console.log(`[VENUE] 📍 查询: ${venue.name}`); res.json(venue); }
    else res.status(404).json({ error: '场馆不存在' });
});

// API: 场馆场次
app.get('/api/venues/:venueId/sessions', (req, res) => {
    ensureUpcomingSessions();
    let list = readData('sessions.json').filter(s => s.venueId === req.params.venueId);
    if (req.query.date) list = list.filter(s => s.date === req.query.date);
    console.log(`[SESSIONS] 📅 场馆${req.params.venueId} 返回 ${list.length} 个场次`);
    res.json(list);
});

// API: 创建订单 (GET=演示, POST=实际调用)
app.get('/api/orders', (req, res) => {
    const sessions = readData('sessions.json');
    const venues = readData('venues.json');
    const demoVenue = venues[0];
    const demoSession = sessions.find(s => s.venueId === demoVenue.id && s.status === 'AVAILABLE');
    console.log(`[ORDER] 🔍 浏览器演示 - 返回示例订单`);
    res.json({
        _demo: 'GET方式演示，实际请用POST',
        example: {
            id: 'o_demo_001',
            userId: 'u001', sessionId: demoSession ? demoSession.id : 's001',
            venueId: demoVenue.id, venueName: demoVenue.name,
            venueType: demoVenue.type,
            date: demoSession ? demoSession.date : new Date().toISOString().split('T')[0],
            startTime: demoSession ? demoSession.startTime : '18:00',
            endTime: demoSession ? demoSession.endTime : '19:30',
            amount: demoSession ? demoSession.price : 45,
            status: 'PENDING', paymentMethod: 'WECHAT',
            createTime: new Date().toISOString()
        }
    });
});
app.post('/api/orders', (req, res) => {
    const orders = readData('orders.json');
    const sessions = readData('sessions.json');
    const { userId, sessionId, venueId, venueName, venueType, date, startTime, endTime, amount } = req.body;
    const session = sessions.find(s => s.id === sessionId);
    if (!session) return res.status(400).json({ error: '场次不存在' });
    if (session.bookedCount >= session.totalCount) return res.status(400).json({ error: '该场次已满' });
    const order = {
        id: generateId('o'), userId: userId || 'u001', sessionId, venueId, venueName, venueType,
        date, startTime, endTime, amount: amount || session.price, status: 'PENDING',
        paymentMethod: 'WECHAT', createTime: new Date().toISOString(), payTime: null
    };
    orders.push(order);
    session.bookedCount++;
    if (session.bookedCount >= session.totalCount) session.status = 'FULL';
    writeData('orders.json', orders);
    writeData('sessions.json', sessions);
    console.log(`[ORDER] 🛒 新订单 ${order.id}: ${venueName} ${date} ${startTime}-${endTime} ¥${order.amount}`);
    res.json(order);
});

// API: 用户订单
app.get('/api/orders/user/:userId', (req, res) => {
    const list = readData('orders.json').filter(o => o.userId === req.params.userId);
    console.log(`[ORDERS] 📦 用户${req.params.userId} 有 ${list.length} 个订单`);
    res.json(list);
});

// API: 更新订单状态 (GET=演示, PUT=实际调用)
app.get('/api/orders/:id/status', (req, res) => {
    console.log(`[ORDER] 🔍 浏览器演示 - 订单${req.params.id}状态更新演示`);
    res.json({
        _demo: 'GET方式演示，实际请用PUT',
        example: { id: req.params.id, status: 'CONFIRMED', message: '订单状态已更新为已确认', payTime: new Date().toISOString() },
        usage: { method: 'PUT', url: `/api/orders/${req.params.id}/status`, body: { status: 'CONFIRMED' } }
    });
});
app.put('/api/orders/:id/status', (req, res) => {
    const orders = readData('orders.json');
    const order = orders.find(o => o.id === req.params.id);
    if (!order) return res.status(404).json({ error: '订单不存在' });
    order.status = req.body.status;
    if (req.body.status === 'CONFIRMED') order.payTime = new Date().toISOString();
    writeData('orders.json', orders);
    console.log(`[ORDER] 🔄 订单${order.id} → ${req.body.status}`);
    res.json(order);
});

// API: 提交评价 (GET=演示, POST=实际调用)
app.get('/api/reviews', (req, res) => {
    console.log(`[REVIEW] 🔍 浏览器演示 - 返回示例评价`);
    res.json({
        _demo: 'GET方式演示，实际请用POST',
        example: { id: 'r_demo_001', orderId: 'o001', venueId: 'v001', userId: 'u001', rating: 5, comment: '场地干净，灯光很好，体验很棒！', createTime: new Date().toISOString() },
        usage: { method: 'POST', url: '/api/reviews', body: { orderId: 'o001', venueId: 'v001', userId: 'u001', rating: 5, comment: '你的评价内容' } }
    });
});
app.post('/api/reviews', (req, res) => {
    const reviews = readData('reviews.json');
    const review = { id: generateId('r'), ...req.body, createTime: new Date().toISOString() };
    reviews.push(review);
    writeData('reviews.json', reviews);
    console.log(`[REVIEW] ⭐ 新评价 ${review.id}: ${review.rating}分`);
    res.json(review);
});

// API: 场馆评价
app.get('/api/venues/:venueId/reviews', (req, res) => {
    const list = readData('reviews.json').filter(r => r.venueId === req.params.venueId);
    console.log(`[REVIEWS] 💬 场馆${req.params.venueId} 有 ${list.length} 条评价`);
    res.json(list);
});

// 404
app.use((req, res) => {
    if (req.accepts('html')) {
        res.status(404).send('<!DOCTYPE html><html><head><meta charset="utf-8"><title>404</title><style>body{font-family:sans-serif;display:flex;justify-content:center;align-items:center;height:100vh;margin:0;background:#F5F6FA;color:#1D1D1F;flex-direction:column}h1{font-size:72px;margin:0;background:linear-gradient(135deg,#6C63FF,#3A7BD5);-webkit-background-clip:text;-webkit-text-fill-color:transparent}p{color:#86868B;margin-top:10px}a{color:#6C63FF;margin-top:20px}</style></head><body><h1>404</h1><p>页面不存在</p><a href="/">← 返回首页</a></body></html>');
    } else {
        res.status(404).json({ error: '接口不存在: ' + req.method + ' ' + req.url });
    }
});

// ==================== 启动 ====================
['reviews.json', 'orders.json'].forEach(f => {
    const fp = path.join(DATA_DIR, f);
    if (!fs.existsSync(fp)) fs.writeFileSync(fp, '[]', 'utf-8');
});
ensureUpcomingSessions();

app.listen(PORT, '0.0.0.0', () => {
    const banner = `
╔══════════════════════════════════════════════════╗
║                                                  ║
║      🏟️  体育场馆预约系统 - API 服务             ║
║                                                  ║
║      📡 服务地址: http://localhost:${PORT}            ║
║      🌐 管理面板: http://localhost:${PORT}            ║
║      📋 API 接口: http://localhost:${PORT}/api/*     ║
║                                                  ║
║      按 Ctrl+C 停止服务                           ║
║                                                  ║
╚══════════════════════════════════════════════════╝
`;
    console.log(banner);
});
