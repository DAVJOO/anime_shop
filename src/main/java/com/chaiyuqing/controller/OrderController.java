package com.chaiyuqing.controller;

import com.chaiyuqing.pojo.Order;
import com.chaiyuqing.pojo.OrderItem;
import com.chaiyuqing.pojo.User;
import com.chaiyuqing.service.OrderItemService;
import com.chaiyuqing.service.OrderService;
import com.chaiyuqing.service.UserService;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {

    private static final String FLASH_MSG_KEY = "flashMsg";

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private UserService userService;

    // 统一订单相关日期参数格式
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        binder.registerCustomEditor(Date.class, new CustomDateEditor(format, true));
    }

    // 个人中心订单列表
    @RequestMapping("/allOrder")
    public String getAllOrders(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "orderId", required = false) Integer orderId,
            @RequestParam(value = "orderNumber", required = false) String orderNumber,
            @RequestParam(value = "customerName", required = false) String customerName,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            HttpSession session,
            Model model
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        PageInfo<Order> pageInfo = orderService.queryOrderPage(
                pageNum,
                10,
                orderId,
                trim(orderNumber),
                trim(customerName),
                trim(status),
                trim(startDate),
                trim(endDate)
        );
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("orderId", orderId == null ? "" : orderId);
        model.addAttribute("orderNumber", safe(orderNumber));
        model.addAttribute("customerName", safe(customerName));
        model.addAttribute("status", safe(status));
        model.addAttribute("startDate", safe(startDate));
        model.addAttribute("endDate", safe(endDate));
        model.addAttribute("addressList", userService.getDeliveryAddressList(loginUser));
        model.addAttribute("activeMenu", "profile");
        model.addAttribute("msg", popFlash(session));
        return "profile";
    }

    @RequestMapping("/profile")
    // 个人中心入口：复用 allOrder 查询逻辑
    public String profile(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "orderId", required = false) Integer orderId,
            @RequestParam(value = "orderNumber", required = false) String orderNumber,
            @RequestParam(value = "customerName", required = false) String customerName,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            HttpSession session,
            Model model
    ) {
        return getAllOrders(pageNum, orderId, orderNumber, customerName, status, startDate, endDate, session, model);
    }

    // 逻辑删除（改为 已取消）
    @RequestMapping("/deleteOrder/{orderId}")
    public String logicDeleteOrder(@PathVariable("orderId") Integer orderId, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        orderService.logicDeleteOrder(orderId);
        pushFlash(session, "订单已取消");
        return "redirect:/order/profile";
    }

    // 跳转到修改页面
    @RequestMapping("/toUpdateOrder/{orderId}")
    public String toUpdateOrder(@PathVariable("orderId") Integer orderId, Model model, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Order order = orderService.getOrderById(orderId);
        model.addAttribute("order", order);
        model.addAttribute("activeMenu", "profile");
        return "updateOrder";
    }

    @RequestMapping("/detail/{orderId}")
    // 订单详情：查询订单主信息和订单明细
    public String orderDetail(@PathVariable("orderId") Integer orderId, Model model, HttpSession session, HttpServletRequest request) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Order order = orderService.getOrderById(orderId);
        java.util.List<OrderItem> orderItems = orderItemService.getItemsByOrderId(orderId);
        normalizeOrderItemCovers(orderItems, request);
        model.addAttribute("order", order);
        model.addAttribute("orderItems", orderItems);
        model.addAttribute("activeMenu", "profile");
        return "orderDetail";
    }

    // 修改订单（带状态校验）
    @PostMapping("/updateOrder")
    public String updateOrder(Order order, Model model, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        int result = orderService.updateOrder(order);
        if (result > 0) {
            pushFlash(session, "订单更新成功");
            return "redirect:/order/profile";
        }
        Order dbOrder = orderService.getOrderById(order.getOrderId());
        model.addAttribute("order", dbOrder);
        model.addAttribute("msg", "订单状态流转不符合业务规则，更新失败");
        return "updateOrder";
    }

    // 去掉查询参数两端空白，减少脏参数导致的查询偏差
    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    // 统一把 null 转为空串，方便回显
    private String safe(String value) {
        return value == null ? "" : value;
    }

    // 写入一次性提示消息到 Session
    private void pushFlash(HttpSession session, String msg) {
        session.setAttribute(FLASH_MSG_KEY, msg);
    }

    // 读取并清除一次性提示消息
    private String popFlash(HttpSession session) {
        Object value = session.getAttribute(FLASH_MSG_KEY);
        if (value == null) {
            return null;
        }
        session.removeAttribute(FLASH_MSG_KEY);
        return String.valueOf(value);
    }

    // 统一标准化订单明细封面路径，兼容历史绝对路径与旧相对路径
    private void normalizeOrderItemCovers(List<OrderItem> orderItems, HttpServletRequest request) {
        if (orderItems == null) {
            return;
        }
        for (OrderItem item : orderItems) {
            if (item == null) {
                continue;
            }
            item.setAnimeCover(normalizeCoverForDisplay(item.getAnimeCover(), request));
        }
    }

    // 将数据库中的 animeCover 转换为浏览器可访问地址
    private String normalizeCoverForDisplay(String rawCover, HttpServletRequest request) {
        if (rawCover == null || rawCover.trim().isEmpty()) {
            return "https://dummyimage.com/240x320/e8edf7/5b6a7e&text=Anime";
        }
        String clean = rawCover.trim().replace("\\", "/");
        while ((clean.startsWith("\"") && clean.endsWith("\"")) || (clean.startsWith("'") && clean.endsWith("'"))) {
            clean = clean.substring(1, clean.length() - 1).trim();
        }
        if (clean.startsWith("http://") || clean.startsWith("https://") || clean.startsWith("data:")) {
            return clean;
        }

        String contextPath = request.getContextPath();
        if (!contextPath.isEmpty() && clean.startsWith(contextPath + "/")) {
            return clean;
        }

        if (clean.contains(":/") || clean.startsWith("/")) {
            int idx = clean.lastIndexOf('/');
            String fileName = idx >= 0 ? clean.substring(idx + 1) : clean;
            clean = "/picture/" + fileName;
        } else if (clean.startsWith("picture/")) {
            clean = "/" + clean;
        } else if (!clean.startsWith("/picture/")) {
            clean = "/picture/" + clean;
        }
        return contextPath + clean;
    }
}