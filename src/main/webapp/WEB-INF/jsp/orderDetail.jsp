<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>订单详情</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=20260419">
</head>
<body>
<div class="wrap" style="max-width:980px;margin:24px auto;">
    <h2>订单详情</h2>

    <h3 class="detail-title">购买动漫明细</h3>
    <c:choose>
        <c:when test="${not empty orderItems}">
            <table class="item-table">
                <thead>
                <tr>
                    <th>封面</th>
                    <th>动漫名称</th>
                    <th>单价</th>
                    <th>数量</th>
                    <th>小计</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${orderItems}" var="item">
                    <tr>
                        <td><img class="cover" src="${item.animeCover}" alt="${item.animeTitle}" onerror="this.src='https://dummyimage.com/240x320/e8edf7/5b6a7e&text=Anime';"></td>
                        <td>${item.animeTitle}</td>
                        <td>￥${item.animePrice}</td>
                        <td>${item.quantity}</td>
                        <td>￥${item.subtotal}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:when>
        <c:otherwise>
            <div class="item" style="margin-top:8px; margin-bottom:14px;">当前订单暂无可展示的动漫明细。</div>
        </c:otherwise>
    </c:choose>

    <div class="grid">
        <div class="item">
            <div class="label">订单ID</div>
            <div class="value">${order.orderId}</div>
        </div>
        <div class="item">
            <div class="label">订单编号</div>
            <div class="value">${order.orderNumber}</div>
        </div>
        <div class="item">
            <div class="label">客户姓名</div>
            <div class="value">${order.customerName}</div>
        </div>
        <div class="item">
            <div class="label">客户电话</div>
            <div class="value">${order.customerPhone}</div>
        </div>
        <div class="item">
            <div class="label">订单日期</div>
            <div class="value"><fmt:formatDate value="${order.orderDate}" pattern="yyyy-MM-dd"/></div>
        </div>
        <div class="item">
            <div class="label">订单状态</div>
            <div class="value">${order.status}</div>
        </div>
        <div class="item">
            <div class="label">支付方式</div>
            <div class="value">${order.paymentMethod}</div>
        </div>
        <div class="item">
            <div class="label">总金额</div>
            <div class="value">￥${order.totalAmount}</div>
        </div>
        <div class="item full">
            <div class="label">配送地址</div>
            <div class="value">${order.deliveryAddress}</div>
        </div>
        <div class="item full">
            <div class="label">备注</div>
            <div class="value">${order.notes}</div>
        </div>
        <div class="item">
            <div class="label">创建时间</div>
            <div class="value"><fmt:formatDate value="${order.createdTime}" pattern="yyyy-MM-dd HH:mm:ss"/></div>
        </div>
        <div class="item">
            <div class="label">更新时间</div>
            <div class="value"><fmt:formatDate value="${order.updatedTime}" pattern="yyyy-MM-dd HH:mm:ss"/></div>
        </div>
    </div>

    <div class="actions">
        <a class="btn" href="${pageContext.request.contextPath}/order/profile">返回个人中心</a>
        <a class="btn" href="${pageContext.request.contextPath}/order/toUpdateOrder/${order.orderId}">去修改</a>
    </div>
</div>
</body>
</html>
