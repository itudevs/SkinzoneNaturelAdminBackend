package com.skinzoneadmin.skinzonenaturel.Sales;

import com.skinzoneadmin.skinzonenaturel.Dtos.ClientFormDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.ProductListDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.SaleDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.TreatmentListDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sale")
public class SaleController {
    @Autowired
    private SaleService saleService;
    @GetMapping("/treatments")
    public List<TreatmentListDto> getTreatments(){
        List<TreatmentListDto> treatmentListDtos = saleService.getTreatmentList();
        System.out.println(treatmentListDtos);
        return treatmentListDtos;
    }
    @GetMapping("/products")
    public List<ProductListDto> getProducts(){
        List<ProductListDto> productListDtos = saleService.getProductList();
        System.out.println(productListDtos);
        return productListDtos;
    }
    @PostMapping("/save/form")
    public ClientFormDto saveConsultationForm(@RequestBody ClientFormDto clientFormDto){
       return  saleService.saveClientForm(clientFormDto);
    }
    @PostMapping("/save/sale")
    public void saveSale(@RequestBody SaleDto  saleDto, Authentication authentication){
         saleService.saveSale(saleDto,authentication.getName());
    }
}
