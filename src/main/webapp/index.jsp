<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- 访问根路径时，直接转发到 /user/toLogin 请求 --%>
<% response.sendRedirect(request.getContextPath() + "/user/toLogin"); %>
