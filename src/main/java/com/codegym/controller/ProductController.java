package com.codegym.controller;

import com.codegym.model.Product;
import com.codegym.model.Status;
import com.codegym.repository.CategoryRepository;
import com.codegym.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryRepository categoryRepo;

    @GetMapping
    public String list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) Long price,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {

        Pageable pageable = PageRequest.of(page - 1, 5, Sort.by("id").ascending());

        Page<Product> productPage = productService.search(
                (name != null && !name.trim().isEmpty()) ? name.trim() : null,
                price,
                categoryId,
                pageable
        );

        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryRepo.findAll());

        model.addAttribute("name", name == null ? "" : name);
        model.addAttribute("price", price);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("currentPage", page);

        return "products/list";
    }

    @GetMapping("/create")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("status", Status.values());
        return "products/create";
    }

    @PostMapping("/create")
    public String save(@Valid @ModelAttribute("product") Product product, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("status", Status.values());
            return "products/create";
        }
        productService.save(product);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        if (product == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("status", Status.values());
        return "products/edit";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("product") Product product,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("status", Status.values());
            return "products/edit";
        }
        product.setId(id);
        productService.save(product);
        return "redirect:/products";
    }

    @PostMapping("/delete-multiple")
    public String deleteMultiple(@RequestParam("ids") List<Long> ids) {
        productService.deleteAllById(ids);
        return "redirect:/products";
    }
}
