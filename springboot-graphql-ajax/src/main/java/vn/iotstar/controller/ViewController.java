package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("activeMenu", "home");
        return "index";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("activeMenu", "categories");
        return "categories/list";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("activeMenu", "products");
        return "products/list";
    }
}
