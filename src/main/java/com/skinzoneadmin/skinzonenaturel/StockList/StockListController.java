package com.skinzoneadmin.skinzonenaturel.StockList;

import com.skinzoneadmin.skinzonenaturel.Dtos.ProductDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.TreatmentUndetailedDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stock")
public class StockListController {
    @Autowired
    private StockService stockService;
    @PostMapping("/add")
    public ProductDto addProduct(@RequestBody ProductDto productDto, Authentication authentication){
        return  stockService.addProduct(productDto,authentication.getName());
    }
    @GetMapping("/remove/{id}")
    public Boolean removeProduct(@PathVariable Integer id,Authentication authentication){
        return stockService.deleteProductById(id,authentication.getName());
    }
    @GetMapping("/products")
    public List<ProductDto> getProducts(){
        return stockService.getProducts();
    }
    @PostMapping("/update")
    public ProductDto updateProduct(@RequestBody ProductDto productDto, Authentication authentication){
        return stockService.updateProductById(productDto,authentication.getName());
    }
    @GetMapping("/categories")
    public List<String> findAllProductCategories(){
        return  stockService.getProductCategories();
    }
    @PostMapping("/add/category")
    public Boolean addProductCategory(@RequestBody String productCategoryName){
        return  stockService.addProductCategory(productCategoryName);
    }
    @GetMapping("/get/deactivated")
    public List<ProductDto> getDeactivated(Authentication authentication){
        return stockService.getDeactivatedProducts(authentication.getName());
    }
    @PostMapping("/activate/{productId}")
    public  Boolean activateProduct(@PathVariable Integer productId ,Authentication authentication){
        return  stockService.activateProduct(productId,authentication.getName());
    }
    @PostMapping("/quantity/{productId}")
    public Boolean increaseQuantity(@RequestBody Integer quantity,Authentication authentication,@PathVariable Integer productId){
        return stockService.increaseQuantity(quantity,productId,authentication.getName());
    }
    @GetMapping("/sales/category")
    public Map<String,Float> getTotalSalesPerCategory(LocalDate startDate,LocalDate endDate){
        return stockService.getProductSalesPerCategory(startDate,endDate);
    }
}
