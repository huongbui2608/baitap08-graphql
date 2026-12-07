package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping({"/", "/home"})
    public String home() {
        return "home";
    }

    @GetMapping("/admin/categories")
    public String categoriesAdmin() {
        return "categories";
    }

    @GetMapping("/admin/products")
    public String productsAdmin() {
        return "products";
    }
}
