<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>修改动漫</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=20260419">
</head>
<body>
<div class="wrap" style="max-width:820px; margin:24px auto;">
    <h2>修改动漫</h2>
    <c:if test="${not empty msg}">
        <div style="margin-bottom:10px;color:#d23e3e;">${msg}</div>
    </c:if>
    <form id="updateAnimeForm" action="${pageContext.request.contextPath}/anime/updateAnime" method="post" enctype="multipart/form-data" onsubmit="return validateAnimeFields(this)">
        <input type="hidden" name="id" value="${anime.id}">
        <input type="hidden" name="coverImg" value="${anime.coverImg}">
        <div class="grid">
            <div class="full">
                <label>动漫名称</label>
                <input type="text" name="title" value="${anime.title}" required>
            </div>
            <div>
                <label>播放时间</label>
                <input type="date" name="publishTime" value="<fmt:formatDate value='${anime.publishTime}' pattern='yyyy-MM-dd'/>" required>
            </div>
            <div>
                <label>导演</label>
                <input type="text" name="director" value="${anime.director}" required>
            </div>
            <div>
                <label>价格</label>
                <input type="number" step="0.01" min="0.01" max="999999.99" name="price" value="${anime.price}" required>
            </div>
            <div>
                <label>库存</label>
                <input type="number" step="1" min="0" max="999999" name="stock" value="${anime.stock}" required>
            </div>
            <div class="full">
                <label>当前封面</label>
                <input type="text" value="${anime.coverImg}" readonly>
            </div>
            <div class="full">
                <label>上传新封面（不上传则保留原图）</label>
                <input type="file" name="coverFile" accept="image/*">
            </div>
        </div>
        <button class="btn" type="submit">保存修改</button>
        <a class="btn" href="${pageContext.request.contextPath}/anime/allAnime">返回主页</a>
    </form>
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
