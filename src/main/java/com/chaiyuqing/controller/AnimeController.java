package com.chaiyuqing.controller;

import com.chaiyuqing.pojo.Anime;
import com.chaiyuqing.pojo.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import com.chaiyuqing.service.AnimeService;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Controller
@RequestMapping("/anime")
public class AnimeController {

    @Autowired
    private AnimeService animeService;

    // 统一处理日期参数绑定格式，避免字符串转Date报错
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        binder.registerCustomEditor(Date.class, new CustomDateEditor(format, true));
    }

    // 查询所有动漫
    @RequestMapping("/allAnime")
    public String getAllAnimes(
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model,
            HttpSession session,
            HttpServletRequest request
    ){
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        String normalizedKeyword = keyword == null ? null : keyword.trim();
        if (normalizedKeyword != null && normalizedKeyword.isEmpty()) {
            normalizedKeyword = null;
        }
        List<Anime> animes = animeService.queryAnimeList(normalizedKeyword);
        normalizeAnimeCovers(animes, request);
        model.addAttribute("animes", animes);
        model.addAttribute("keyword", normalizedKeyword == null ? "" : normalizedKeyword);
        model.addAttribute("activeMenu", "home");
        return "allAnime";
    }

    // 跳转到添加页面
    @RequestMapping("/toAddAnime")
    public String toAddAnime(HttpSession session, Model model){
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        model.addAttribute("activeMenu", "addAnime");
        return "addAnime";
    }

    // 处理添加请求
    @RequestMapping("/addAnime")
    public String addAnime(
            Anime anime,
            @RequestParam("coverFile") MultipartFile coverFile,
            HttpSession session,
            HttpServletRequest request,
            Model model
    ){
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }

        String savedCoverPath = saveUploadedCover(coverFile, request);
        if (savedCoverPath == null) {
            model.addAttribute("msg", "请上传有效的图片文件（jpg/png/jpeg/webp/gif）");
            model.addAttribute("activeMenu", "addAnime");
            return "addAnime";
        }
        anime.setCoverImg(savedCoverPath);

        int result = animeService.addAnime(anime);
        if (result > 0) {
            return "redirect:/anime/allAnime";
        } else {
            model.addAttribute("msg", "新增失败，请重试");
            model.addAttribute("activeMenu", "addAnime");
            return "addAnime";
        }
    }

    // 删除动漫
    @RequestMapping("/deleteAnime/{id}")
    public String deleteAnime(@PathVariable("id") int id){
        int result = animeService.deleteAnime(id);
        if (result > 0) {
            return "redirect:/anime/allAnime";
        } else {
            return "deleteAnime";
        }
    }

    // 根据ID查询动漫
    @RequestMapping("/getAnime/{id}")
    public String getAnime(@PathVariable("id") int id, Model model, HttpSession session, HttpServletRequest request){
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Anime anime = animeService.getAnime(id);
        normalizeAnimeCover(anime, request);
        model.addAttribute("anime", anime);
        model.addAttribute("activeMenu", "home");
        return "getAnime";
    }

    // 跳转到修改页面
    @RequestMapping("/toUpdateAnime/{id}")
    public String toUpdateAnime(@PathVariable("id") int id, Model model, HttpSession session, HttpServletRequest request){
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }
        Anime anime = animeService.getAnime(id);
        normalizeAnimeCover(anime, request);
        model.addAttribute("anime", anime);
        return "updateAnime";
    }

    // 处理修改请求
    @RequestMapping("/updateAnime")
    public String updateAnime(
            Anime anime,
            @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
            HttpSession session,
            HttpServletRequest request,
            Model model
    ){
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/toLogin";
        }

        if (coverFile != null && !coverFile.isEmpty()) {
            String savedCoverPath = saveUploadedCover(coverFile, request);
            if (savedCoverPath == null) {
                model.addAttribute("msg", "图片上传失败，请上传有效图片");
                normalizeAnimeCover(anime, request);
                model.addAttribute("anime", anime);
                return "updateAnime";
            }
            anime.setCoverImg(savedCoverPath);
        } else {
            anime.setCoverImg(normalizeCoverForStorage(anime.getCoverImg(), request));
        }

        int result = animeService.updateAnime(anime);
        if (result > 0) {
            return "redirect:/anime/allAnime";
        } else {
            model.addAttribute("msg", "修改失败，请重试");
            normalizeAnimeCover(anime, request);
            model.addAttribute("anime", anime);
            return "updateAnime";
        }
    }

    // 批量规范化动漫封面展示路径
    private void normalizeAnimeCovers(List<Anime> animes, HttpServletRequest request) {
        if (animes == null) {
            return;
        }
        for (Anime anime : animes) {
            normalizeAnimeCover(anime, request);
        }
    }

    // 规范化单个动漫封面展示路径
    private void normalizeAnimeCover(Anime anime, HttpServletRequest request) {
        if (anime == null) {
            return;
        }
        anime.setCoverImg(normalizeCoverForDisplay(anime.getCoverImg(), request));
    }

    // 将数据库中的封面路径转换成页面可直接访问的地址
    private String normalizeCoverForDisplay(String rawCover, HttpServletRequest request) {
        String normalized = normalizeCoverForStorage(rawCover, request);
        if (normalized == null || normalized.isEmpty()) {
            return "https://dummyimage.com/360x480/e8edf7/5b6a7e&text=Anime";
        }
        if (normalized.startsWith("http://") || normalized.startsWith("https://") || normalized.startsWith("data:")) {
            return normalized;
        }
        if (normalized.startsWith(request.getContextPath() + "/")) {
            return normalized;
        }
        if (normalized.startsWith("/")) {
            return request.getContextPath() + normalized;
        }
        return request.getContextPath() + "/" + normalized;
    }

    // 将各种历史封面路径归一化为可持久化存储格式
    private String normalizeCoverForStorage(String rawCover, HttpServletRequest request) {
        String clean = sanitizePath(rawCover);
        if (clean == null || clean.isEmpty()) {
            return "";
        }
        String contextPath = request.getContextPath();
        if (clean.startsWith("http://") || clean.startsWith("https://") || clean.startsWith("data:")) {
            return clean;
        }
        if (!contextPath.isEmpty() && clean.startsWith(contextPath + "/")) {
            clean = clean.substring(contextPath.length());
        }
        if (clean.startsWith("/picture/")) {
            return clean;
        }
        if (isAbsoluteFilePath(clean)) {
            String copied = copyAbsolutePathToPicture(clean, request);
            if (copied != null) {
                return copied;
            }
            String fileName = extractFileName(clean);
            return fileName == null ? "" : "/picture/" + fileName;
        }
        if (clean.startsWith("picture/")) {
            return "/" + clean;
        }
        if (clean.contains("/")) {
            String fileName = extractFileName(clean);
            return fileName == null ? "" : "/picture/" + fileName;
        }
        return "/picture/" + clean;
    }

    // 兼容历史绝对路径：如果源文件存在则拷贝到当前项目 picture 目录
    private String copyAbsolutePathToPicture(String absolutePath, HttpServletRequest request) {
        try {
            Path source = Paths.get(absolutePath);
            if (!Files.exists(source)) {
                return null;
            }
            String fileName = source.getFileName().toString();
            String pictureRealPath = request.getServletContext().getRealPath("/picture");
            if (pictureRealPath == null) {
                return null;
            }
            Path pictureDir = Paths.get(pictureRealPath);
            Files.createDirectories(pictureDir);
            Path target = pictureDir.resolve(fileName);
            if (!Files.exists(target)) {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/picture/" + fileName;
        } catch (Exception e) {
            return null;
        }
    }

    // 保存上传封面文件并返回数据库可保存的相对路径
    private String saveUploadedCover(MultipartFile coverFile, HttpServletRequest request) {
        if (coverFile == null || coverFile.isEmpty()) {
            return null;
        }
        String originalName = coverFile.getOriginalFilename();
        if (originalName == null || originalName.trim().isEmpty()) {
            return null;
        }
        String lowerName = originalName.toLowerCase(Locale.ROOT);
        if (!(lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png") || lowerName.endsWith(".webp") || lowerName.endsWith(".gif"))) {
            return null;
        }
        String ext = lowerName.substring(lowerName.lastIndexOf('.'));
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        String pictureRealPath = request.getServletContext().getRealPath("/picture");
        if (pictureRealPath == null) {
            return null;
        }
        try {
            Path pictureDir = Paths.get(pictureRealPath);
            Files.createDirectories(pictureDir);
            Path target = pictureDir.resolve(fileName);
            coverFile.transferTo(target.toFile());
            return "/picture/" + fileName;
        } catch (IOException e) {
            return null;
        }
    }

    // 去除路径两端引号并统一目录分隔符
    private String sanitizePath(String path) {
        if (path == null) {
            return null;
        }
        String clean = path.trim();
        while ((clean.startsWith("\"") && clean.endsWith("\"")) || (clean.startsWith("'") && clean.endsWith("'"))) {
            clean = clean.substring(1, clean.length() - 1).trim();
        }
        return clean.replace("\\", "/");
    }

    // 判断是否为绝对文件路径
    private boolean isAbsoluteFilePath(String path) {
        return path.matches("^[a-zA-Z]:/.*") || path.startsWith("/");
    }

    // 从路径中提取文件名
    private String extractFileName(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        int idx = path.lastIndexOf('/');
        if (idx < 0 || idx == path.length() - 1) {
            return path;
        }
        return path.substring(idx + 1);
    }
}