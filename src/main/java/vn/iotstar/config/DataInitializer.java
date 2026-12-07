package vn.iotstar.config;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataInitializer(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category c1 = categoryRepository.save(new Category(null, "Laptop", "fa-laptop"));
        Category c2 = categoryRepository.save(new Category(null, "Điện thoại", "fa-mobile-screen"));
        Category c3 = categoryRepository.save(new Category(null, "Phụ kiện", "fa-headphones"));
        Category c4 = categoryRepository.save(new Category(null, "Màn hình", "fa-desktop"));
        Category c5 = categoryRepository.save(new Category(null, "Thiết bị mạng", "fa-wifi"));
        Category c6 = categoryRepository.save(new Category(null, "Lưu trữ", "fa-hard-drive"));

        LocalDateTime now = LocalDateTime.now();
        productRepository.save(new Product(null, "Cáp sạc Anker USB-C 100W", 50, 290000, 0.0,
                null, "Cáp bọc dù siêu bền hỗ trợ sạc nhanh PD 100W", 1, now, c3));
        productRepository.save(new Product(null, "SSD Samsung 990 EVO 1TB", 24, 2190000, 5.0,
                null, "Ổ cứng NVMe PCIe Gen4 tốc độ đọc 5000MB/s", 1, now, c6));
        productRepository.save(new Product(null, "Chuột Logitech MX Master 3S", 30, 2390000, 0.0,
                null, "Cảm biến 8000 DPI, yên tĩnh, kết nối đa thiết bị", 1, now, c3));
        productRepository.save(new Product(null, "Router Wi-Fi 6 Asus RT-AX57", 18, 1850000, 5.0,
                null, "Chuẩn AX3000 băng tần kép phủ sóng rộng", 1, now, c5));
        productRepository.save(new Product(null, "Màn hình LG UltraGear 27 inch 144Hz", 14, 5490000, 8.0,
                null, "Tấm nền IPS 1ms, hỗ trợ G-Sync và FreeSync", 1, now, c4));
        productRepository.save(new Product(null, "Tai nghe Sony WH-1000XM5", 22, 6990000, 10.0,
                null, "Chống ồn chủ động đỉnh cao, pin lên đến 30 giờ", 1, now, c3));
        productRepository.save(new Product(null, "Xiaomi Redmi Note 13 Pro 5G", 35, 8490000, 4.0,
                null, "Camera 200MP OIS, màn hình AMOLED 120Hz", 1, now, c2));
        productRepository.save(new Product(null, "Laptop Asus Vivobook 15 OLED", 12, 15990000, 6.0,
                null, "Core i5 Gen 13, RAM 16GB, SSD 512GB, màn hình OLED", 1, now, c1));
        productRepository.save(new Product(null, "Samsung Galaxy S24 Ultra 256GB", 10, 25490000, 7.0,
                null, "Khung Titan, tích hợp bút S-Pen và Galaxy AI", 1, now, c2));
        productRepository.save(new Product(null, "MacBook Air M3 13 inch 16GB", 8, 27990000, 3.0,
                null, "Chip Apple M3, pin 18 giờ, thiết kế siêu mỏng nhẹ", 1, now, c1));
        productRepository.save(new Product(null, "iPhone 16 Pro Max 256GB", 15, 33990000, 2.0,
                null, "Chip A18 Pro, màn hình 6.9 inch ProMotion", 1, now, c2));
    }
}
