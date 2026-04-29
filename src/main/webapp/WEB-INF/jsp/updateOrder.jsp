<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>修改订单</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=20260419">
</head>
<body>
<div class="wrap" style="max-width:920px;margin:24px auto;">
    <h2>修改订单</h2>
    <div class="msg">${msg}</div>
    <form id="updateOrderForm" action="${pageContext.request.contextPath}/order/updateOrder" method="post">
        <input type="hidden" name="orderId" value="${order.orderId}">
        <div class="grid">
            <div>
                <label>订单编号（不可修改）</label>
                <input class="readonly" type="text" value="${order.orderNumber}" readonly>
            </div>
            <div>
                <label>创建时间（不可修改）</label>
                <input class="readonly" type="text" value="<fmt:formatDate value='${order.createdTime}' pattern='yyyy-MM-dd HH:mm:ss'/>" readonly>
            </div>
            <div>
                <label>客户姓名</label>
                <input type="text" name="customerName" value="${order.customerName}" required>
            </div>
            <div>
                <label>客户电话</label>
                <input type="text" name="customerPhone" value="${order.customerPhone}" pattern="^1[3-9][0-9]{9}$" title="请输入11位中国大陆手机号，例如 13900000000" required>
            </div>
            <div>
                <label>订单日期</label>
                <input type="date" name="orderDate" value="<fmt:formatDate value='${order.orderDate}' pattern='yyyy-MM-dd'/>" required>
            </div>
            <div>
                <label>订单状态</label>
                <input class="readonly" type="text" value="${order.status}" readonly>
                <input id="statusSelect" type="hidden" name="status" value="${order.status}">
            </div>
            <div>
                <label>总金额</label>
                <input type="number" step="0.01" name="totalAmount" value="${order.totalAmount}" required>
            </div>
            <div>
                <label>支付方式</label>
                <select name="paymentMethod">
                    <option value="微信" ${order.paymentMethod=='微信' ? 'selected' : ''}>微信</option>
                    <option value="支付宝" ${order.paymentMethod=='支付宝' ? 'selected' : ''}>支付宝</option>
                    <option value="银行卡" ${order.paymentMethod=='银行卡' ? 'selected' : ''}>银行卡</option>
                    <c:if test="${order.paymentMethod != '微信' && order.paymentMethod != '支付宝' && order.paymentMethod != '银行卡' && not empty order.paymentMethod}">
                        <option value="${order.paymentMethod}" selected>${order.paymentMethod}</option>
                    </c:if>
                </select>
            </div>
            <div class="full">
                <label>配送地址</label>
                <input type="text" name="deliveryAddress" value="${order.deliveryAddress}">
            </div>
            <div class="full">
                <label>备注</label>
                <textarea name="notes" rows="3">${order.notes}</textarea>
            </div>
        </div>
        <div class="actions order-update-actions">
            <button class="btn" type="submit">保存修改</button>
            <c:if test="${order.status == '待处理'}">
                <button class="btn" type="button" onclick="submitWithStatus('进行中')">付款</button>
            </c:if>
            <c:if test="${order.status == '进行中'}">
                <button class="btn" type="button" onclick="submitWithStatus('已完成')">确定收货</button>
            </c:if>
            <c:if test="${order.status == '待处理' || order.status == '进行中'}">
                <button class="btn" type="button" onclick="submitWithStatus('已取消')">取消订单</button>
            </c:if>
            <a class="btn" href="${pageContext.request.contextPath}/order/profile">返回个人中心</a>
        </div>
    </form>
</div>
<script>
    function submitWithStatus(status) {
        document.getElementById('statusSelect').value = status;
        document.getElementById('updateOrderForm').submit();
    }
</script>
</body>
</html>
