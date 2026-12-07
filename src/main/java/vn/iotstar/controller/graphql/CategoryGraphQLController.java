package vn.iotstar.controller.graphql;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.CategoryPage;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Controller
public class CategoryGraphQLController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryGraphQLController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @QueryMapping
    public List<Category> categories() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "categoryId"));
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public CategoryPage searchCategories(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int pageIndex = (page != null && page >= 0) ? page : 0;
        int pageSize = (size != null && size > 0) ? Math.min(size, 50) : 5;
        PageRequest pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "categoryId"));

        Page<Category> result = StringUtils.hasText(keyword)
                ? categoryRepository.findByCategoryNameContainingIgnoreCase(keyword.trim(), pageable)
                : categoryRepository.findAll(pageable);

        return new CategoryPage(result);
    }

    @SchemaMapping(typeName = "Category", field = "products")
    public List<Product> products(Category category) {
        return productRepository.findByCategoryCategoryIdOrderByPriceAsc(category.getCategoryId());
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        if (input == null || !StringUtils.hasText(input.getCategoryName())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }
        String name = input.getCategoryName().trim();
        if (categoryRepository.findByCategoryName(name).isPresent()) {
            throw new IllegalArgumentException("Danh mục '" + name + "' đã tồn tại");
        }
        Category category = new Category();
        category.setCategoryName(name);
        category.setIcon(StringUtils.hasText(input.getIcon()) ? input.getIcon().trim() : null);
        return categoryRepository.save(category);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục ID=" + id));
        if (input == null || !StringUtils.hasText(input.getCategoryName())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }
        category.setCategoryName(input.getCategoryName().trim());
        if (input.getIcon() != null) {
            category.setIcon(input.getIcon().trim().isEmpty() ? null : input.getIcon().trim());
        }
        return categoryRepository.save(category);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy danh mục ID=" + id);
        }
        categoryRepository.deleteById(id);
        return true;
    }
}
