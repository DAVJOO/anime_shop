<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>订单确认</title>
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
        <h2>订单确认页</h2>
        <div class="box">
            <div class="items">
                <table>
                    <thead>
                    <tr>
                        <th>动漫名称</th>
                        <th>单价</th>
                        <th>数量</th>
                        <th>小计</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${confirmItems}" var="item">
                        <tr>
                            <td>${item.anime.title}</td>
                            <td>￥${item.anime.price}</td>
                            <td>${item.quantity}</td>
                            <td>￥${item.subtotal}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
            <div class="total">总计：￥${totalAmount}</div>

            <form action="${pageContext.request.contextPath}/cart/submitOrder" method="post">
                <input type="hidden" name="mode" value="${mode}">
                <div class="form-grid">
                    <div>
                        <label>客户姓名</label>
                        <input type="text" name="customerName" value="${sessionScope.loginUser.username}" required>
                    </div>
                    <div>
                        <label>客户电话</label>
                        <input type="text" name="customerPhone" pattern="^1[3-9][0-9]{9}$" title="请输入11位中国大陆手机号，例如 13900000000" required>
                    </div>
                    <div>
                        <label>订单日期</label>
                        <input type="date" name="orderDate" value="${today}" required>
                    </div>
                    <div>
                        <label>支付方式</label>
                        <select name="paymentMethod">
                            <option value="微信">微信</option>
                            <option value="支付宝">支付宝</option>
                            <option value="银行卡">银行卡</option>
                        </select>
                    </div>
                    <div class="full">
                        <label>配送地址</label>
                        <c:choose>
                            <c:when test="${not empty addressList}">
                                <select name="deliveryAddress" required>
                                    <c:forEach items="${addressList}" var="address" varStatus="st">
                                        <option value="${address}" ${st.first ? 'selected' : ''}>${address}</option>
                                    </c:forEach>
                                </select>
                            </c:when>
                            <c:otherwise>
                                <input type="text" name="deliveryAddress" value="${defaultAddress}" placeholder="请先在个人中心添加地址" required>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="full">
                        <label>备注</label>
                        <textarea name="notes" rows="3" placeholder="可选"></textarea>
                    </div>
                </div>

                <div class="actions">
                    <button class="btn btn-warn" type="submit" name="actionType" value="later">稍后处理</button>
                    <button class="btn btn-main" type="submit" name="actionType" value="payNow">立即付款</button>
                </div>
            </form>
        </div>
    </main>
</div>
</body>
</html>
