<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>动漫详情</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=20260419">
</head>
<body>
<div class="layout">
    <aside class="sidebar">
        <p class="welcome">欢迎：${sessionScope.loginUser.username}</p>
        <nav class="menu">
            <a class="active" href="${pageContext.request.contextPath}/anime/allAnime">主页</a>
            <a href="${pageContext.request.contextPath}/order/profile">个人中心</a>
            <a href="${pageContext.request.contextPath}/cart/index">购物车</a>
            <a href="${pageContext.request.contextPath}/anime/toAddAnime">添加动漫</a>
            <a href="${pageContext.request.contextPath}/user/logout">退出登录</a>
        </nav>
    </aside>

    <main class="main">
        <div class="box anime-detail">
            <div class="anime-detail-poster">
                <img class="cover" src="${anime.coverImg}" alt="${anime.title}" onerror="this.src='https://dummyimage.com/360x480/e8edf7/5b6a7e&text=Anime';">
            </div>

            <div class="anime-detail-main">
                <div class="anime-title-row">
                    <h2 class="title">${anime.title}</h2>
                    <span class="anime-stock-chip">库存：${anime.stock}</span>
                </div>

                <div class="anime-meta-grid">
                    <div class="anime-meta-item">
                        <div class="small">播放时间</div>
                        <div><fmt:formatDate value="${anime.publishTime}" pattern="yyyy-MM-dd"/></div>
                    </div>
                    <div class="anime-meta-item">
                        <div class="small">导演</div>
                        <div>${anime.director}</div>
                    </div>
                </div>

                <div class="anime-price-panel">
                    <span class="small">到手价</span>
                    <div class="price">￥${anime.price}</div>
                </div>

                <div class="anime-buy-panel">
                    <c:choose>
                        <c:when test="${anime.stock gt 0}">
                            <form class="purchase-form" action="${pageContext.request.contextPath}/cart/add/${anime.id}" method="post">
                                <label>购买数量</label>
                                <input type="number" name="quantity" value="1" min="1" max="${anime.stock}">
                                <button class="btn btn-cart purchase-btn" type="submit">加入购物车</button>
                            </form>

                            <form class="purchase-form" action="${pageContext.request.contextPath}/cart/toConfirmDirect/${anime.id}" method="get">
                                <label>快速购买</label>
                                <input type="number" name="quantity" value="1" min="1" max="${anime.stock}">
                                <button class="btn btn-buy purchase-btn" type="submit">直接购买</button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <div class="small">当前库存为 0，暂不可购买</div>
                            <div class="actions">
                                <button class="btn purchase-btn" type="button" disabled>加入购物车（已售罄）</button>
                                <button class="btn purchase-btn" type="button" disabled>直接购买（已售罄）</button>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="actions anime-admin-actions">
                    <a class="btn btn-delete" href="${pageContext.request.contextPath}/anime/deleteAnime/${anime.id}" onclick="return confirm('确认删除该动漫吗？删除后无法恢复。');">删除动漫</a>
                    <a class="btn btn-edit" href="${pageContext.request.contextPath}/anime/toUpdateAnime/${anime.id}">修改动漫</a>
                </div>

                <a class="back anime-back" href="${pageContext.request.contextPath}/anime/allAnime">返回列表</a>
            </div>
        </div>
    </main>
</div>
</body>
</html>
