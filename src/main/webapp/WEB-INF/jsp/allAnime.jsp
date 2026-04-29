<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>动漫主页</title>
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
        <div class="hero-brand">动漫光碟购买网</div>
        <div class="topbar">
            <h2 class="title">动漫列表</h2>
            <form class="search-form" action="${pageContext.request.contextPath}/anime/allAnime" method="get">
                <input type="text" name="keyword" value="${keyword}" placeholder="输入动漫名称进行模糊查询">
                <button class="btn" type="submit">搜索</button>
            </form>
        </div>

        <c:choose>
            <c:when test="${not empty animes}">
                <div class="anime-grid">
                    <c:forEach items="${animes}" var="anime">
                        <a class="card" href="${pageContext.request.contextPath}/anime/getAnime/${anime.id}">
                            <img class="cover" src="${anime.coverImg}" alt="${anime.title}" onerror="this.src='https://dummyimage.com/360x480/e8edf7/5b6a7e&text=Anime';">
                            <div class="meta">
                                <div class="name">${anime.title}</div>
                                <div class="price">￥${anime.price}</div>
                            </div>
                            <div class="hover">
                                <div>播放时间：<fmt:formatDate value="${anime.publishTime}" pattern="yyyy-MM-dd"/></div>
                                <div style="margin-top:8px;">导演：${anime.director}</div>
                            </div>
                        </a>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty">暂无动漫数据</div>
            </c:otherwise>
        </c:choose>
    </main>
</div>
</body>
</html>
