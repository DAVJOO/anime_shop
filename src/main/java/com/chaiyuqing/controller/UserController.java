package com.chaiyuqing.controller;

import com.chaiyuqing.pojo.User;
import com.chaiyuqing.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/user")
public class UserController {

    private static final String FLASH_MSG_KEY = "flashMsg";

    @Autowired
    private UserService userService;

    // 跳转到注册页
    @GetMapping("/toRegister")
    public String toRegister() {
        return "register";
    }

    // 注册提交
    @PostMapping("/register")
    public String register(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam(value = "tel", required = false) String tel,
            @RequestParam(value = "email", required = false) String email,
            Model model
    ) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setTel(tel);
        user.setEmail(email);

        boolean success = userService.register(user);
        if (success) {
            return "redirect:/user/toLogin";
        } else {
            model.addAttribute("msg", "用户名已存在！");
            return "register";
        }
    }

    // 跳转到登录页
    @GetMapping("/toLogin")
    public String toLogin() {
        return "login";
    }

    // 登录提交
    @PostMapping("/login")
    public String login(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpSession session,
            Model model
    ) {
        User user = userService.login(username, password);
        if (user != null) {
            session.setAttribute("loginUser", user);
            return "redirect:/anime/allAnime";
        } else {
            model.addAttribute("msg", "用户名或密码错误！");
            return "login";
        }
    }

    // 退出登录
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/user/toLogin";
    }

    @PostMapping("/addAddress")
    // 新增地址：支持直接传 address，也支持省市区+详细地址拼接
    public String addAddress(
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "province", required = false) String province,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "district", required = false) String district,
            @RequestParam(value = "detailAddress", required = false) String detailAddress,
            HttpSession session
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        String normalizedAddress = buildAddress(address, province, city, district, detailAddress);
        boolean success = userService.addDeliveryAddress(loginUser.getId(), normalizedAddress);
        if (success) {
            User latest = userService.login(loginUser.getUsername(), loginUser.getPassword());
            session.setAttribute("loginUser", latest);
            session.setAttribute(FLASH_MSG_KEY, "地址添加成功");
        } else {
            session.setAttribute(FLASH_MSG_KEY, "地址添加失败");
        }
        return "redirect:/order/profile";
    }

    @PostMapping("/deleteAddress")
    // 删除地址：按地址列表索引删除
    public String deleteAddress(
            @RequestParam("index") Integer index,
            HttpSession session
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        boolean success = userService.deleteDeliveryAddress(loginUser.getId(), index);
        if (success) {
            User latest = userService.login(loginUser.getUsername(), loginUser.getPassword());
            session.setAttribute("loginUser", latest);
            session.setAttribute(FLASH_MSG_KEY, "地址删除成功");
        } else {
            session.setAttribute(FLASH_MSG_KEY, "地址删除失败");
        }
        return "redirect:/order/profile";
    }

    // 构建标准地址字符串，兼容两种提交方式
    private String buildAddress(String address, String province, String city, String district, String detailAddress) {
        if (address != null && !address.trim().isEmpty()) {
            return address.trim();
        }
        String p = province == null ? "" : province.trim();
        String c = city == null ? "" : city.trim();
        String d = district == null ? "" : district.trim();
        String detail = detailAddress == null ? "" : detailAddress.trim();
        String merged = String.join("-", p, c, d, detail)
                .replaceAll("(^-|-$)", "")
                .replaceAll("-{2,}", "-");
        return merged;
    }
}