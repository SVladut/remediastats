package ro.remedia;

import java.time.LocalDate;
import java.util.*;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class BlogService {
    static final String PUBLISHED = "published";
    private static final Safelist HTML = new Safelist()
        .addTags("p","div","br","h2","h3","h4","strong","b","em","i","ul","ol","li","a","blockquote","span","sub","sup","hr")
        .addAttributes("a","href","title").addProtocols("a","href","https","http","mailto","#").preserveRelativeLinks(true);
    private final Articles articles;
    private final Categories categories;
    private final ImageService images;
    private final Imports imports;

    BlogService(Articles articles, Categories categories,ImageService images,Imports imports) {
        this.articles = articles;
        this.categories = categories;
        this.images = images;
        this.imports = imports;
    }

    @Transactional(readOnly=true)
    List<ApiDtos.Category> listCategories() {
        return categories.findAllByOrderByDisplayOrderAscIdAsc().stream().map(this::dto).toList();
    }

    @Transactional(readOnly=true)
    List<ApiDtos.Article> published(String category) {
        return articles.findByStatusOrderByArticleDateDescIdDesc(PUBLISHED).stream()
            .filter(article -> category == null || article.categories.stream().anyMatch(tag -> tag.id.equals(category)))
            .map(article -> dto(article,false)).toList();
    }

    @Transactional(readOnly=true)
    ApiDtos.Article publishedArticle(String slug) {
        return articles.findBySlugAndStatus(slug,PUBLISHED).map(article -> dto(article,false))
            .orElseThrow(() -> ApiFailure.missing("Articolul nu este disponibil."));
    }

    @Transactional(readOnly=true)
    ApiDtos.Content content(boolean portable) {
        return new ApiDtos.Content(1,articles.findAllByOrderByArticleDateDescIdDesc().stream()
            .map(article -> dto(article,portable)).toList(),listCategories());
    }

    @Transactional
    void write(ApiDtos.Article input, boolean creating) {
        var stored = articles.findById(input.id());
        if (creating && stored.isPresent()) throw ApiFailure.invalid("ID-ul articolului există deja.");
        if (!creating && stored.isEmpty()) throw ApiFailure.missing("Articolul nu a fost găsit.");
        if (articles.existsBySlugAndIdNot(input.slug(),input.id())) throw ApiFailure.invalid("Adresa articolului există deja.");
        articles.save(mapArticle(input,stored.orElseGet(ArticleEntity::new),false));
    }

    @Transactional
    void removeArticle(String id) {
        if (!articles.existsById(id)) throw ApiFailure.missing("Articolul nu a fost găsit.");
        articles.deleteById(id);
    }

    @Transactional
    void saveCategory(ApiDtos.Category input,boolean creating) {
        var stored = categories.findById(input.id());
        if (creating && stored.isPresent()) throw ApiFailure.invalid("Categoria există deja.");
        if (!creating && stored.isEmpty()) throw ApiFailure.missing("Categoria nu a fost găsită.");
        var all = categories.findAllByOrderByDisplayOrderAscIdAsc();
        if (all.stream().anyMatch(item -> !item.id.equals(input.id()) && item.name.equalsIgnoreCase(input.name().strip()))) {
            throw ApiFailure.invalid("Există deja o categorie cu acest nume.");
        }
        var category = stored.orElseGet(() -> new CategoryEntity(input.id(),input.name(),
            all.isEmpty() ? 0 : all.getLast().displayOrder + 1));
        category.name = input.name().strip();
        categories.save(category);
    }

    @Transactional
    void removeCategory(String id) {
        if (!categories.existsById(id)) throw ApiFailure.missing("Categoria nu a fost găsită.");
        categories.deleteById(id);
    }

    @Transactional
    void order(List<String> ids) {
        var all = categories.findAll();
        if (ids.size() != all.size() || !new HashSet<>(ids).equals(new HashSet<>(all.stream().map(category -> category.id).toList()))) {
            throw ApiFailure.invalid("Ordinea trebuie să conțină fiecare categorie o singură dată.");
        }
        for (var category : all) category.displayOrder = ids.indexOf(category.id);
    }

    @Transactional
    void importContent(ApiDtos.Content content) {
        verifyUnique(content.articles().stream().map(ApiDtos.Article::id).toList());
        verifyUnique(content.articles().stream().map(ApiDtos.Article::slug).toList());
        verifyUnique(content.categories().stream().map(ApiDtos.Category::id).toList());
        verifyUnique(content.categories().stream().map(category -> category.name().strip().toLowerCase(Locale.ROOT)).toList());
        articles.deleteAllInBatch();
        categories.deleteAllInBatch();
        for (int index=0; index<content.categories().size(); index++) {
            var category = content.categories().get(index);
            categories.save(new CategoryEntity(category.id(),category.name().strip(),index));
        }
        for (var article : content.articles()) articles.save(mapArticle(article,new ArticleEntity(),true));
    }

    @Transactional
    void seed(ApiDtos.Content content) {
        if (imports.existsById("original-blog-v1")) return;
        imports.saveAndFlush(new ImportEntity("original-blog-v1"));
        if (articles.count() == 0 && categories.count() == 0) importContent(content);
    }

    private static void verifyUnique(List<String> values) {
        if (new HashSet<>(values).size() != values.size()) throw ApiFailure.invalid("Importul conține valori duplicate.");
    }

    private ArticleEntity mapArticle(ApiDtos.Article input,ArticleEntity article,boolean allowOrphan) {
        var categoryIds = new LinkedHashSet<>(input.categoryIds());
        var tags = categories.findAllById(categoryIds);
        if ((!allowOrphan && categoryIds.isEmpty()) || tags.size() != categoryIds.size()) {
            throw ApiFailure.invalid("Selectează cel puțin o categorie disponibilă.");
        }
        String clean = Jsoup.clean(input.body(),"",HTML,new org.jsoup.nodes.Document.OutputSettings().prettyPrint(false));
        String plain = Jsoup.parseBodyFragment(clean).text();
        if (plain.isBlank()) throw ApiFailure.invalid("Adaugă textul articolului.");
        article.id = input.id();
        article.slug = input.slug();
        article.title = input.title().strip();
        article.body = clean;
        article.excerpt = input.excerpt() == null || input.excerpt().isBlank()
            ? (plain.length() > 220 ? plain.substring(0,217) + "…" : plain) : input.excerpt().strip();
        article.imageId = images.resolve(input.image());
        article.alt = input.alt().strip();
        article.author = input.author().strip();
        article.articleDate = input.date();
        article.status = input.status();
        article.categories.clear();
        article.categories.addAll(tags);
        return article;
    }

    private ApiDtos.Category dto(CategoryEntity category) { return new ApiDtos.Category(category.id,category.name); }

    private ApiDtos.Article dto(ArticleEntity article, boolean portable) {
        List<String> tagIds = article.categories.stream().sorted(Comparator.comparingInt(tag -> tag.displayOrder))
            .map(tag -> tag.id).toList();
        return new ApiDtos.Article(article.id,article.slug,article.title,article.body,article.excerpt,
            portable ? images.portable(article.imageId) : ImageService.PREFIX + article.imageId,
            article.alt,tagIds,article.author,article.articleDate,article.status);
    }
}
