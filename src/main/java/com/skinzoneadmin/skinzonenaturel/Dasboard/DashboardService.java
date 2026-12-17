package com.skinzoneadmin.skinzonenaturel.Dasboard;

import com.skinzoneadmin.skinzonenaturel.Dtos.DashBoardDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.ExpenditureDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.TreatmentCategoryDto;
import com.skinzoneadmin.skinzonenaturel.Entities.*;
import com.skinzoneadmin.skinzonenaturel.Expenditure.ExpenditureRepository;
import com.skinzoneadmin.skinzonenaturel.Sales.SaleLineRepository;
import com.skinzoneadmin.skinzonenaturel.Sales.SaleRepository;
import com.skinzoneadmin.skinzonenaturel.StockList.ProductCategoryRepository;
import com.skinzoneadmin.skinzonenaturel.StockList.StockRepository;
import com.skinzoneadmin.skinzonenaturel.TreatmentList.TreatmentCategoryRepository;
import com.skinzoneadmin.skinzonenaturel.TreatmentList.TreatmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    @Autowired
    private SaleRepository saleRepository;
    @Autowired
    private ExpenditureRepository expenditureRepository;
    @Autowired
    private TreatmentCategoryRepository treatmentCategoryRepository;
    @Autowired
    private TreatmentRepository treatmentRepository;
    @Autowired
    private SaleLineRepository saleLineRepository;
    @Autowired
    private ProductCategoryRepository productCategoryRepository;
    @Autowired
    private StockRepository stockRepository;

    public List<Float> getMonthlySalesData(){
        List<Float> monthlySalesData = new ArrayList<>();
        int year = LocalDate.now().getYear();
        for(int i=1;i<=12;i++){
            //gets the sales trend data for the year
            LocalDate startDate = LocalDate.of(year,i,1);
            LocalDate endDate = startDate.plusMonths(1);
            List<Sale> sales=saleRepository.findAllByTransaction_TransactionDateBetween
                    (startDate,endDate);
            Float monthlySales=0f;
            for(Sale sale:sales){
                monthlySales+=sale.getSaleTotal();
            }
            monthlySalesData.add(monthlySales);
        }
      return monthlySalesData;
    }
    /**
     * Method to view the top 5 most recent expenditures
     */
    public List<ExpenditureDto> getTopExpenditures(){
        List<ExpenditureDto> topExpenditures = new ArrayList<>();
        List<Expense> expenses=expenditureRepository.findTop5ByOrderByTransaction_TransactionDateDesc();
        for(Expense expense:expenses){
            topExpenditures.add(new ExpenditureDto(expense.getExpenseID(),expense.getName(),expense.getQuantity(),
                    expense.getPricePerItem(),expense.getTransaction().getTransactionDate(),expense.getExpenseCategory()));
        }
        return topExpenditures;
    }
    /**
     * Get the total  number of sales for each category
     */
    public Map<String,Float> getTreatmentSalesPerCategory(LocalDate startDate, LocalDate endDate){
        Map<String,Float> treatmentSalesPerCategory = new HashMap<>();
        List<Treatment_Category> treatmentCategories=treatmentCategoryRepository.findAll();
        for(Treatment_Category treatmentCategory:treatmentCategories){
            //find all treatments per category
            List<Treatment> treatments=treatmentRepository.findAllTreatmentByCategory(treatmentCategory);
            Float treatmentSales=0f;
            for(Treatment treatment:treatments){
                //get service
                com.skinzoneadmin.skinzonenaturel.Entities.Service service=treatment.getService();
                //get total of service in service line
                treatmentSales+=getTotalForService(service,startDate,endDate);
            }
            treatmentSalesPerCategory.put(treatmentCategory.getCategoryName(),treatmentSales);
        }
       return  treatmentSalesPerCategory;
    }
    /**
     * get key value pair map for sales per category
     */
    public Map<String,Integer> getNumberOfTreatmentSalesPerCategory(LocalDate startDate, LocalDate endDate){
        Map<String,Integer> treatmentSalesPerCategory = new HashMap<>();
        List<Treatment_Category> treatmentCategories=treatmentCategoryRepository.findAll();
        for(Treatment_Category treatmentCategory:treatmentCategories){
            //find all treatments per category
            List<Treatment> treatments=treatmentRepository.findAllTreatmentByCategory(treatmentCategory);
            Integer treatmentSalesNumber=0;
            for(Treatment treatment:treatments){
                //get service
                com.skinzoneadmin.skinzonenaturel.Entities.Service service=treatment.getService();
                //get total of service in service line
                treatmentSalesNumber+=getTotalNumberForService(service,startDate,endDate);
            }
            treatmentSalesPerCategory.put(treatmentCategory.getCategoryName(),treatmentSalesNumber);
        }
        return  treatmentSalesPerCategory;
    }
    /**
     * get key value pair map for sales per category
     */
    public Map<String,Integer> getNumberOfProductSalesPerCategory(LocalDate startDate, LocalDate endDate){
        Map<String,Integer> productSalesNumberPerCategory = new HashMap<>();
        List<Product_Category> productCategories=productCategoryRepository.findAll();
        for(Product_Category productCategory:productCategories){
            //find all treatments per category
            List<Product> products=stockRepository.findAllProductByProductCategory(productCategory);
            Integer productSalesNumber=0;
            for(Product product:products){
                //get service
                com.skinzoneadmin.skinzonenaturel.Entities.Service service=product.getService();
                //get total of service in service line
                productSalesNumber+=getTotalNumberForService(service,startDate,endDate);
            }
            productSalesNumberPerCategory.put(productCategory.getProductCategoryName(),productSalesNumber);
        }
        return  productSalesNumberPerCategory;
    }
    public DashBoardDto getDashBoardCard(LocalDate startDate, LocalDate endDate){
        return new DashBoardDto(getTotalSales(startDate,endDate),getAverageMonthlySales(),getAverageDailySales(),
                getHighestTreatmentCategory(startDate,endDate),calculateBusinessProfit(startDate,endDate));
    }
    private Float calculateBusinessProfit(LocalDate startDate, LocalDate endDate){
        return  getProductProfit(startDate,endDate)+getTreatmentProfit(startDate,endDate)-getTotalExpenditure(startDate,endDate);
    }
    private Float getTotalExpenditure(LocalDate startDate, LocalDate endDate){
        List<Expense> expenses=expenditureRepository.findAllByTransaction_TransactionDateBetween(startDate,endDate);
        Float totalExpenditure=0f;
        if(!expenses.isEmpty()){
            for(Expense expense:expenses){
                totalExpenditure+=expense.getPricePerItem()*expense.getQuantity();
            }
        }
        return totalExpenditure;
    }
    private Float getProductProfit(LocalDate startDate, LocalDate endDate){
        List<Product> products=stockRepository.findAll();
        //for each product get the clinical price

        //multiply it with number of sale lines -x

        //multiply retail price with the number in sale lines -y

        //result=x-y
        Float productProfit=0f;
        if(!products.isEmpty()){
            for(Product product:products){
                //get service
                com.skinzoneadmin.skinzonenaturel.Entities.Service service=product.getService();
                List<Sale_Line> saleLines=saleLineRepository.findByServiceAndSale_Transaction_TransactionDateBetween(
                        service,startDate,endDate
                );
                productProfit=(product.getClinicalPrice()*saleLines.size())-(service.getRetailPrice()*saleLines.size());
            }
        }
        return productProfit;
    }
    private Float getTreatmentProfit(LocalDate startDate, LocalDate endDate){
        Float treatmentProfit=0f;
        List<Treatment> treatments=treatmentRepository.findAll();
        if(!treatments.isEmpty()){
            for(Treatment treatment:treatments){
                com.skinzoneadmin.skinzonenaturel.Entities.Service service=treatment.getService();
                List<Sale_Line> saleLines=saleLineRepository.findByServiceAndSale_Transaction_TransactionDateBetween(
                        service,startDate,endDate
                );
                treatmentProfit=service.getRetailPrice()*saleLines.size();
            }
        }
        return treatmentProfit;
    }
    /**
     * Gets the total amount for service for specific time period
     * @param service
     * @param startDate
     * @param endDate
     * @return total for service for specific date range
     */
    private Float getTotalForService(com.skinzoneadmin.skinzonenaturel.Entities.Service service,LocalDate startDate,LocalDate endDate){
        List<Sale_Line> saleLines=saleLineRepository.findByServiceAndSale_Transaction_TransactionDateBetween(service,
                startDate,endDate);
        Float total=0f;
        if(!saleLines.isEmpty()){
            for(Sale_Line saleLine:saleLines){
                total+=saleLine.getAmount();
            }
            return total;
        }
        return total;
    }
    private Float getAverageMonthlySales() {

        int year = LocalDate.now().getYear();

        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year + 1, 1, 1);

        List<Sale> sales = saleRepository
                .findAllByTransaction_TransactionDateBetween(startDate, endDate);

        if (sales.isEmpty()) {
            return 0f;
        }

        float totalSales = 0f;

        for (Sale sale : sales) {
            totalSales += sale.getSaleTotal();
        }
        //returns average for elapsed time until now
        return totalSales /  LocalDate.now().getMonthValue();
    }
    private Float getTotalSales(LocalDate startDate,LocalDate endDate){
        List<Sale> sales=saleRepository.findAllByTransaction_TransactionDateBetween(startDate,endDate);
        Float total=0f;
        if(!sales.isEmpty()){
            for(Sale sale:sales){
                total+=sale.getSaleTotal();
            }
        }
        return total;
    }
    private Float getAverageDailySales() {

        int year = LocalDate.now().getYear();

        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.now();

        List<Sale> sales = saleRepository
                .findAllByTransaction_TransactionDateBetween(startDate, endDate);

        if (sales.isEmpty()) {
            return 0f;
        }

        float totalSales = 0f;

        for (Sale sale : sales) {
            totalSales += sale.getSaleTotal();
        }

        long daysElapsed = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        return totalSales / daysElapsed;
    }
    private Map.Entry<String,Float> getHighestTreatmentCategory(LocalDate startDate, LocalDate endDate){
        List<Treatment_Category> treatmentCategories=treatmentCategoryRepository.findAll();
        Float highestCategory=0f;
        String highestCategoryName="";
        for(Treatment_Category treatmentCategory:treatmentCategories){
            //find all treatments per category
            List<Treatment> treatments=treatmentRepository.findAllTreatmentByCategory(treatmentCategory);
            Float treatmentSalesNumber=0f;
            for(Treatment treatment:treatments){
                //get service
                com.skinzoneadmin.skinzonenaturel.Entities.Service service=treatment.getService();
                //get total of service in service line
                treatmentSalesNumber+=getTotalForService(service,startDate,endDate);
            }
            if(highestCategory<treatmentSalesNumber){
                highestCategory=treatmentSalesNumber;
                highestCategoryName=treatmentCategory.getCategoryName();
            }
        }
        return  Map.entry(highestCategoryName,highestCategory);
    }
    private Integer getTotalNumberForService(com.skinzoneadmin.skinzonenaturel.Entities.Service service,LocalDate startDate,LocalDate endDate){
        List<Sale_Line> saleLines=saleLineRepository.findByServiceAndSale_Transaction_TransactionDateBetween(service,
                startDate,endDate);
        Integer total=0;
        if(!saleLines.isEmpty()){
            for(Sale_Line saleLine:saleLines){
                total++;
            }
            return total;
        }
        return total;
    }
}
