package ro.remedia;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController @RequestMapping("/api/v1")
class BlogController {
    private final BlogService blog;
    private final ImageService images;
    private final Articles articles;

    BlogController(BlogService blog,ImageService images,Articles articles) {
        this.blog = blog;
        this.images = images;
        this.articles = articles;
    }

    @GetMapping("/blog/articles")
    List<ApiDtos.Article> published(@RequestParam(required=false) String category) { return blog.published(category); }

    @GetMapping("/blog/articles/{slug}")
    ApiDtos.Article article(@PathVariable String slug) { return blog.publishedArticle(slug); }

    @GetMapping("/blog/categories")
    List<ApiDtos.Category> categories() { return blog.listCategories(); }

    @GetMapping("/admin/content")
    ApiDtos.Content content(@RequestParam(defaultValue="false") boolean portable) { return blog.content(portable); }

    @PutMapping("/admin/content") @ResponseStatus(HttpStatus.NO_CONTENT)
    void importContent(@Valid @RequestBody ApiDtos.Content input) { blog.importContent(input); }

    @PostMapping("/admin/articles") @ResponseStatus(HttpStatus.CREATED)
    void create(@Valid @RequestBody ApiDtos.Article input) { blog.write(input,true); }

    @PutMapping("/admin/articles/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void update(@PathVariable String id,@Valid @RequestBody ApiDtos.Article input) {
        sameId(id,input.id()); blog.write(input,false);
    }

    @DeleteMapping("/admin/articles/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String id) { blog.removeArticle(id); }

    @PostMapping("/admin/categories") @ResponseStatus(HttpStatus.CREATED)
    void createCategory(@Valid @RequestBody ApiDtos.Category input) { blog.saveCategory(input,true); }

    @PutMapping("/admin/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void updateCategory(@PathVariable String id,@Valid @RequestBody ApiDtos.Category input) {
        sameId(id,input.id()); blog.saveCategory(input,false);
    }

    @DeleteMapping("/admin/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCategory(@PathVariable String id) { blog.removeCategory(id); }

    @PutMapping("/admin/categories/order") @ResponseStatus(HttpStatus.NO_CONTENT)
    void order(@Valid @RequestBody ApiDtos.Order input) { blog.order(input.ids()); }

    @PostMapping(path="/admin/images",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseStatus(HttpStatus.CREATED)
    ApiDtos.ImageUrl upload(@RequestParam("file") MultipartFile file) throws IOException {
        return new ApiDtos.ImageUrl(ImageService.PREFIX + images.save(file.getBytes()).id);
    }

    @GetMapping("/images/{id}")
    ResponseEntity<byte[]> image(@PathVariable String id,HttpServletRequest request) {
        var image = visibleImage(id,request);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.mediaType))
            .cacheControl(CacheControl.noStore()).body(image.bytes);
    }

    @GetMapping("/images/{id}" + ImageService.SHARE_SUFFIX)
    ResponseEntity<byte[]> shareImage(@PathVariable String id,HttpServletRequest request) throws IOException {
        var image = visibleImage(id,request);
        if (image.mediaType.equals("image/webp")) {
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.noStore()).body(images.shareJpeg(image.bytes));
        }
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.mediaType))
            .cacheControl(CacheControl.noStore()).body(image.bytes);
    }

    private ImageEntity visibleImage(String id,HttpServletRequest request) {
        if (!request.isUserInRole("ADMIN") && !articles.existsByImageIdAndStatus(id,BlogService.PUBLISHED)) {
            throw ApiFailure.missing("Imaginea nu a fost găsită.");
        }
        return images.get(id);
    }

    private static void sameId(String path,String input) {
        if (!path.equals(input)) throw ApiFailure.invalid("Identificatorii nu corespund.");
    }
}
