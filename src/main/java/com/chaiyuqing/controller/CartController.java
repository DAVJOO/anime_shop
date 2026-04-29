package com.chaiyuqing.controller;

import com.chaiyuqing.pojo.Anime;
import com.chaiyuqing.pojo.CartItem;
import com.chaiyuqing.pojo.Order;
import com.chaiyuqing.pojo.OrderItem;
import com.chaiyuqing.pojo.User;
import com.chaiyuqing.service.AnimeService;
import com.chaiyuqing.service.OrderItemService;
import com.chaiyuqing.service.OrderService;
import com.chaiyuqing.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Controller
@RequestMapping("/cart")
public class CartController {

    private static final String CART_KEY = "cartItems";
    private static final String FLASH_MSG_KEY = "flashMsg";

    @Autowired
    private AnimeService animeService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private UserService userService;

    // 购物车首页：展示购物车条目、总价和提示消息
    @RequestMapping("/index")
    public String cartIndex(HttpSession session, Model model, HttpServletRequest request) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Map<Integer, CartItem> cartItems = getCart(session);
        normalizeCartItemCovers(cartItems, request);
        model.addAttribute("cartItems", cartItems.values());
        model.addAttribute("totalAmount", calculateTotal(cartItems));
        model.addAttribute("activeMenu", "cart");
        model.addAttribute("msg", popFlash(session));
        return "cart";
    }

    // 加入购物车：合并数量并限制不超过库存
    @RequestMapping("/add/{animeId}")
    public String addCart(
            @PathVariable("animeId") Integer animeId,
            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
            HttpSession session
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Anime anime =
                animeService.getAnime(animeId);
        if (anime == null) {
            return "redirect:/anime/allAnime";
        }
        // 库存为0时不允许加购
        if (anime.getStock() == null || anime.getStock() <= 0) {
            pushFlash(session, "该动漫已售罄，暂不可加入购物车");
            return "redirect:/anime/getAnime/" + animeId;
        }

        Map<Integer, CartItem> cartItems = getCart(session);
        CartItem item = cartItems.get(animeId);
        int safeQuantity = quantity == null || quantity < 1 ? 1 : quantity;
        int maxStock = anime.getStock() == null ? Integer.MAX_VALUE : anime.getStock();
        if (item == null) {
            cartItems.put(animeId, new CartItem(anime, Math.min(safeQuantity, maxStock)));
        } else {
            int merged = item.getQuantity() + safeQuantity;
            item.setQuantity(Math.min(merged, maxStock));
        }
        session.setAttribute(CART_KEY, cartItems);
        pushFlash(session, "已加入购物车");
        return "redirect:/cart/index";
    }

    // 更新购物车商品数量，数量<=0时移除该条目
    @RequestMapping("/update")
    public String updateCart(
            @RequestParam("animeId") Integer animeId,
            @RequestParam("quantity") Integer quantity,
            HttpSession session
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Map<Integer, CartItem> cartItems = getCart(session);
        CartItem item = cartItems.get(animeId);
        if (item != null) {
            int safeQuantity = quantity == null ? 1 : quantity;
            if (safeQuantity <= 0) {
                cartItems.remove(animeId);
            } else {
                Anime latestAnime = animeService.getAnime(animeId);
                if (latestAnime == null || latestAnime.getStock() == null || latestAnime.getStock() <= 0) {
                    cartItems.remove(animeId);
                    pushFlash(session, "该动漫已售罄，已从购物车移除");
                } else {
                    item.setAnime(latestAnime);
                    int maxStock = latestAnime.getStock();
                    item.setQuantity(Math.min(safeQuantity, maxStock));
                }
            }
            session.setAttribute(CART_KEY, cartItems);
        }
        return "redirect:/cart/index";
    }

    // 从购物车移除指定动漫
    @RequestMapping("/remove/{animeId}")
    public String removeItem(@PathVariable("animeId") Integer animeId, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Map<Integer, CartItem> cartItems = getCart(session);
        cartItems.remove(animeId);
        session.setAttribute(CART_KEY, cartItems);
        return "redirect:/cart/index";
    }

    // 从购物车进入订单确认页
    @RequestMapping("/toConfirm")
    public String toConfirm(HttpSession session, Model model, HttpServletRequest request) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Map<Integer, CartItem> cartItems = getCart(session);
        normalizeCartItemCovers(cartItems, request);
        if (cartItems.isEmpty()) {
            pushFlash(session, "购物车为空");
            return "redirect:/cart/index";
        }
        List<String> addressList = userService.getDeliveryAddressList(loginUser);
        model.addAttribute("confirmItems", cartItems.values());
        model.addAttribute("totalAmount", calculateTotal(cartItems));
        model.addAttribute("today", LocalDate.now().toString());
        model.addAttribute("addressList", addressList);
        model.addAttribute("defaultAddress", addressList.isEmpty() ? "" : addressList.get(0));
        model.addAttribute("mode", "cart");
        model.addAttribute("activeMenu", "cart");
        return "orderConfirm";
    }

    // 直接购买：不入购物车，构造单条确认项进入确认页
    @RequestMapping("/toConfirmDirect/{animeId}")
    public String toConfirmDirect(
            @PathVariable("animeId") Integer animeId,
            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
            HttpSession session,
            Model model,
            HttpServletRequest request
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Anime anime = animeService.getAnime(animeId);
        if (anime == null) {
            return "redirect:/anime/allAnime";
        }
        // 直接购买也要做同样的库存拦截，避免绕过购物车入口
        if (anime.getStock() == null || anime.getStock() <= 0) {
            pushFlash(session, "该动漫已售罄，暂不可直接购买");
            return "redirect:/anime/getAnime/" + animeId;
        }
        int safeQuantity = quantity == null || quantity < 1 ? 1 : quantity;
        int maxStock = anime.getStock() == null ? Integer.MAX_VALUE : anime.getStock();
        CartItem item = new CartItem(anime, Math.min(safeQuantity, maxStock));
        normalizeCover(item.getAnime(), request);
        List<String> addressList = userService.getDeliveryAddressList(loginUser);
        session.setAttribute("directBuyItem", item);
        model.addAttribute("confirmItems", java.util.Collections.singletonList(item));
        model.addAttribute("totalAmount", item.getSubtotal());
        model.addAttribute("today", LocalDate.now().toString());
        model.addAttribute("addressList", addressList);
        model.addAttribute("defaultAddress", addressList.isEmpty() ? "" : addressList.get(0));
        model.addAttribute("mode", "direct");
        model.addAttribute("activeMenu", "home");
        return "orderConfirm";
    }

    // 提交订单：校验库存 -> 扣减库存 -> 创建订单主表和明细 -> 失败时回补库存
    @RequestMapping("/submitOrder")
    public String submitOrder(
            @RequestParam("mode") String mode,
            @RequestParam("actionType") String actionType,
            @RequestParam("customerName") String customerName,
            @RequestParam("customerPhone") String customerPhone,
            @RequestParam(value = "orderDate", required = false) String orderDate,
            @RequestParam(value = "paymentMethod", required = false) String paymentMethod,
            @RequestParam(value = "deliveryAddress", required = false) String deliveryAddress,
            @RequestParam(value = "notes", required = false) String notes,
            HttpSession session
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        // checkoutItems 是最终参与扣库存和生成订单明细的统一集合
        List<CartItem> checkoutItems = new ArrayList<>();
        if ("direct".equals(mode)) {
            CartItem direct = (CartItem) session.getAttribute("directBuyItem");
            if (direct == null) {
                return "redirect:/anime/allAnime";
            }
            Anime latest = animeService.getAnime(direct.getAnime().getId());
            if (latest == null || latest.getStock() == null || latest.getStock() <= 0) {
                pushFlash(session, "该动漫已售罄，无法下单");
                return "redirect:/anime/getAnime/" + direct.getAnime().getId();
            }
            int finalQuantity = Math.min(direct.getQuantity(), latest.getStock());
            if (finalQuantity <= 0) {
                pushFlash(session, "该动漫已售罄，无法下单");
                return "redirect:/anime/getAnime/" + direct.getAnime().getId();
            }
            direct.setAnime(latest);
            direct.setQuantity(finalQuantity);
            checkoutItems.add(direct);
            totalAmount = direct.getSubtotal();
        } else {
            Map<Integer, CartItem> cartItems = getCart(session);
            if (cartItems.isEmpty()) {
                pushFlash(session, "购物车为空");
                return "redirect:/cart/index";
            }
            for (CartItem item : cartItems.values()) {
                Anime latest = animeService.getAnime(item.getAnime().getId());
                if (latest == null) {
                    pushFlash(session, "部分商品不存在，请重新选择");
                    return "redirect:/cart/index";
                }
                if (latest.getStock() == null || latest.getStock() <= 0) {
                    pushFlash(session, "商品《" + latest.getTitle() + "》已售罄，请调整购物车");
                    return "redirect:/cart/index";
                }
                if (item.getQuantity() > latest.getStock()) {
                    pushFlash(session, "商品《" + latest.getTitle() + "》库存不足，当前最多可购买 " + latest.getStock() + " 件");
                    return "redirect:/cart/index";
                }
                item.setAnime(latest);
                checkoutItems.add(item);
            }
            totalAmount = calculateTotal(cartItems);
        }

        // 先扣库存，再落订单：如果中途失败，可以根据 deductedItems 做回滚
        List<CartItem> deductedItems = new ArrayList<>();
        for (CartItem item : checkoutItems) {
            boolean deducted = animeService.decreaseStockIfEnough(item.getAnime().getId(), item.getQuantity());
            if (!deducted) {
                rollbackStock(deductedItems);
                pushFlash(session, "库存发生变化，请重新下单");
                return "redirect:/cart/index";
            }
            deductedItems.add(item);
        }

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomerName(customerName == null || customerName.trim().isEmpty() ? loginUser.getUsername() : customerName.trim());
        order.setCustomerPhone(customerPhone);
        order.setOrderDate(parseDate(orderDate));
        order.setTotalAmount(totalAmount);
        order.setPaymentMethod(paymentMethod);
        order.setDeliveryAddress(deliveryAddress);
        order.setNotes(notes);
        if ("payNow".equals(actionType)) {
            order.setStatus("进行中");
        } else {
            order.setStatus("待处理");
        }

        int result = orderService.addOrder(order);
        if (result > 0) {
            Order savedOrder = orderService.getOrderByOrderNumber(order.getOrderNumber());
            if (savedOrder != null && savedOrder.getOrderId() != null) {
                for (CartItem item : checkoutItems) {
                    saveOrderItem(savedOrder.getOrderId(), item);
                }
            }
            if ("direct".equals(mode)) {
                session.removeAttribute("directBuyItem");
            } else {
                session.removeAttribute(CART_KEY);
            }
            pushFlash(session, "订单提交成功");
            return "redirect:/order/profile";
        }
        rollbackStock(deductedItems);
        pushFlash(session, "订单提交失败");
        return "redirect:/order/profile";
    }

    // 写入一次性提示消息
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

    @SuppressWarnings("unchecked")
    // 获取Session购物车；不存在时创建一个新的有序Map
    private Map<Integer, CartItem> getCart(HttpSession session) {
        Object cartObj = session.getAttribute(CART_KEY);
        if (cartObj instanceof Map) {
            return (Map<Integer, CartItem>) cartObj;
        }
        Map<Integer, CartItem> cart = new LinkedHashMap<>();
        session.setAttribute(CART_KEY, cart);
        return cart;
    }

    // 计算购物车总价
    private BigDecimal calculateTotal(Map<Integer, CartItem> cartItems) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems.values()) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    // 生成订单编号：时间戳 + 四位随机数
    private String generateOrderNumber() {
        return "ORD" + System.currentTimeMillis() + (1000 + new Random().nextInt(9000));
    }

    // 解析订单日期字符串，失败则使用当前时间
    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return new Date();
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            return dateFormat.parse(dateStr);
        } catch (ParseException e) {
            return new Date();
        }
    }

    // 批量规范化购物车中封面展示路径
    private void normalizeCartItemCovers(Map<Integer, CartItem> cartItems, HttpServletRequest request) {
        if (cartItems == null) {
            return;
        }
        for (CartItem item : cartItems.values()) {
            if (item != null && item.getAnime() != null) {
                normalizeCover(item.getAnime(), request);
            }
        }
    }

    // 规范化单个动漫封面展示路径
    private void normalizeCover(Anime anime, HttpServletRequest request) {
        String raw = anime.getCoverImg();
        if (raw == null || raw.trim().isEmpty()) {
            anime.setCoverImg("https://dummyimage.com/240x320/e8edf7/5b6a7e&text=Anime");
            return;
        }
        String clean = raw.trim().replace("\\", "/");
        while ((clean.startsWith("\"") && clean.endsWith("\"")) || (clean.startsWith("'") && clean.endsWith("'"))) {
            clean = clean.substring(1, clean.length() - 1).trim();
        }
        if (clean.startsWith("http://") || clean.startsWith("https://") || clean.startsWith("data:")) {
            anime.setCoverImg(clean);
            return;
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
        if (clean.startsWith(request.getContextPath() + "/")) {
            anime.setCoverImg(clean);
            return;
        }
        anime.setCoverImg(request.getContextPath() + clean);
    }

    // 持久化订单明细到 order_item 表
    private void saveOrderItem(Integer orderId, CartItem item) {
        if (orderId == null || item == null || item.getAnime() == null) {
            return;
        }
        Anime anime = item.getAnime();
        OrderItem orderItem = new OrderItem();
        orderItem.setOrderId(orderId);
        orderItem.setAnimeId(anime.getId());
        orderItem.setAnimeTitle(anime.getTitle());
        orderItem.setAnimePrice(anime.getPrice());
        orderItem.setQuantity(item.getQuantity());
        orderItem.setSubtotal(item.getSubtotal());
        orderItem.setAnimeCover(anime.getCoverImg());
        orderItemService.addOrderItem(orderItem);
    }

    // 回滚已扣减库存（下单流程失败时补偿）
    private void rollbackStock(List<CartItem> deductedItems) {
        if (deductedItems == null || deductedItems.isEmpty()) {
            return;
        }
        // 简单补偿：把已扣减过的库存逐条加回去，避免订单失败后库存丢失
        for (CartItem item : deductedItems) {
            if (item != null && item.getAnime() != null && item.getQuantity() != null && item.getQuantity() > 0) {
                animeService.increaseStock(item.getAnime().getId(), item.getQuantity());
            }
        }
    }
}
