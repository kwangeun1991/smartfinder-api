package dev.kwangeun.smartfinder.product;

/**
 * 상품 유형.
 * 단과(SINGLE)를 제외한 유형은 여러 강의를 묶어 파는 상품이라, 단과 필터에서는 노출하지 않는다.
 */
public enum ProductType {
    SINGLE("단과"),
    PASS("프리패스"),
    REFUND("환급반"),
    LIFETIME("평생반");

    private final String label;

    ProductType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
