package dev.kwangeun.smartfinder.web;

import dev.kwangeun.smartfinder.category.Category;
import dev.kwangeun.smartfinder.category.CategoryAdminService;
import dev.kwangeun.smartfinder.category.CategoryCacheWarmer;
import dev.kwangeun.smartfinder.finder.FinderConfig;
import dev.kwangeun.smartfinder.finder.FinderConfigService;
import dev.kwangeun.smartfinder.finder.FinderVersion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 운영 관리 API. 실제 서비스라면 사내망·관리자 인증 뒤에 둔다 (이 예제에서는 생략).
 */
@RestController
@RequestMapping("/admin")
public class FinderAdminController {

    private final FinderConfigService configService;
    private final CategoryAdminService categoryAdminService;
    private final CategoryCacheWarmer cacheWarmer;

    public FinderAdminController(FinderConfigService configService, CategoryAdminService categoryAdminService,
                                 CategoryCacheWarmer cacheWarmer) {
        this.configService = configService;
        this.categoryAdminService = categoryAdminService;
        this.cacheWarmer = cacheWarmer;
    }

    public record ChangeVersionRequest(@NotNull FinderVersion version) {
    }

    public record CreateCategoryRequest(Long parentId, @NotBlank @Size(max = 100) String name, int sortOrder) {
    }

    public record ConfigResponse(String siteCode, FinderVersion version) {
        static ConfigResponse from(FinderConfig config) {
            return new ConfigResponse(config.getSiteCode(), config.getVersion());
        }
    }

    public record CategoryResponse(Long id, Long parentId, String name) {
        static CategoryResponse from(Category category) {
            return new CategoryResponse(category.getId(), category.getParentId(), category.getName());
        }
    }

    @PutMapping("/sites/{siteCode}/finder-config")
    public ConfigResponse changeVersion(
            @PathVariable @Pattern(regexp = FinderController.SITE_CODE_PATTERN) String siteCode,
            @Valid @RequestBody ChangeVersionRequest request) {
        return ConfigResponse.from(configService.changeVersion(siteCode, request.version()));
    }

    @PostMapping("/sites/{siteCode}/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @PathVariable @Pattern(regexp = FinderController.SITE_CODE_PATTERN) String siteCode,
            @Valid @RequestBody CreateCategoryRequest request) {
        return CategoryResponse.from(
                categoryAdminService.create(siteCode, request.parentId(), request.name(), request.sortOrder()));
    }

    @PostMapping("/categories/cache/warm-up")
    public Map<String, Integer> warmUpAll() {
        return Map.of("warmedSites", cacheWarmer.warmUpAll());
    }
}
