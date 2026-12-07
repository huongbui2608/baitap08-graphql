package vn.iotstar.controller.graphql;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import vn.iotstar.dto.ProductInput;
import vn.iotstar.dto.ProductPage;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Controller
public class ProductGraphQLController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("productId", "productName", "price", "quantity", "createDate");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductGraphQLController(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @QueryMapping
    public List<Product> productsSortedByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategoryCategoryIdOrderByPriceAsc(categoryId);
    }

    @QueryMapping
    public List<Product> products() {
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "productId"));
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public ProductPage searchProducts(
            @Argument String keyword,
            @Argument Long categoryId,
            @Argument Integer page,
            @Argument Integer size,
            @Argument String sortBy,
            @Argument String sortDir) {

        int pageIndex = (page != null && page >= 0) ? page : 0;
        int pageSize = (size != null && size > 0) ? Math.min(size, 50) : 5;
        String field = (sortBy != null && ALLOWED_SORT_FIELDS.contains(sortBy)) ? sortBy : "productId";
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageable = PageRequest.of(pageIndex, pageSize, Sort.by(direction, field));

        boolean hasKeyword = StringUtils.hasText(keyword);
        Page<Product> result;
        if (hasKeyword && categoryId != null) {
            result = productRepository.findByProductNameContainingIgnoreCaseAndCategoryCategoryId(
                    keyword.trim(), categoryId, pageable);
        } else if (hasKeyword) {
            result = productRepository.findByProductNameContainingIgnoreCase(keyword.trim(), pageable);
        } else if (categoryId != null) {
            result = productRepository.findByCategoryCategoryId(categoryId, pageable);
        } else {
            result = productRepository.findAll(pageable);
        }

        return new ProductPage(result);
    }

    @SchemaMapping(typeName = "Product", field = "createDate")
    public String createDate(Product product) {
        return product.getFormattedCreateDate();
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        validateProductInput(input);
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục ID=" + input.getCategoryId()));

        Product product = new Product();
        product.setProductName(input.getProductName().trim());
        product.setQuantity(input.getQuantity());
        product.setPrice(input.getPrice());
        product.setDiscount(input.getDiscount() != null ? input.getDiscount() : 0.0);
        product.setImages(StringUtils.hasText(input.getImages()) ? input.getImages().trim() : null);
        product.setDescription(input.getDescription().trim());
        product.setStatus(input.getStatus() != null ? input.getStatus() : 1);
        product.setCreateDate(LocalDateTime.now());
        product.setCategory(category);

        return productRepository.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        validateProductInput(input);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID=" + id));
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục ID=" + input.getCategoryId()));

        product.setProductName(input.getProductName().trim());
        product.setQuantity(input.getQuantity());
        product.setPrice(input.getPrice());
        product.setDiscount(input.getDiscount() != null ? input.getDiscount() : 0.0);
        if (input.getImages() != null) {
            product.setImages(input.getImages().trim().isEmpty() ? null : input.getImages().trim());
        }
        product.setDescription(input.getDescription().trim());
        product.setStatus(input.getStatus() != null ? input.getStatus() : product.getStatus());
        product.setCategory(category);

        return productRepository.save(product);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm ID=" + id);
        }
        productRepository.deleteById(id);
        return true;
    }

    private void validateProductInput(ProductInput input) {
        if (input == null || !StringUtils.hasText(input.getProductName())) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        if (input.getPrice() == null || input.getPrice() < 0) {
            throw new IllegalArgumentException("Giá sản phẩm phải >= 0");
        }
        if (input.getQuantity() == null || input.getQuantity() < 0) {
            throw new IllegalArgumentException("Số lượng phải >= 0");
        }
        if (input.getCategoryId() == null) {
            throw new IllegalArgumentException("Danh mục là bắt buộc");
        }
    }
}
