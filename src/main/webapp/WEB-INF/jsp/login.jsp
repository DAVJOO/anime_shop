<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=20260419">
</head>
<body>
<div class="auth-shell">
    <div class="auth-card">
        <h2 class="auth-title">动漫光碟购买网</h2>
        <p class="auth-subtitle">Secure Access Gateway</p>
        <c:if test="${not empty msg}">
            <div class="msg">${msg}</div>
        </c:if>
        <form action="${pageContext.request.contextPath}/user/login" method="post">
            <div class="form-item">
                <label>用户名</label>
                <input type="text" name="username" required>
            </div>
            <div class="form-item">
                <label>密码</label>
                <input type="password" name="password" required>
            </div>
            <div class="form-item">
                <input type="submit" class="btn" value="登录">
            </div>
        </form>
        <div class="auth-link">
            还没有账号？<a href="${pageContext.request.contextPath}/user/toRegister">去注册</a>
        </div>
    </div>
</div>
</body>
</html>