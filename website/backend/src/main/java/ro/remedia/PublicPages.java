package ro.remedia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
class PublicPages {
    private static final List<String> PAGES = List.of("/","/despre-noi","/farmacii","/blog","/confidentialitate","/termeni");
    private static final Pattern SLUG = Pattern.compile("[a-z0-9-]{1,120}");
    private final BlogService blog;
    private final String baseUrl;

    PublicPages(BlogService blog,@Value("${remedia.site-url}") String baseUrl) {
        this.blog = blog;
        this.baseUrl = baseUrl.replaceFirst("/+$","");
    }

    @GetMapping({"/admin","/admin/","/blog","/blog/","/despre-noi","/despre-noi/","/farmacii","/farmacii/",
        "/confidentialitate","/confidentialitate/","/termeni","/termeni/"})
    String directory(jakarta.servlet.http.HttpServletRequest request) {
        return "forward:" + request.getRequestURI().replaceFirst("/$","") + "/index.html";
    }

    @GetMapping({"/blog/articol","/blog/articol/"})
    ResponseEntity<Void> legacyArticle(@RequestParam(required=false) String id) {
        if (id == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        return blog.published(null).stream().filter(article -> article.id().equals(id)).findFirst()
            .map(article -> ResponseEntity.status(301).location(java.net.URI.create("/blog/" + article.slug())).<Void>build())
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping({"/blog/{slug:[a-z0-9-]+}","/blog/{slug:[a-z0-9-]+}/"})
    ResponseEntity<String> article(@PathVariable String slug) throws IOException {
        if (!SLUG.matcher(slug).matches()) return ResponseEntity.notFound().build();
        ApiDtos.Article article;
        try { article = blog.publishedArticle(slug); }
        catch (ApiFailure unavailable) { return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .contentType(new MediaType("text","plain",StandardCharsets.UTF_8)).body("Articolul nu este disponibil."); }

        Document page;
        try (var stream = new ClassPathResource("static/blog/articol/index.html").getInputStream()) {
            page = Jsoup.parse(stream,StandardCharsets.UTF_8.name(),baseUrl);
        }
        page.outputSettings().prettyPrint(false);
        String articleUrl = baseUrl + "/blog/" + slug;
        page.title(article.title() + " | Farmacia Remedia");
        page.selectFirst("meta[name=description]").attr("content",article.excerpt());
        page.selectFirst("link[rel=canonical]").attr("href",articleUrl);
        page.select("meta[name=robots]").remove();
        openGraph(page,"type","article");
        openGraph(page,"url",articleUrl);
        openGraph(page,"title",article.title());
        openGraph(page,"description",article.excerpt());
        openGraph(page,"image",baseUrl + article.image() + ImageService.SHARE_SUFFIX);
        openGraph(page,"image:alt",article.alt());
        var section = page.selectFirst("[data-public-article]");
        section.attr("data-server-rendered","true").attr("data-slug",slug);
        section.selectFirst("[data-article-status]").attr("hidden","");
        section.selectFirst("article").removeAttr("hidden");
        section.selectFirst("[data-title]").text(article.title());
        section.selectFirst("[data-image]").attr("src",article.image()).attr("alt",article.alt());
        section.selectFirst("[data-author]").text(article.author());
        section.selectFirst("[data-date]").attr("datetime",article.date().toString())
            .text(article.date().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        section.selectFirst(".article-body").html(article.body());
        return ResponseEntity.ok().contentType(new MediaType("text","html",StandardCharsets.UTF_8))
            .cacheControl(CacheControl.noStore()).body(page.outerHtml());
    }

    private static void openGraph(Document page,String property,String value) {
        page.head().appendElement("meta").attr("property","og:" + property).attr("content",value);
    }

    @GetMapping(value="/sitemap.xml",produces="application/xml;charset=UTF-8") @ResponseBody
    String sitemap() {
        var xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?><urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">");
        PAGES.forEach(path -> xml.append("<url><loc>").append(xml(baseUrl + path)).append("</loc></url>"));
        blog.published(null).forEach(article -> xml.append("<url><loc>").append(xml(baseUrl + "/blog/" + article.slug())).append("</loc></url>"));
        return xml.append("</urlset>").toString();
    }

    @GetMapping("/index.php")
    ResponseEntity<Void> redirect(@RequestParam Map<String,String> params) {
        String route = params.getOrDefault("route","");
        String target = switch (route) {
            case "information/information" -> switch (params.getOrDefault("information_id","")) {
                case "1" -> "/despre-noi"; case "2" -> "/termeni"; case "3" -> "/confidentialitate"; default -> "/";
            };
            case "information/contact" -> "/farmacii";
            case "information/sitemap" -> "/sitemap.xml";
            case "cms/blog" -> switch (params.getOrDefault("topic_id","")) {
                case "4" -> "/blog?categorie=sanatate"; case "5" -> "/blog?categorie=dieta"; default -> "/blog";
            };
            case "cms/blog.info" -> blog.published(null).stream().filter(a -> a.id().equals(params.get("article_id")))
                .map(a -> "/blog/" + a.slug()).findFirst().orElse("/blog");
            default -> "/";
        };
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY).location(java.net.URI.create(target)).build();
    }

    private String xml(String value) { return value.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"); }
}
