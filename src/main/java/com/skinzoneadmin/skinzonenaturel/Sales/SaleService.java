package com.skinzoneadmin.skinzonenaturel.Sales;

import com.skinzoneadmin.skinzonenaturel.Dtos.ClientFormDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.ProductListDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.SaleDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.TreatmentListDto;
import com.skinzoneadmin.skinzonenaturel.Entities.*;
import com.skinzoneadmin.skinzonenaturel.Repositories.TransactionRepository;
import com.skinzoneadmin.skinzonenaturel.StockList.StockRepository;
import com.skinzoneadmin.skinzonenaturel.TreatmentList.TreatmentRepository;
import com.skinzoneadmin.skinzonenaturel.UserManagement.UserRepository;
import main.java.structures.VisitType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SaleService {
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ClientFormRepository clientFormRepository;
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private TreatmentRepository treatmentRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SaleRepository saleRepository;
  public ClientFormDto saveClientForm(ClientFormDto clientFormDto) {
      ClientForm newClientForm = new ClientForm();
      //find client
      Optional<Client> client=clientRepository.findByEmail(clientFormDto.client().email());
      if(client.isPresent()) {
          Client foundClient=client.get();
          newClientForm.setClient(foundClient);
          newClientForm.setDate(clientFormDto.date());
          newClientForm.setTime(clientFormDto.time());
          newClientForm.setAnswers(clientFormDto.answers());
          newClientForm.setTodayTreatmentGoal(clientFormDto.todayTreatmentGoal());
          clientFormRepository.save(newClientForm);
          return clientFormDto;
      }else{
          return null;
      }
  }
  public List<TreatmentListDto> getTreatmentList() {
      List<Treatment> treatments=treatmentRepository.findAll();
      List<TreatmentListDto>  treatmentListDtos=new ArrayList<>();
      if(!treatments.isEmpty()){
          //mapping
          for(Treatment treatment:treatments){
              com.skinzoneadmin.skinzonenaturel.Entities.Service service=treatment.getService();
              treatmentListDtos.add(new TreatmentListDto(treatment.getId(),service.getName()));
          }
          return treatmentListDtos;
      }
      return null;
  }
  public List<ProductListDto> getProductList() {
      List<Product> products=stockRepository.findAll();
      List<ProductListDto>  productListDto=new ArrayList<>();
      if(!products.isEmpty()){
          //mapping
          for(Product product:products){
              com.skinzoneadmin.skinzonenaturel.Entities.Service service=product.getService();
              productListDto.add(new ProductListDto(product.getProductID(),service.getName()));
          }
          return productListDto;
      }
      return null;
  }
  public void saveSale(SaleDto saleDto,String uiId){
      Sale newSale=new Sale();
      Transaction transaction=new Transaction();
      transaction.setTransactionDate(LocalDate.now());
      transaction.setTransactionTime(LocalTime.now());
      Optional<User> user=userRepository.findUserByFirebaseUid(uiId);
      user.ifPresent(transaction::setUser);
      try {
          transactionRepository.save(transaction);
          newSale.setTransaction(transaction);
          newSale.setVisitType(clientBookingOrConsultation(saleDto.client().email()));
          newSale.setSaleTotal(saleDto.saleTotal());
          newSale.setSaleTotal(saleDto.saleTotal());

      }catch (Exception e){
          e.printStackTrace();

      }
  }
  private main.java.structures.VisitType clientBookingOrConsultation(String email){
      //check sale table if sale with client x exists

          if(saleRepository.findByClient_Email(email).isPresent()){
              return VisitType.BOOKING;
          }else{
              return VisitType.CONSULTATION;
          }

  }
}
