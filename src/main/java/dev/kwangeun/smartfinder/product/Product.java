package dev.kwangeun.smartfinder.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "product", indexes = {
        @Index(name = "ix_product_site_category", columnList = "site_code, category_id, active"),
})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "site_code", nullable = false, length = 20)
    private String siteCode;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductType type;

    @Column(name = "teacher_name", length = 50)
    private String teacherName;

    @Column(nullable = false)
    private int price;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    /**
     * 패키지(프리패스 등) 구성용으로만 등록된 강의.
     * 단독 판매하지 않는 강의라 단과 목록에 나오면 결제할 수 없는 상품이 노출된다.
     */
    @Column(name = "package_component_only", nullable = false)
    private boolean packageComponentOnly;

    @Column(nullable = false)
    private boolean active = true;

    protected Product() {
    }

    public Product(String siteCode, Long categoryId, String name, ProductType type,
                   String teacherName, int price, int displayOrder, boolean packageComponentOnly) {
        this.siteCode = siteCode;
        this.categoryId = categoryId;
        this.name = name;
        this.type = type;
        this.teacherName = teacherName;
        this.price = price;
        this.displayOrder = displayOrder;
        this.packageComponentOnly = packageComponentOnly;
    }

    public void deactivate() {
        this.active = false;
    }

    public Long getId() {
        return id;
    }

    public String getSiteCode() {
        return siteCode;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public ProductType getType() {
        return type;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public int getPrice() {
        return price;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isPackageComponentOnly() {
        return packageComponentOnly;
    }

    public boolean isActive() {
        return active;
    }
}
