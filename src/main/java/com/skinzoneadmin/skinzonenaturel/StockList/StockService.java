package com.skinzoneadmin.skinzonenaturel.StockList;

import com.skinzoneadmin.skinzonenaturel.Dtos.ProductDto;
import com.skinzoneadmin.skinzonenaturel.Entities.*;
import com.skinzoneadmin.skinzonenaturel.Repositories.ServiceRepository;
import com.skinzoneadmin.skinzonenaturel.Sales.SaleLineRepository;
import com.skinzoneadmin.skinzonenaturel.Sales.SaleRepository;
import com.skinzoneadmin.skinzonenaturel.UserManagement.UserRepository;
import com.skinzoneadmin.skinzonenaturel.structures.UserRole;
import main.java.structures.ServiceType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class StockService {
    private static final Logger log = LoggerFactory.getLogger(StockService.class);
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private  ProductCategoryRepository productCategoryRepository;
    @Autowired
    private ServiceRepository serviceRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SaleLineRepository saleLineRepository;
    private static final Logger logger=LoggerFactory.getLogger(StockService.class);
    public List<ProductDto> getProducts(){
      List<ProductDto> productDtoList=new ArrayList<>();
      List< Product> productList=stockRepository.findAll();
      for(Product product:productList){
          com.skinzoneadmin.skinzonenaturel.Entities.Service service=product.getService();
          if(service.isActive()) {
              productDtoList.add(new ProductDto(product.getProductID(), service.getName(), product.getProductCategory().getProductCategoryName(),
                      product.getQuantity(), service.getRetailPrice(), product.getClinicalPrice(), product.getDateReceived()));
          }
      }
      return productDtoList;
    }
    public Boolean activateProduct(Integer productId,String uiId){
        Optional<User> userOptional=userRepository.findUserByFirebaseUid(uiId);

        if(userOptional.isPresent()){
            User user=userOptional.get();
            if(user.getRole().equals(UserRole.ADMIN) || user.getRole().equals(UserRole.SUPER)){
                Optional<Product> treatment=stockRepository.findById(productId);
                if(treatment.isPresent()){
                    com.skinzoneadmin.skinzonenaturel.Entities.Service service=treatment.get().getService();
                    service.setActive(true);
                    serviceRepository.save(service);
                    return true;
                }
            }
        }
        return false;
    }
    public List<ProductDto> getDeactivatedProducts(String uiId){
        Optional<User> userOptional=userRepository.findUserByFirebaseUid(uiId);
        if(userOptional.isPresent()) {
            User user=userOptional.get();
            if (!user.getRole().equals(UserRole.ADMIN) &&
                    !user.getRole().equals(UserRole.SUPER)) {

                return null;
            }
            List<ProductDto> productDtoList = new ArrayList<>();
            List<Product> productList = stockRepository.findAll();
            for (Product product : productList) {
                com.skinzoneadmin.skinzonenaturel.Entities.Service service = product.getService();
                if (!service.isActive()) {
                    productDtoList.add(new ProductDto(product.getProductID(), service.getName(), product.getProductCategory().getProductCategoryName(),
                            product.getQuantity(), service.getRetailPrice(), product.getClinicalPrice(), product.getDateReceived()));
                }
            }
            return productDtoList;
        }
        return null;
    }

    private Float getTotalForService(com.skinzoneadmin.skinzonenaturel.Entities.Service service, LocalDate startDate, LocalDate endDate){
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

    public Map<String,Float> getProductSalesPerCategory(LocalDate startDate, LocalDate endDate){
        Map<String,Float> productSalesPerCategory = new HashMap<>();
        List<Product_Category> productCategories=productCategoryRepository.findAll();
        for(Product_Category productCategory:productCategories){
            //find all treatments per category
            List<Product> products=stockRepository.findAllProductByProductCategory(productCategory);
            Float productSales=0f;
            for(Product product:products){
                //get service
                com.skinzoneadmin.skinzonenaturel.Entities.Service service=product.getService();
                //get total of service in service line
                productSales+=getTotalForService(service,startDate,endDate);
            }
            productSalesPerCategory.put(productCategory.getProductCategoryName(),productSales);
        }
        return  productSalesPerCategory;
    }
    public ProductDto updateProductById(ProductDto productDto,String uiId){
        Optional<Product> product=stockRepository.findById(productDto.id());
        Optional<User> user=userRepository.findUserByFirebaseUid(uiId);
        if(user.isPresent()) {
            if (!user.get().getRole().equals(UserRole.ADMIN) &&
                    !user.get().getRole().equals(UserRole.SUPER)) {

                return null;
            }
            if (product.isPresent()) {
                try {
                    Product foundProduct = product.get();
                    com.skinzoneadmin.skinzonenaturel.Entities.Service service = foundProduct.getService();
                    service.setName(productDto.name());
                    service.setRetailPrice(productDto.retailPrice());
                    user.ifPresent(service::setUserUpdated);
                    service.setUpdated(LocalDateTime.now());
                    serviceRepository.save(service);
                    foundProduct.setService(service);
                    foundProduct.setClinicalPrice(productDto.clinicalPrice());
                    Optional<Product_Category> productCategory = productCategoryRepository.findByProductCategoryName(productDto.category());
                    if (productCategory.isPresent()) {
                        foundProduct.setProductCategory(productCategory.get());
                        foundProduct.setQuantity(productDto.amountAvailable());
                        foundProduct.setDateReceived(productDto.dateReceived());
                    } else {
                        logger.error("Could not find product category");
                        return null;
                    }
                    stockRepository.save(foundProduct);
                    return productDto;
                } catch (Exception e) {
                    //Development
                    e.printStackTrace();
                    return null;
                }
            }

        }
        return null;
    }
    public Boolean increaseQuantity(Integer quantityAddition,Integer productId,String uiId){
        Optional<Product> product=stockRepository.findById(productId);
        Optional<User> userOptional=userRepository.findUserByFirebaseUid(uiId);

            if (product.isPresent()) {
                try {
                    Product foundProduct = product.get();
                    com.skinzoneadmin.skinzonenaturel.Entities.Service service = foundProduct.getService();
                    userOptional.ifPresent(service::setUserUpdated);
                    service.setUpdated(LocalDateTime.now());
                    serviceRepository.save(service);
                    foundProduct.setService(service);
                    foundProduct.setQuantity(foundProduct.getQuantity()+quantityAddition);
                    stockRepository.save(foundProduct);
                    return true;
                } catch (Exception e) {
                    //Development
                   logger.error("Product Quantity Error"+e.getMessage());
                    return false;
                }


        }
        return false;
    }
    public Boolean deleteProductById(Integer productId,String uiId){
      Optional<Product> product=stockRepository.findById(productId);
      Optional<User>  userOptional=userRepository.findUserByFirebaseUid(uiId);
      if(product.isPresent()){
          com.skinzoneadmin.skinzonenaturel.Entities.Service service=product.get().getService();
          service.setActive(false);
          service.setUpdated(LocalDateTime.now());
          userOptional.ifPresent(service::setUserUpdated);
          serviceRepository.save(service);
          return true;
      }else{
          return false;
      }
    }
    public ProductDto addProduct(ProductDto productDto,String uiid){

        Optional<com.skinzoneadmin.skinzonenaturel.Entities.Service> service=serviceRepository.findServiceByName(productDto.name());
        if(service.isEmpty()){
            com.skinzoneadmin.skinzonenaturel.Entities.Service newService=new com.skinzoneadmin.skinzonenaturel.Entities.Service();
            System.out.println("Name"+productDto.name());
            newService.setName(productDto.name());
            newService.setRetailPrice(productDto.retailPrice());
            newService.setType(ServiceType.PRODUCT);
            newService.setDiscount(0.0F);
            newService.setActive(true);
            newService.setCreated(LocalDateTime.now());
            Optional<User> userOptional=userRepository.findUserByFirebaseUid(uiid);
            userOptional.ifPresent(newService::setUserCreated);
            newService.setUserUpdated(null);
            newService.setUpdated(null);
            serviceRepository.save(newService);
            Product newProduct=new Product();
            newProduct.setService(newService);
            newProduct.setQuantity(productDto.amountAvailable());
            newProduct.setDateReceived(productDto.dateReceived());
            newProduct.setClinicalPrice(productDto.clinicalPrice());
            Optional<Product_Category> productCategory=productCategoryRepository.findByProductCategoryName(productDto.category());

            if(productCategory.isPresent()){
                newProduct.setProductCategory(productCategory.get());
                stockRepository.save(newProduct);
            }else{
                return null;
            }

            return productDto;
        }
        return null;
    }
    public Boolean addProductCategory(String productCategoryName){
        Optional<Product_Category> productCategory=productCategoryRepository.findByProductCategoryName(productCategoryName);
        if(productCategory.isEmpty()){
            Product_Category newProductCategory=new Product_Category();
            newProductCategory.setProductCategoryName(productCategoryName);
            productCategoryRepository.save(newProductCategory);
            return true;
        }else{
            return false;
        }
    }
    public List<String> getProductCategories(){
        List<String> productCategories=new ArrayList<>();
        List< Product_Category> productCategoryList=productCategoryRepository.findAll();
        for(Product_Category productCategory:productCategoryList){
            productCategories.add(productCategory.getProductCategoryName());
        }
        return productCategories;
    }
}
