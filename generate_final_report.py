from __future__ import annotations

import json
import re
from pathlib import Path

import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch
from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
TEMPLATE_NAME = "阶段性学习成果考核3.docx"
OUTPUT_NAME = "阶段性学习成果考核3_最终版.docx"
ASSET_DIR = ROOT / "generated_assets"


def ensure_asset_dir() -> None:
    ASSET_DIR.mkdir(exist_ok=True)


def set_chinese_font() -> None:
    plt.rcParams["font.sans-serif"] = ["SimHei", "Microsoft YaHei", "Arial Unicode MS"]
    plt.rcParams["axes.unicode_minus"] = False


def insert_paragraph_after(element, text: str = "", style=None) -> Paragraph:
    new_p = OxmlElement("w:p")
    if hasattr(element, "_p"):
        element._p.addnext(new_p)
        parent = element._parent
    else:
        element._tbl.addnext(new_p)
        parent = element._parent
    new_para = Paragraph(new_p, parent)
    if style is not None:
        new_para.style = style
    if text:
        new_para.add_run(text)
    return new_para


def insert_table_after(doc: Document, anchor, rows: int, cols: int):
    table = doc.add_table(rows=rows, cols=cols)
    if hasattr(anchor, "_p"):
        anchor._p.addnext(table._tbl)
    else:
        anchor._tbl.addnext(table._tbl)
    return table


def set_cell_text(cell, text: str, bold: bool = False):
    cell.text = ""
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run(text)
    run.bold = bold


def fill_table(table, rows):
    for r, row in enumerate(rows):
        for c, value in enumerate(row):
            set_cell_text(table.rows[r].cells[c], value, bold=(r == 0))


def add_caption_after(anchor, caption: str):
    para = insert_paragraph_after(anchor, caption, style=anchor.style if isinstance(anchor, Paragraph) else None)
    para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    return para


def add_picture_after(anchor, image_path: Path, width_inches: float):
    para = insert_paragraph_after(anchor, style=anchor.style if isinstance(anchor, Paragraph) else None)
    para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = para.add_run()
    run.add_picture(str(image_path), width=Inches(width_inches))
    return para


def get_paragraph(doc: Document, text: str):
    target = re.sub(r"\s+", "", text)
    for p in doc.paragraphs:
        candidate = re.sub(r"\s+", "", p.text)
        if candidate == target or target in candidate or candidate in target:
            return p
    raise ValueError(f"Paragraph not found: {text}")


def read_json(name: str):
    path = ROOT / "app" / "src" / "main" / "res" / "raw" / name
    return json.loads(path.read_text(encoding="utf-8"))


def get_indoor_outdoor_counts(venues):
    indoor_types = {"SWIMMING", "GYM", "YOGA", "BOXING", "CLIMBING", "SQUASH", "BILLIARDS", "TABLE_TENNIS"}
    indoor = sum(1 for v in venues if v["type"] in indoor_types)
    outdoor = len(venues) - indoor
    return indoor, outdoor


def get_capacity_counts(venues):
    def capacity(venue_type: str) -> int:
        if venue_type in {"FOOTBALL", "SWIMMING", "GYM", "SKATING"}:
            return 12
        if venue_type in {"YOGA", "BOXING", "ARCHERY"}:
            return 8
        return 4

    counts = {4: 0, 8: 0, 12: 0}
    for v in venues:
        counts[capacity(v["type"])] += 1
    return counts


def create_capacity_chart(image_path: Path, venues):
    counts = get_capacity_counts(venues)
    fig, ax = plt.subplots(figsize=(7.2, 4.2), dpi=180)
    bars = ax.bar(["4人位", "8人位", "12人位"], [counts[4], counts[8], counts[12]],
                  color=["#5B8FF9", "#61DDAA", "#65789B"], width=0.55)
    ax.set_title("场馆容量分布", fontsize=16, fontweight="bold")
    ax.set_ylabel("场馆数量")
    ax.set_ylim(0, max(counts.values()) + 2)
    ax.grid(axis="y", linestyle="--", alpha=0.25)
    for bar in bars:
        h = bar.get_height()
        ax.text(bar.get_x() + bar.get_width() / 2, h + 0.1, str(int(h)),
                ha="center", va="bottom", fontsize=11)
    fig.tight_layout()
    fig.savefig(image_path, bbox_inches="tight", facecolor="white")
    plt.close(fig)


def draw_box(ax, xy, w, h, title, body=None, fc="#FFFFFF", ec="#2F3A4A"):
    rect = FancyBboxPatch(
        xy, w, h,
        boxstyle="round,pad=0.02,rounding_size=0.03",
        linewidth=1.8, edgecolor=ec, facecolor=fc
    )
    ax.add_patch(rect)
    x, y = xy
    ax.text(x + w / 2, y + h * 0.67, title, ha="center", va="center",
            fontsize=12, fontweight="bold")
    if body:
        ax.text(x + w / 2, y + h * 0.28, body, ha="center", va="center",
                fontsize=9.5, linespacing=1.35)
    return rect


def arrow(ax, start, end, text=None, text_pos=None):
    arr = FancyArrowPatch(start, end, arrowstyle="-|>", mutation_scale=14,
                          linewidth=1.6, color="#374151")
    ax.add_patch(arr)
    if text and text_pos:
        ax.text(text_pos[0], text_pos[1], text, ha="center", va="center", fontsize=9)


def create_er_diagram(image_path: Path):
    fig, ax = plt.subplots(figsize=(10.2, 6.0), dpi=180)
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 6)
    ax.axis("off")

    draw_box(ax, (0.7, 4.0), 2.0, 1.0, "用户", "user_id\nname / phone / role")
    draw_box(ax, (3.9, 4.0), 2.2, 1.0, "场馆", "venue_id\nname / type / address")
    draw_box(ax, (7.1, 4.0), 2.1, 1.0, "场次", "session_id\nvenue_id / date")

    draw_box(ax, (1.0, 1.2), 2.1, 1.0, "订单", "order_id\nuser_id / session_id")
    draw_box(ax, (4.0, 1.2), 2.1, 1.0, "评价", "review_id\norder_id / venue_id")

    arrow(ax, (2.7, 4.5), (3.9, 4.5), "1 对 多", (3.3, 4.85))
    arrow(ax, (6.1, 4.5), (7.1, 4.5), "1 对 多", (6.6, 4.85))
    arrow(ax, (1.7, 4.0), (2.0, 2.2), "1 对 多", (1.25, 3.0))
    arrow(ax, (4.9, 4.0), (5.0, 2.2), "1 对 多", (4.55, 3.0))
    arrow(ax, (8.0, 4.0), (5.6, 2.2), "1 对 多", (6.8, 3.0))
    arrow(ax, (2.1, 2.2), (4.0, 2.2), "1 对 0..1", (3.05, 2.55))

    ax.set_title("体育场馆预约系统 ER 图", fontsize=18, fontweight="bold", pad=12)
    fig.tight_layout()
    fig.savefig(image_path, bbox_inches="tight", facecolor="white")
    plt.close(fig)


def create_state_diagram(image_path: Path):
    fig, ax = plt.subplots(figsize=(10.2, 5.0), dpi=180)
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 5)
    ax.axis("off")

    draw_box(ax, (0.5, 2.0), 1.7, 1.0, "待支付", "PENDING", fc="#E8F1FF", ec="#3B82F6")
    draw_box(ax, (3.0, 3.0), 1.8, 1.0, "已确认", "CONFIRMED", fc="#E8FFF3", ec="#10B981")
    draw_box(ax, (3.0, 1.0), 1.8, 1.0, "已取消", "CANCELLED", fc="#FFF1F2", ec="#F43F5E")
    draw_box(ax, (6.0, 3.0), 1.8, 1.0, "退款中", "REFUNDING", fc="#FFF7ED", ec="#F97316")
    draw_box(ax, (8.2, 3.0), 1.6, 1.0, "已退款", "REFUNDED", fc="#F5F3FF", ec="#8B5CF6")
    draw_box(ax, (6.0, 1.0), 1.8, 1.0, "已使用", "USED", fc="#ECFDF5", ec="#22C55E")

    arrow(ax, (2.2, 2.5), (3.0, 3.5), "支付", (2.55, 3.2))
    arrow(ax, (2.2, 2.0), (3.0, 1.5), "取消", (2.55, 1.55))
    arrow(ax, (4.8, 3.5), (6.0, 3.5), "申请退款", (5.45, 3.85))
    arrow(ax, (7.8, 3.5), (8.2, 3.5), "审核通过", (8.0, 3.85))
    arrow(ax, (4.8, 3.0), (6.0, 1.5), "确认使用", (5.5, 2.15))
    arrow(ax, (4.8, 3.1), (3.0, 1.9), "取消", (3.95, 2.65))

    ax.set_title("订单状态流转图", fontsize=18, fontweight="bold", pad=12)
    fig.tight_layout()
    fig.savefig(image_path, bbox_inches="tight", facecolor="white")
    plt.close(fig)


def main():
    ensure_asset_dir()
    set_chinese_font()

    venues = read_json("venues.json")

    chart_path = ASSET_DIR / "capacity_distribution.png"
    er_path = ASSET_DIR / "er_diagram.png"
    state_path = ASSET_DIR / "order_state_machine.png"
    create_capacity_chart(chart_path, venues)
    create_er_diagram(er_path)
    create_state_diagram(state_path)

    template = next(ROOT.glob(TEMPLATE_NAME))
    doc = Document(str(template))

    # Cover and task division
    task_table = doc.tables[1]
    task_rows = [
        ["角色", "姓名", "分工", "贡献度"],
        ["组长", "张文杰", "项目整体设计、核心流程实现、文档统稿", "0.6"],
        ["组员", "许智森", "场馆展示、搜索筛选、地图页面与数据整理", "0.2"],
        ["组员", "陈锦涛", "测试验证、服务模块、素材整理与排版", "0.2"],
    ]
    fill_table(task_table, task_rows)

    # Chapter 1
    get_paragraph(doc, "第1章  项目简介").text = "第1章 项目简介"
    get_paragraph(doc, "（文字描述）").text = (
        "本项目是一个面向校园或公共体育场景的场馆预约 App，围绕“找场馆、选场次、下订单、看订单、写评价”五条主线展开。"
        "用户可以完成登录注册、浏览场馆、搜索与分类筛选、查看场地详情、选择日期和场次、确认支付、查看订单状态以及提交评价等操作；"
        "管理员账号则可进入后台页面进行场馆和订单管理。"
    )
    get_paragraph(doc, "（项目中用到了哪些Android知识和技术点）").text = (
        "项目使用了 Android Activity 跳转、MVP 分层、RecyclerView、TabLayout、SwipeRefreshLayout、BottomSheetDialog、AlertDialog、"
        "Gson JSON 解析、SharedPreferences 本地持久化、Handler 异步回调、Material Design 组件、Glide 图片加载、"
        "地图页面和自定义 Drawable 背景等技术点；同时配有单元测试覆盖预约冲突判断和订单状态机逻辑。"
    )

    # Chapter 2
    get_paragraph(doc, "数据分析").text = "第2章 数据分析"
    get_paragraph(doc, "（核心数据内容有哪些？如：用户数据、账单数据、商品信息、评价记录等）").text = (
        "核心数据主要包括 5 类：用户数据、场馆数据、场次数据、订单数据和评价数据。"
        "其中用户和场馆属于基础主数据，场次和订单属于业务过程数据，评价属于结果反馈数据。"
    )

    core_table_caption_anchor = get_paragraph(doc, "（核心数据内容有哪些？如：用户数据、账单数据、商品信息、评价记录等）")
    core_caption = insert_paragraph_after(core_table_caption_anchor, "表2-1 核心数据概览")
    core_caption.alignment = WD_ALIGN_PARAGRAPH.CENTER
    core_table = insert_table_after(doc, core_caption, 6, 4)
    core_table.style = "Table Grid"
    fill_table(core_table, [
        ["数据类型", "数量/状态", "存储位置", "作用"],
        ["用户数据", "5 条示例用户", "raw/users.json + SharedPreferences", "登录注册、身份识别"],
        ["场馆数据", "15 个场馆", "raw/venues.json", "展示场馆基础信息"],
        ["场次数据", "12 条基础记录，启动时自动补齐未来 7 天", "raw/sessions.json", "预约时间选择"],
        ["订单数据", "初始为空，运行时持续写入", "SharedPreferences 中的 JSON", "支付、取消、退款、使用确认"],
        ["评价数据", "初始为空，运行时持续写入", "SharedPreferences 中的 JSON", "反馈场馆体验"],
    ])

    core_chart = add_picture_after(core_table, chart_path, 5.8)
    core_chart_caption = add_caption_after(core_chart, "图2.1 场馆容量分布图")
    get_paragraph(doc, "（用户注册登录时验证数据；用户提交表单时保存数据；查询时读取数据。）").text = (
        "用户注册登录时会校验手机号、密码和重复账号；浏览场馆时读取场馆与场次数据；"
        "预约提交时写入订单并同步更新场次已预约人数；订单列表和评价列表则从本地持久化数据中读取并按条件筛选。"
    )
    get_paragraph(doc, "（数据处理方式？是否需要排序、筛选、统计、分页等）").text = (
        "数据处理以筛选和状态流转为主，包括按场馆类型筛选、按关键词搜索、按订单状态过滤、按日期获取场次、"
        "按时间区间检测预约冲突、按订单状态机限制合法操作，以及在启动时补齐未来 7 天的可预约场次。"
        "当前版本未单独实现分页功能。"
    )

    # Chapter 3
    get_paragraph(doc, "第3章  数据库设计").text = "第3章 数据库设计"
    get_paragraph(doc, "（说明使用哪些数据库类型，如SQLite、SharedPreferences等）").text = (
        "本项目没有使用传统 SQLite 作为唯一数据库，而是采用“内置 JSON + SharedPreferences + 可选 Node.js/Express 演示后端”的组合方案。"
        "静态主数据放在 `app/src/main/res/raw` 中，登录态和运行时订单、评价等数据保存在 `SharedPreferences` 的 JSON 字符串中；"
        "后端 `backend/server.js` 则提供了同结构的数据 API 演示，便于前后端分离展示。"
    )
    get_paragraph(doc, "（示例：采用本地SQLite数据库存储账单信息）").text = (
        "由于这是课程演示项目，数据持久化以轻量、可读、易调试为主，重点不是复杂数据库建模，而是把场馆预约的核心业务流程跑通。"
    )

    get_paragraph(doc, "（文字描述+数据表，列出：字段、数据类型、主键、外键，示例如下）").text = (
        "下面给出项目核心实体的字段设计。字段以文本 JSON 为主，业务关联主要通过 id、user_id、venue_id 和 session_id 完成。"
    )
    get_paragraph(doc, "表4-1 班级信息表").text = "表3-1 用户表"
    user_table = doc.tables[2]
    while len(user_table.rows) < 8:
        user_table.add_row()
    fill_table(user_table, [
        ["字段名", "类型", "约束", "描述"],
        ["id", "varchar(16)", "主键", "用户ID"],
        ["name", "varchar(50)", "非空", "用户姓名"],
        ["phone", "varchar(20)", "唯一", "登录账号"],
        ["password", "varchar(100)", "非空", "登录密码"],
        ["role", "varchar(20)", "非空", "角色标识（USER / VENUE_ADMIN / SUPER_ADMIN）"],
        ["venueId", "varchar(16)", "外键/可空", "管理员所属场馆"],
        ["avatar", "varchar(255)", "可空", "头像资源名"],
    ])

    venue_caption = insert_paragraph_after(user_table, "表3-2 场馆表")
    venue_caption.alignment = WD_ALIGN_PARAGRAPH.CENTER
    venue_table = insert_table_after(doc, venue_caption, 13, 4)
    venue_table.style = "Table Grid"
    fill_table(venue_table, [
        ["字段名", "类型", "约束", "描述"],
        ["id", "varchar(16)", "主键", "场馆ID"],
        ["name", "varchar(100)", "非空", "场馆名称"],
        ["type", "varchar(30)", "非空", "场馆类型"],
        ["address", "varchar(255)", "非空", "详细地址"],
        ["phone", "varchar(20)", "非空", "联系电话"],
        ["images", "json数组", "可空", "场馆图片资源"],
        ["facilities", "json数组", "可空", "配套设施列表"],
        ["latitude", "double", "可空", "纬度"],
        ["longitude", "double", "可空", "经度"],
        ["openTime", "varchar(10)", "非空", "营业开始时间"],
        ["closeTime", "varchar(10)", "非空", "营业结束时间"],
        ["description", "text", "可空", "场馆介绍"],
    ])

    session_caption = insert_paragraph_after(venue_table, "表3-3 场次表")
    session_caption.alignment = WD_ALIGN_PARAGRAPH.CENTER
    session_table = insert_table_after(doc, session_caption, 10, 4)
    session_table.style = "Table Grid"
    fill_table(session_table, [
        ["字段名", "类型", "约束", "描述"],
        ["id", "varchar(16)", "主键", "场次ID"],
        ["venueId", "varchar(16)", "外键", "所属场馆ID"],
        ["date", "date字符串", "非空", "预约日期"],
        ["startTime", "varchar(10)", "非空", "开始时间"],
        ["endTime", "varchar(10)", "非空", "结束时间"],
        ["price", "double", "非空", "场次价格"],
        ["totalCount", "int", "非空", "总容量"],
        ["bookedCount", "int", "非空", "已预约人数"],
        ["status", "varchar(20)", "非空", "AVAILABLE / FULL"],
    ])

    order_caption = insert_paragraph_after(session_table, "表3-4 订单表")
    order_caption.alignment = WD_ALIGN_PARAGRAPH.CENTER
    order_table = insert_table_after(doc, order_caption, 15, 4)
    order_table.style = "Table Grid"
    fill_table(order_table, [
        ["字段名", "类型", "约束", "描述"],
        ["id", "varchar(16)", "主键", "订单ID"],
        ["userId", "varchar(16)", "外键", "下单用户ID"],
        ["sessionId", "varchar(16)", "外键", "场次ID"],
        ["venueId", "varchar(16)", "外键", "场馆ID"],
        ["venueName", "varchar(100)", "非空", "场馆名称"],
        ["venueType", "varchar(30)", "非空", "场馆类型"],
        ["date", "date字符串", "非空", "预约日期"],
        ["startTime", "varchar(10)", "非空", "开始时间"],
        ["endTime", "varchar(10)", "非空", "结束时间"],
        ["amount", "double", "非空", "订单金额"],
        ["status", "varchar(20)", "非空", "PENDING / CONFIRMED / USED / CANCELLED / REFUNDING / REFUNDED"],
        ["paymentMethod", "varchar(20)", "可空", "支付方式"],
        ["createTime", "datetime字符串", "非空", "创建时间"],
        ["payTime", "datetime字符串", "可空", "支付时间"],
    ])

    review_caption = insert_paragraph_after(order_table, "表3-5 评价表")
    review_caption.alignment = WD_ALIGN_PARAGRAPH.CENTER
    review_table = insert_table_after(doc, review_caption, 8, 4)
    review_table.style = "Table Grid"
    fill_table(review_table, [
        ["字段名", "类型", "约束", "描述"],
        ["reviewId", "varchar(16)", "主键", "评价ID"],
        ["orderId", "varchar(16)", "外键", "关联订单ID"],
        ["venueId", "varchar(16)", "外键", "关联场馆ID"],
        ["userId", "varchar(16)", "外键", "评价用户ID"],
        ["rating", "int", "非空", "评分"],
        ["comment", "text", "可空", "评价内容"],
        ["createTime", "datetime字符串", "非空", "创建时间"],
    ])

    get_paragraph(doc, "（ER图和文字说明）").text = (
        "系统的数据关系以用户、场馆、场次、订单和评价为主。用户可以产生多个订单和多个评价；"
        "一个场馆可以对应多个场次和多个评价；一个场次可以被多个订单逐步占用，直到满员；"
        "订单与评价通过 orderId 关联，形成“预约后评价”的业务闭环。"
    )
    get_paragraph(doc, "（文字示例：一个用户有多个账单（1对多），账单表中的 user_id 是外键）").text = (
        "例如，订单表中的 userId、sessionId 和 venueId 都是关键外键；评价表中的 orderId 能够追溯到具体的一次预约，"
        "因此评价内容与订单状态天然绑定。"
    )
    er_anchor = get_paragraph(doc, "（ER图示例如下）")
    er_img_para = add_picture_after(er_anchor, er_path, 6.2)
    get_paragraph(doc, "图4.1 学生管理模块ER图").text = "图3.1 体育场馆预约系统ER图"
    get_paragraph(doc, "……").text = (
        "该 ER 图体现了项目的核心业务链路：用户先选择场馆和场次，再生成订单，最后在订单完成后提交评价。"
    )

    # Chapter 4
    get_paragraph(doc, "第4章  数据处理与功能实现").text = "第4章 数据处理与功能实现"
    get_paragraph(doc, "（示例：插入数据：调用某方法插入数据到表中）").text = (
        "新增操作主要体现在用户注册、订单创建和评价提交。"
        "注册时会把新用户写入用户缓存并同步持久化；订单创建时会把订单写入本地 JSON；评价提交时会生成评价编号并保存到本地数据源。"
    )
    get_paragraph(doc, "（示例可使用伪代码或实际代码片段说明：）").text = (
        "伪代码示例：\n"
        "1. 创建订单对象并填写用户、场次、场馆、金额等信息；\n"
        "2. 调用订单仓库保存订单，并把场次 bookedCount 加 1；\n"
        "3. 调用状态机校验支付/取消/退款等动作是否合法；\n"
        "4. 如订单状态变化，再同步更新订单表和场次表。"
    )
    get_paragraph(doc, 'Cursor cursor = db.query("bills", null, null, null, null, null, "date DESC");').text = (
        "本项目不直接使用 SQLite 查询语句，而是通过仓库层对 JSON 数据进行筛选："
        "例如按 userId 获取用户订单、按 venueId 和 date 获取场次、按关键字搜索场馆、按状态过滤订单。"
    )
    get_paragraph(doc, "（是否有统计、图表、数据分析等逻辑？示例：统计每月支出；图表展示每周消费趋势。）").text = (
        "项目中的核心逻辑包括：场次冲突检查、价格计算、订单状态流转和场次容量控制。"
        "其中预约冲突通过“同日期 + 时间区间重叠”判断；价格根据场馆类型和时段动态计算；"
        "订单状态由状态机统一限制，避免出现未支付直接使用、已取消继续支付等非法操作。"
    )
    state_img_para = add_picture_after(get_paragraph(doc, "（是否有统计、图表、数据分析等逻辑？示例：统计每月支出；图表展示每周消费趋势。）"), state_path, 6.2)
    state_caption = add_caption_after(state_img_para, "图4.1 订单状态流转图")

    # Chapter 5
    get_paragraph(doc, "数据展示与交互设计").text = "第5章 数据展示与交互设计"
    get_paragraph(doc, "（数据如何展示在界面上（RecyclerView？ListView？图表库？））").text = (
        "场馆列表页使用 RecyclerView 配合双列瀑布流布局展示卡片；订单页使用 RecyclerView + TabLayout 展示不同状态的订单；"
        "场次页按日期切换并以网格卡片展示可预约时段；详情页通过日期条和场次卡片完成选择；"
        "个人中心和服务中心则采用列表入口和卡片组合。"
    )
    get_paragraph(doc, "（是否支持用户筛选/搜索/排序等操作？）").text = (
        "支持关键词搜索、场馆类型筛选、订单状态筛选、下拉刷新和点击跳转等交互。"
        "搜索框使用防抖处理避免频繁刷新；类型筛选采用横向 Chip/标签；订单页通过 TabLayout 快速切换不同状态。"
        "当前版本以筛选和查询为主，未单独实现复杂排序。"
    )

    # Chapter 6
    get_paragraph(doc, "数据安全与异常处理（可选项，提高得分）").text = "第6章 数据安全与异常处理"
    sec_anchor = get_paragraph(doc, "第6章 数据安全与异常处理")
    sec_para = insert_paragraph_after(sec_anchor, (
        "项目对常见异常和边界条件做了基础控制：登录时检查账号和密码是否为空，注册时校验手机号是否重复，"
        "预约时先判断场次是否已满、是否过期以及是否与现有订单冲突，取消和退款操作则由订单状态机统一限制。"
        "登录态使用 SharedPreferences 保存当前用户信息，记住密码仅采用演示级编码方案，不适合作为生产环境的安全实现；"
        "如果后续继续完善，建议将密码改为加密存储，并把核心数据迁移到正式数据库或后端接口。"
    ))

    # Chapter 7
    get_paragraph(doc, "第7 章 总结").text = "第7章 总结"
    summary_anchor = get_paragraph(doc, "第7章 总结")
    summary_para = insert_paragraph_after(summary_anchor, (
        "本项目完整实现了体育场馆预约的核心闭环：用户登录后可以浏览场馆、筛选场次、发起预约、完成支付、管理订单并提交评价。"
        "在实现过程中，项目将数据层、仓库层、业务逻辑层和界面层进行了拆分，既便于演示，也便于后续继续扩展。"
        "后续若继续迭代，可进一步接入正式后端、增加真实支付和消息提醒，并把本地 JSON 数据迁移到数据库中统一管理。"
    ))

    output = ROOT / OUTPUT_NAME
    doc.save(str(output))
    print(f"Saved to: {output}")


if __name__ == "__main__":
    main()
