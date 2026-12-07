package com.skinzoneadmin.skinzonenaturel.Dasboard;

import com.skinzoneadmin.skinzonenaturel.Dtos.DashBoardDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.ExpenditureDto;
import com.skinzoneadmin.skinzonenaturel.Sales.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/sales/trend")
    public List<Float> getMonthlySalesTrendData(){
        return dashboardService.getMonthlySalesData();
    }
    @GetMapping("/recent/expenditures")
    public List<ExpenditureDto> getRecentExpenditures(){
        return dashboardService.getTopExpenditures();
    }
    @GetMapping("/treatment/sales/per/category")
    public Map<String,Float> getTreatmentSalesPerCategory(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate){
        return dashboardService.getTreatmentSalesPerCategory(startDate,endDate);
    }
    @GetMapping("/treatment/sales/number/per/category")
    public Map<String,Integer> getTreatmentSalesNumberPerCategory(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate){
        return dashboardService.getNumberOfTreatmentSalesPerCategory(startDate,endDate);
    }
    @GetMapping("/product/sales/number/per/category")
    public Map<String,Integer> getProductSalesNumberPerCategory(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate){
        return dashboardService.getNumberOfProductSalesPerCategory(startDate,endDate);
    }
    @GetMapping("/cards")
    public DashBoardDto getDashBoardCard(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate){
        return dashboardService.getDashBoardCard(startDate,endDate);
    }
}
