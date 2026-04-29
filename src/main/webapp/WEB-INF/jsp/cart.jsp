<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>购物车</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=20260419">
</head>
<body>
<div class="layout">
    <aside class="sidebar">
        <p class="welcome">欢迎：${sessionScope.loginUser.username}</p>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/anime/allAnime">主页</a>
            <a href="${pageContext.request.contextPath}/order/profile">个人中心</a>
            <a class="active" href="${pageContext.request.contextPath}/cart/index">购物车</a>
            <a href="${pageContext.request.contextPath}/anime/toAddAnime">添加动漫</a>
            <a href="${pageContext.request.contextPath}/user/logout">退出登录</a>
        </nav>
    </aside>

    <main class="main">
        <h2>购物车</h2>
        <c:if test="${not empty msg}"><div class="msg">${msg}</div></c:if>

        <c:choose>
            <c:when test="${not empty cartItems}">
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>封面</th>
                            <th>动漫名称</th>
                            <th>单价</th>
                            <th>数量</th>
                            <th>小计</th>
                            <th>操作</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach items="${cartItems}" var="item">
                            <tr>
                                <td><img class="cover" src="${item.anime.coverImg}" alt="${item.anime.title}" onerror="this.src='https://dummyimage.com/240x320/e8edf7/5b6a7e&text=Anime';"></td>
                                <td>${item.anime.title}</td>
                                <td>￥${item.anime.price}</td>
                                <td>
                                    <form action="${pageContext.request.contextPath}/cart/update" method="post" style="display:flex; gap:6px; align-items:center;">
                                        <input type="hidden" name="animeId" value="${item.anime.id}">
                                        <input class="qty" type="number" name="quantity" min="1" max="${item.anime.stock}" value="${item.quantity}">
                                        <button class="btn" type="submit">更新</button>
                                    </form>
                                </td>
                                <td>￥${item.subtotal}</td>
                                <td>
                                    <a class="btn btn-danger" href="${pageContext.request.contextPath}/cart/remove/${item.anime.id}" onclick="return confirm('确认删除该商品吗？');">删除</a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <div class="footer">
                    <div class="total">总计：￥${totalAmount}</div>
                    <a class="btn" href="${pageContext.request.contextPath}/cart/toConfirm">去付款</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty">购物车为空，去主页挑选动漫吧。</div>
            </c:otherwise>
        </c:choose>
    </main>
</div>
</body>
</html>
