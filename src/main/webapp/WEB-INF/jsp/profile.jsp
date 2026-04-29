<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>个人中心</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=20260419">
</head>
<body>
<div class="layout">
    <aside class="sidebar">
        <p class="welcome">欢迎：${sessionScope.loginUser.username}</p>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/anime/allAnime">主页</a>
            <a class="active" href="${pageContext.request.contextPath}/order/profile">个人中心</a>
            <a href="${pageContext.request.contextPath}/cart/index">购物车</a>
            <a href="${pageContext.request.contextPath}/anime/toAddAnime">添加动漫</a>
            <a href="${pageContext.request.contextPath}/user/logout">退出登录</a>
        </nav>
    </aside>

    <main class="main">
        <div class="card">
            <h3>用户基本信息</h3>
            <div class="user-grid">
                <div><span class="small">用户名：</span>${sessionScope.loginUser.username}</div>
                <div><span class="small">电话：</span>${sessionScope.loginUser.tel}</div>
                <div><span class="small">邮箱：</span>${sessionScope.loginUser.email}</div>
            </div>
            <c:if test="${not empty msg}"><div class="msg">${msg}</div></c:if>
        </div>

        <div class="card address-box">
            <h3>配送地址管理</h3>
            <c:set var="addrRaw" value="${sessionScope.loginUser.deliveryAddresses}"/>
            <c:choose>
                <c:when test="${not empty addrRaw}">
                    <ol class="address-list">
                        <c:forEach items="${addressList}" var="addr" varStatus="st">
                            <li>
                                <span class="address-text">${addr}</span>
                                <form action="${pageContext.request.contextPath}/user/deleteAddress" method="post" onsubmit="return confirm('确认删除该地址吗？');">
                                    <input type="hidden" name="index" value="${st.index}">
                                    <button type="submit" class="btn-mini">删除</button>
                                </form>
                            </li>
                        </c:forEach>
                    </ol>
                </c:when>
                <c:otherwise>
                    <div class="small">当前暂无配送地址，请先添加。</div>
                </c:otherwise>
            </c:choose>
            <form class="address-add" id="addressForm" action="${pageContext.request.contextPath}/user/addAddress" method="post" onsubmit="return buildAddressBeforeSubmit()">
                <select id="province" name="province" required></select>
                <select id="city" name="city" required></select>
                <select id="district" name="district" required></select>
                <input id="detailAddress" type="text" name="detailAddress" class="full" placeholder="请输入具体住址，如 xx路xx号xx室" required>
                <input id="addressHidden" type="hidden" name="address">
                <button class="btn" type="submit">添加地址</button>
            </form>
        </div>

        <div class="card search">
            <h3>订单筛选</h3>
            <form action="${pageContext.request.contextPath}/order/profile" method="get">
                <input type="number" name="orderId" value="${orderId}" placeholder="按订单ID查询">
                <input type="text" name="orderNumber" value="${orderNumber}" placeholder="按订单编号查询">
                <input type="text" name="customerName" value="${customerName}" placeholder="客户姓名模糊查询">
                <select name="status">
                    <option value="">全部状态</option>
                    <option value="待处理" ${status=='待处理' ? 'selected' : ''}>待处理</option>
                    <option value="进行中" ${status=='进行中' ? 'selected' : ''}>进行中</option>
                    <option value="已完成" ${status=='已完成' ? 'selected' : ''}>已完成</option>
                    <option value="已取消" ${status=='已取消' ? 'selected' : ''}>已取消</option>
                </select>
                <input type="date" name="startDate" value="${startDate}" placeholder="起始日期">
                <input type="date" name="endDate" value="${endDate}" placeholder="结束日期">
                <button class="btn" type="submit">查询</button>
            </form>
        </div>

        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>订单ID</th>
                    <th>订单编号</th>
                    <th>客户姓名</th>
                    <th>客户电话</th>
                    <th>订单日期</th>
                    <th>总金额</th>
                    <th>状态</th>
                    <th>支付方式</th>
                    <th>收货地址</th>
                    <th>备注</th>
                    <th>创建时间</th>
                    <th>更新时间</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${pageInfo.list}" var="order">
                    <tr>
                        <td>${order.orderId}</td>
                        <td>${order.orderNumber}</td>
                        <td>${order.customerName}</td>
                        <td>${order.customerPhone}</td>
                        <td><fmt:formatDate value="${order.orderDate}" pattern="yyyy-MM-dd"/></td>
                        <td>￥${order.totalAmount}</td>
                        <td>
                            <c:choose>
                                <c:when test="${order.status == '待处理'}"><span class="status-pill status-pending">待处理</span></c:when>
                                <c:when test="${order.status == '进行中'}"><span class="status-pill status-active">进行中</span></c:when>
                                <c:when test="${order.status == '已完成'}"><span class="status-pill status-done">已完成</span></c:when>
                                <c:otherwise><span class="status-pill status-cancel">已取消</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>${order.paymentMethod}</td>
                        <td>${order.deliveryAddress}</td>
                        <td>${order.notes}</td>
                        <td><fmt:formatDate value="${order.createdTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                        <td><fmt:formatDate value="${order.updatedTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                        <td class="ops">
                            <a class="btn btn-inline" href="${pageContext.request.contextPath}/order/detail/${order.orderId}">详情</a>
                            <a class="btn btn-inline btn-edit" href="${pageContext.request.contextPath}/order/toUpdateOrder/${order.orderId}">修改</a>
                            <a class="btn btn-inline btn-delete" href="${pageContext.request.contextPath}/order/deleteOrder/${order.orderId}" onclick="return confirm('确认将该订单标记为已取消吗？');">删除</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>

        <div class="pagination">
            <c:if test="${pageInfo.hasPreviousPage}">
                <a href="${pageContext.request.contextPath}/order/profile?pageNum=${pageInfo.prePage}&orderId=${orderId}&orderNumber=${orderNumber}&customerName=${customerName}&status=${status}&startDate=${startDate}&endDate=${endDate}">上一页</a>
            </c:if>
            <c:forEach items="${pageInfo.navigatepageNums}" var="p">
                <c:choose>
                    <c:when test="${p == pageInfo.pageNum}">
                        <span class="current">${p}</span>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/order/profile?pageNum=${p}&orderId=${orderId}&orderNumber=${orderNumber}&customerName=${customerName}&status=${status}&startDate=${startDate}&endDate=${endDate}">${p}</a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>
            <c:if test="${pageInfo.hasNextPage}">
                <a href="${pageContext.request.contextPath}/order/profile?pageNum=${pageInfo.nextPage}&orderId=${orderId}&orderNumber=${orderNumber}&customerName=${customerName}&status=${status}&startDate=${startDate}&endDate=${endDate}">下一页</a>
            </c:if>
            <span>共 ${pageInfo.total} 条</span>
        </div>
    </main>
</div>
<script>
    var REGION_DATA = {
        "北京": {"北京市": ["东城区", "西城区", "朝阳区", "海淀区", "丰台区", "通州区"]},
        "上海": {"上海市": ["黄浦区", "徐汇区", "长宁区", "浦东新区", "闵行区", "宝山区"]},
        "广东省": {
            "广州市": ["越秀区", "天河区", "海珠区", "白云区", "番禺区"],
            "深圳市": ["福田区", "南山区", "罗湖区", "宝安区", "龙岗区"]
        },
        "江苏省": {
            "南京市": ["玄武区", "秦淮区", "建邺区", "鼓楼区", "江宁区"],
            "苏州市": ["姑苏区", "虎丘区", "吴中区", "相城区", "工业园区"]
        },
        "浙江省": {
            "杭州市": ["上城区", "拱墅区", "西湖区", "滨江区", "余杭区"],
            "宁波市": ["海曙区", "江北区", "镇海区", "鄞州区", "北仑区"]
        },
        "河南省": {
            "郑州市": ["中原区", "二七区", "金水区", "惠济区", "管城回族区"],
            "洛阳市": ["西工区", "老城区", "涧西区", "洛龙区", "瀍河回族区"]
        },
        "四川省": {
            "成都市": ["锦江区", "青羊区", "金牛区", "武侯区", "成华区"],
            "绵阳市": ["涪城区", "游仙区", "安州区", "江油市", "三台县"]
        }
    };

    function fillSelect(selectEl, values) {
        selectEl.innerHTML = '';
        for (var i = 0; i < values.length; i++) {
            var option = document.createElement('option');
            option.value = values[i];
            option.textContent = values[i];
            selectEl.appendChild(option);
        }
    }

    function refreshCities() {
        var province = document.getElementById('province').value;
        var citySelect = document.getElementById('city');
        var districtSelect = document.getElementById('district');
        var cities = Object.keys(REGION_DATA[province] || {});
        fillSelect(citySelect, cities);
        refreshDistricts();
    }

    function refreshDistricts() {
        var province = document.getElementById('province').value;
        var city = document.getElementById('city').value;
        var districtSelect = document.getElementById('district');
        var districts = (REGION_DATA[province] && REGION_DATA[province][city]) ? REGION_DATA[province][city] : [];
        fillSelect(districtSelect, districts);
    }

    function initRegionSelectors() {
        var provinceSelect = document.getElementById('province');
        var provinces = Object.keys(REGION_DATA);
        fillSelect(provinceSelect, provinces);
        refreshCities();
        provinceSelect.addEventListener('change', refreshCities);
        document.getElementById('city').addEventListener('change', refreshDistricts);
    }

    function buildAddressBeforeSubmit() {
        var province = document.getElementById('province').value;
        var city = document.getElementById('city').value;
        var district = document.getElementById('district').value;
        var detail = document.getElementById('detailAddress').value.trim();
        if (!detail) {
            alert('请填写具体住址');
            return false;
        }
        document.getElementById('addressHidden').value = province + '-' + city + '-' + district + '-' + detail;
        return true;
    }

    initRegionSelectors();
</script>
</body>
</html>
