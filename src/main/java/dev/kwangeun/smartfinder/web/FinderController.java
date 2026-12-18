package dev.kwangeun.smartfinder.web;

import dev.kwangeun.smartfinder.category.CategoryNode;
import dev.kwangeun.smartfinder.category.CategoryTreeService;
import dev.kwangeun.smartfinder.finder.FinderEngineRouter;
import dev.kwangeun.smartfinder.finder.FinderQuery;
import dev.kwangeun.smartfinder.finder.FinderResult;
import dev.kwangeun.smartfinder.product.ProductType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sites/{siteCode}")
public class FinderController {

    static final String SITE_CODE_PATTERN = "^[A-Z0-9_]{2,20}$";

    private final FinderEngineRouter finderEngineRouter;
    private final CategoryTreeService categoryTreeService;

    public FinderController(FinderEngineRouter finderEngineRouter, CategoryTreeService categoryTreeService) {
        this.finderEngineRouter = finderEngineRouter;
        this.categoryTreeService = categoryTreeService;
    }

    @GetMapping("/finder/products")
    public FinderResult search(
            @PathVariable @Pattern(regexp = SITE_CODE_PATTERN) String siteCode,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Set<ProductType> types,
            @RequestParam(required = false) String teacher,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return finderEngineRouter.search(new FinderQuery(siteCode, categoryId, types, teacher, keyword, page, size));
    }

    @GetMapping("/categories")
    public List<CategoryNode> categories(@PathVariable @Pattern(regexp = SITE_CODE_PATTERN) String siteCode) {
        return categoryTreeService.getTree(siteCode).roots();
    }
}
