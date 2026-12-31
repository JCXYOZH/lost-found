package com.lzh;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class UiDesignContractTest {
    private static final Path WEBAPP = Paths.get("src/main/webapp");
    private static final Path WEB = WEBAPP.resolve("WEB-INF");

    @Test
    void allReferencedLocalIconsExistAndTagAttributesAreValid() throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Set<String> symbols = new HashSet<>();
        try (InputStream in = Files.newInputStream(WEBAPP.resolve("static/icons/sprite.svg"))) {
            Document doc = dbf.newDocumentBuilder().parse(in);
            NodeList list = doc.getElementsByTagName("symbol");
            for (int i = 0; i < list.getLength(); i++) {
                symbols.add(((Element) list.item(i)).getAttribute("id"));
            }
        }
        assertTrue(symbols.size() >= 40, "本地图标 sprite 应包含完整设计系统图标集");
        assertTrue(Files.isRegularFile(WEBAPP.resolve("static/illustrations/campus-hero.svg")));

        Pattern iconTag = Pattern.compile("<ui:icon\\b[^>]*\\bname=\"([^\"]+)\"");
        Pattern invalidClassAttr = Pattern.compile("<ui:icon\\b[^>]*\\sclass=\"");
        for (Path file : templateFiles()) {
            String text = read(file);
            assertFalse(invalidClassAttr.matcher(text).find(), file + " 的 ui:icon 应使用 cssClass 属性");
            String withoutIconTags = text.replaceAll("<ui:icon\\b[^>]*>", "");
            assertFalse(withoutIconTags.contains("cssClass=\""), file + " 存在游离的 icon 属性文本");
            Matcher m = iconTag.matcher(text);
            while (m.find()) {
                String name = m.group(1);
                if (!name.contains("$")) assertTrue(symbols.contains("icon-" + name), file + " 引用了不存在的图标: " + name);
            }
        }
    }

    @Test
    void templatesKeepCspCsrfSingleMainAndLegacyLayoutContracts() throws Exception {
        Pattern inlineScript = Pattern.compile("<script\\b([^>]*)>", Pattern.CASE_INSENSITIVE);
        Pattern eventAttr = Pattern.compile("\\s+on[a-z]+\\s*=", Pattern.CASE_INSENSITIVE);
        Pattern postForm = Pattern.compile("<form\\b[^>]*\\bmethod\\s*=\\s*\"post\"[^>]*>([\\s\\S]*?)</form>", Pattern.CASE_INSENSITIVE);
        Pattern mainTag = Pattern.compile("<main\\b", Pattern.CASE_INSENSITIVE);

        for (Path file : templateFiles()) {
            String text = read(file);
            assertFalse(eventAttr.matcher(text).find(), file + " 不应包含内联事件属性");
            Matcher scripts = inlineScript.matcher(text);
            while (scripts.find()) {
                assertTrue(scripts.group(1).contains("src="), file + " 在 CSP script-src self 下不得使用内联脚本");
            }
            Matcher posts = postForm.matcher(text);
            while (posts.find()) {
                assertTrue(posts.group(1).contains("name=\"_csrf\""), file + " 的 POST 表单必须携带 CSRF 隐藏字段");
            }
            Matcher loops = Pattern.compile("<c:forEach\\b[^>]*>([\\s\\S]*?)</c:forEach>").matcher(text);
            while (loops.find()) {
                String body = loops.group(1);
                int opens = body.split("<div\\b", -1).length - 1;
                int closes = body.split("</div>", -1).length - 1;
                assertEquals(opens, closes, file + " 的 c:forEach 循环体内 div 标签必须在单次迭代内闭合");
            }
            if (file.toString().endsWith(".jsp")) {
                int count = 0;
                Matcher m = mainTag.matcher(text);
                while (m.find()) count++;
                assertEquals(1, count, file + " 必须且只能包含一个 main");
            }
        }

        String header = read(WEB.resolve("jsp/common/header.jspf"));
        assertTrue(header.contains("javax.servlet.forward.request_uri"), "后台导航仍须优先读取 forward request URI");
        assertTrue(header.contains("class=\"nav-link\" href=\"${ctx}/admin/review\""), "后台审核链接须兼容既有渲染断言");

        String css = read(WEBAPP.resolve("static/css/app.css"));
        assertFalse(css.contains("-webkit-datetime-edit"));
        assertTrue(css.contains(".datetime-field:not(.has-value) input[type=\"datetime-local\"]:not(:focus) { color: transparent; }"));
    }

    @Test
    void keyFormsMarkRequiredFieldsVisually() throws Exception {
        List<String> files = new ArrayList<>();
        files.add("jsp/user/login.jsp");
        files.add("jsp/user/register.jsp");
        files.add("jsp/admin/login.jsp");
        files.add("jsp/user/profile.jsp");
        files.add("jsp/user/password.jsp");
        for (String rel : files) {
            String text = read(WEB.resolve(rel));
            Matcher m = Pattern.compile("<input\\b[^>]*\\brequired\\b[^>]*>", Pattern.CASE_INSENSITIVE).matcher(text);
            int requiredInputs = 0;
            while (m.find()) requiredInputs++;
            int markers = text.split("class=\"req\"", -1).length - 1;
            assertTrue(markers >= requiredInputs, rel + " 必填输入必须带有可见必填标识");
        }
    }


    @Test
    void coverThumbnailsAndEditImageDisplayUseAuthorizedReadPaths() throws Exception {
        String itemDao = read(Paths.get("src/main/java/com/lzh/dao/ItemDao.java"));
        String favoriteDao = read(Paths.get("src/main/java/com/lzh/dao/FavoriteDao.java"));
        assertEquals(3, itemDao.split("\\(SELECT im\\.id FROM item_image", -1).length - 1);
        assertEquals(1, favoriteDao.split("\\(SELECT im\\.id FROM item_image", -1).length - 1);
        assertFalse(itemDao.contains("(SELECT im.relative_path FROM item_image"));
        assertFalse(favoriteDao.contains("(SELECT im.relative_path FROM item_image"));

        String cardTag = read(WEB.resolve("tags/item-card.tag"));
        assertTrue(cardTag.contains("/media/${item.coverImage}"), "卡片封面必须经 MediaServlet 鉴权读取");
        assertTrue(cardTag.contains("loading=\"lazy\""), "卡片封面应懒加载");

        String itemServlet = read(Paths.get("src/main/java/com/lzh/servlet/ItemServlet.java"));
        assertTrue(itemServlet.contains("req.setAttribute(\"editImages\""), "编辑页必须接收已有图片数据");
        assertTrue(read(WEB.resolve("jsp/item/publish.jsp")).contains("editImages"));
    }


    @Test
    void personalPagesUseSharedNavigationAndSemanticStatusTags() throws Exception {
        String[] files = {"user/personal.jsp", "user/profile.jsp", "user/password.jsp", "user/my-posts.jsp", "user/claims.jsp", "user/comments.jsp"};
        for (String rel : files) {
            String text = read(WEB.resolve("jsp/" + rel));
            assertTrue(text.contains("<ui:personal-nav"), rel + " 应使用共享个人导航");
        }
        String posts = read(WEB.resolve("jsp/user/my-posts.jsp"));
        assertFalse(posts.contains("<c:out value=\"${it.status}\"/>"), "已驳回状态下方不应重复输出英文 status");
        assertTrue(posts.contains("<ui:status kind=\"item\""), "我的发布应使用统一中文状态徽标");
        assertTrue(read(WEB.resolve("tags/status.tag")).contains("<c:when test=\"${value eq 'closed'}\">"), "item closed 状态必须显式映射为已关闭");
    }


    @Test
    void adminPhaseFourKeepsWorkbenchGuardsAndSemanticStatus() throws Exception {
        String home = read(WEB.resolve("jsp/admin/home.jsp"));
        assertFalse(home.contains("处理待审核"));
        assertEquals(4, home.split("class=\"card stat-card", -1).length - 1);
        assertEquals(7, home.split("class=\"admin-hub-card\"", -1).length - 1);
        assertTrue(home.contains("href=\"${ctx}/admin/notices\""));
        String[] pages = {"review.jsp", "items.jsp", "claims.jsp", "matches.jsp", "ai-suggestions.jsp"};
        for (String p : pages) assertTrue(read(WEB.resolve("jsp/admin/" + p)).contains("<ui:status"), p + " 应使用统一中文状态组件");
    }


    @Test
    void adminPhaseFivePreservesExternalFormLinksAndChartHooks() throws Exception {
        String cats = read(WEB.resolve("jsp/admin/categories.jsp"));
        String locs = read(WEB.resolve("jsp/admin/locations.jsp"));
        assertTrue(cats.contains("form=\"catForm${cat.id}\""));
        assertTrue(cats.contains("id=\"catForm${cat.id}\""));
        assertTrue(locs.contains("form=\"locForm${loc.id}\""));
        assertTrue(locs.contains("id=\"locForm${loc.id}\""));
        assertTrue(read(WEB.resolve("jsp/admin/reports.jsp")).contains("id=\"remove${r.id}\""));
        String stats = read(WEB.resolve("jsp/admin/statistics.jsp"));
        for (String id : new String[]{"statisticsRoot", "locationChart", "categoryChart", "typeChart", "statusChart", "completionChart", "trendChart"}) {
            assertTrue(stats.contains("id=\"" + id + "\""), "统计页缺少容器 " + id);
        }
        String statsJs = read(WEBAPP.resolve("static/js/statistics.js"));
        assertTrue(statsJs.contains("/admin/statistics?range="));
        assertTrue(statsJs.contains("root.dataset.loaded"));
    }


    @Test
    void staticAssetsAreCacheBustedAndSvgIconsHaveIntrinsicFallback() throws Exception {
        String sprite = read(WEBAPP.resolve("static/icons/sprite.svg"));
        assertTrue(sprite.contains("style=\"display:none\""), "内联 sprite 根节点必须内联 display:none，不能仅依赖外部 CSS");
        String iconTag = read(WEB.resolve("tags/icon.tag"));
        assertTrue(iconTag.contains("width=\"20\" height=\"20\"") && iconTag.contains("viewBox=\"0 0 24 24\""), "图标 svg 必须带兜底宽高与 viewBox，CSS 缺失时不撑爆页面");
        assertTrue(read(WEB.resolve("jsp/common/header.jspf")).contains("/static/css/app.css?v="));
        assertTrue(read(WEB.resolve("jsp/common/footer.jspf")).contains("/static/js/app.js?v="));
        String adminLogin = read(WEB.resolve("jsp/admin/login.jsp"));
        assertTrue(adminLogin.contains("/static/css/app.css?v=") && adminLogin.contains("/static/js/app.js?v="));
        assertTrue(read(WEB.resolve("jsp/admin/statistics.jsp")).contains("/static/js/statistics.js?v="));
    }


    @Test
    void formEnhancementWizardAndAssetsPreserveContracts() throws Exception {
        String reg = read(WEB.resolve("jsp/user/register.jsp"));
        assertTrue(reg.contains("data-step-panel=\"1\"") && reg.contains("data-step-panel=\"2\""), "注册页应包含两个分步面板");
        assertTrue(reg.indexOf("</form>") < reg.indexOf("data-wizard-next"), "分步导航按钮必须在 form 之外，避免进入 form.elements");
        assertTrue(read(WEB.resolve("jsp/common/footer.jspf")).contains("/static/js/form-enhance.js?v="));
        assertTrue(read(WEB.resolve("jsp/admin/login.jsp")).contains("/static/js/form-enhance.js?v="));
        String enh = read(WEBAPP.resolve("static/js/form-enhance.js"));
        assertTrue(enh.contains("stopImmediatePropagation") && enh.contains("btn-loading"), "增强脚本需拦截分步与无效提交并维护加载态");
        String css = read(WEBAPP.resolve("static/css/app.css"));
        assertTrue(css.contains(".form-error-summary") && css.contains("prefers-reduced-motion: reduce"), "样式需覆盖持久错误条与减少动效");
    }


    @Test void everyMainLandmarkIsReachableBySkipLinkAndContrastTokensDefined() throws Exception {
        for (Path file : templateFiles()) {
            if (!file.toString().endsWith(".jsp")) continue;
            String text = read(file);
            assertTrue(text.contains("<main id=\"mainContent\" tabindex=\"-1\""), file + " 的 main 必须提供 skip-link 目标 id 与 tabindex=-1");
        }
        String css = read(WEBAPP.resolve("static/css/app.css"));
        String searchJsp = read(WEB.resolve("jsp/item/search.jsp"));
        assertTrue(searchJsp.contains("value=\"${searchPath}\"") && searchJsp.contains("<jsp:useBean id=\"search\""), "search.jsp 的 c:url 应使用 EL 变量避免 IDEA 误判文件路径，并声明 search 类型");
        assertTrue(css.contains("--bs-btn-color: #8a5a00") && css.contains("--bs-btn-color: #0f6572") && css.contains("main[tabindex=\"-1\"]:focus"), "低对比度按钮与焦点样式必须收口");
    }

    private List<Path> templateFiles() throws Exception {
        try (Stream<Path> stream = Files.walk(WEB)) {
            return stream.filter(Files::isRegularFile).filter(p -> {
                String n = p.toString();
                return n.endsWith(".jsp") || n.endsWith(".jspf") || n.endsWith(".tag");
            }).sorted().collect(Collectors.toList());
        }
    }

    private String read(Path p) throws Exception {
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }
}
