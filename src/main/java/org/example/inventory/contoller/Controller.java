package org.example.inventory.contoller;

import org.example.inventory.models.Product;
import org.example.inventory.repository.CategoryRepository;
import org.example.inventory.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Controller
public class Controller {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/")
    public String index(Model model,
                        @RequestParam(name = "keyword", required = false) String keyword,
                        @RequestParam(required = false) Long categoryId,
                        @RequestParam(required = false) Double maxPrice,
                        @RequestParam(required = false) Integer minQuantity) {

        List<Product> baseList = (keyword != null && !keyword.isEmpty())
                ? productRepository.search(keyword)
                : productRepository.findAll();


        List<Product> finalResult = baseList.stream()
                .filter(p -> categoryId == null ||
                        (p.getCategory() != null && p.getCategory().getId().equals(categoryId)))
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .filter(p -> minQuantity == null || p.getQuantity() >= minQuantity)
                .collect(Collectors.toList());


        double totalValue = finalResult.stream()
                .mapToDouble(p -> p.getPrice() * p.getQuantity())
                .sum();

        long lowStockCount = finalResult.stream()
                .filter(p -> p.getQuantity() < 5)
                .count();


        model.addAttribute("products", finalResult);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("totalValue", totalValue);
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("keyword", keyword);

        return "index";
    }

    @GetMapping("/addProduct")
    public String showAddProductForm(Model model) {
        model.addAttribute("newProduct", new Product());
         model.addAttribute("categories", categoryRepository.findAll());
        return "addProduct";
    }


    @PostMapping("/addProduct")
    public String saveProduct(@ModelAttribute("newProduct") Product product) {
        productRepository.save(product);
        return "redirect:/";
    }


    @GetMapping("/editProduct/{id}")
    public String editProduct(@PathVariable(name = "id") Long id, Model model) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            model.addAttribute("newProduct", product);
             model.addAttribute("categories", categoryRepository.findAll());
            return "addProduct";
        }
        return "redirect:/";
    }

    @GetMapping("/deleteProduct/{id}")
    public String deleteProduct(@PathVariable(name = "id") Long id) {
        productRepository.deleteById(id);
        return "redirect:/";
    }
}
