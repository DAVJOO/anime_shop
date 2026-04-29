<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>添加动漫</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=20260419">
</head>
<body>
<div class="layout">
    <aside class="sidebar">
        <p class="welcome">欢迎：${sessionScope.loginUser.username}</p>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/anime/allAnime">主页</a>
            <a href="${pageContext.request.contextPath}/order/profile">个人中心</a>
            <a href="${pageContext.request.contextPath}/cart/index">购物车</a>
            <a class="active" href="${pageContext.request.contextPath}/anime/toAddAnime">添加动漫</a>
            <a href="${pageContext.request.contextPath}/user/logout">退出登录</a>
        </nav>
    </aside>

    <main class="main">
        <div class="box">
            <h2 style="margin-top:0;">添加动漫</h2>
            <c:if test="${not empty msg}">
                <div style="margin-bottom:10px;color:#d23e3e;">${msg}</div>
            </c:if>
            <form id="addAnimeForm" action="${pageContext.request.contextPath}/anime/addAnime" method="post" enctype="multipart/form-data" onsubmit="return validateAnimeFields(this)">
                <div class="grid">
                    <div class="full">
                        <label>动漫名称</label>
                        <input type="text" name="title" required>
                    </div>
                    <div>
                        <label>播放时间</label>
                        <input type="date" name="publishTime" required>
                    </div>
                    <div>
                        <label>导演</label>
                        <input type="text" name="director" required>
                    </div>
                    <div>
                        <label>价格</label>
                        <input type="number" step="0.01" min="0.01" max="999999.99" name="price" required>
                    </div>
                    <div>
                        <label>库存</label>
                        <input type="number" step="1" min="0" max="999999" name="stock" required>
                    </div>
                    <div class="full">
                        <label>封面图片（从本地选择）</label>
                        <input type="file" name="coverFile" accept="image/*" required>
                    </div>
                </div>
                <button class="btn" type="submit">保存动漫</button>
            </form>
        </div>
    </main>
</div>
<script>
    function validateAnimeFields(form) {
        var price = form.price ? Number(form.price.value) : NaN;
        var stock = form.stock ? Number(form.stock.value) : NaN;

        if (!Number.isFinite(price) || price <= 0 || Math.round(price * 100) !== price * 100) {
            alert('价格必须是大于0的金额，且最多保留两位小数');
            if (form.price) {
                form.price.focus();
            }
            return false;
        }

        if (!Number.isInteger(stock) || stock < 0) {
            alert('库存必须是大于等于0的整数');
            if (form.stock) {
                form.stock.focus();
            }
            return false;
        }

        return true;
    }
</script>
</body>
</html>
