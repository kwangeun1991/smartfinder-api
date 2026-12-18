package dev.kwangeun.smartfinder.category;

import java.io.Serializable;
import java.util.List;

public record CategoryNode(Long id, String name, int depth, List<CategoryNode> children) implements Serializable {
}
