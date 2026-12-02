package com.skinzoneadmin.skinzonenaturel.Expenditure;

import com.skinzoneadmin.skinzonenaturel.Dtos.AddExpenditureDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.ExpenditureDto;
import com.skinzoneadmin.skinzonenaturel.Entities.Expense;
import com.skinzoneadmin.skinzonenaturel.Entities.Transaction;
import com.skinzoneadmin.skinzonenaturel.Entities.User;
import com.skinzoneadmin.skinzonenaturel.Repositories.TransactionRepository;
import com.skinzoneadmin.skinzonenaturel.UserManagement.UserRepository;
import com.skinzoneadmin.skinzonenaturel.structures.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ExpenditureService {
    @Autowired
    private ExpenditureRepository expenditureRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    public void saveExpenditure(AddExpenditureDto addExpenditureDto,String uiId){
        Transaction transaction = new Transaction();
        transaction.setTransactionTime(LocalTime.now());
        Optional<User> optionalUser=userRepository.findUserByFirebaseUid(uiId);
        if(optionalUser.isPresent()){
            User user=optionalUser.get();
            try{
               transaction.setUser(user);
               transaction.setTransactionDate(LocalDate.now());
               transactionRepository.save(transaction);
                Expense expense=new Expense();
                expense.setName(addExpenditureDto.name());
                expense.setQuantity(addExpenditureDto.quantity());
                expense.setPricePerItem(addExpenditureDto.price());
                expense.setTransaction(transaction);
                expense.setDeleted(false);
                expense.setExpenseCategory(addExpenditureDto.category());
                expenditureRepository.save(expense);
            }catch(Exception e){
                e.printStackTrace();
            }
        }


    }
    public List<ExpenditureDto> getExpenditures(){
        List<Expense> expenses=expenditureRepository.findAllByDeleted(false);
        if(!expenses.isEmpty()){
            List<ExpenditureDto> expenditures=new ArrayList<>();
            for(Expense expense:expenses) {
                if(!expense.getDeleted())
                expenditures.add((new ExpenditureDto(expense.getExpenseID(),expense.getName(),expense.getQuantity(),expense.getPricePerItem()
                        ,expense.getTransaction().getTransactionDate(), expense.getExpenseCategory()
                        )));
            }
            return expenditures;
        }
        return null;
    }

    public List<ExpenditureDto> getDeactivatedExpenditures(String uiId){
        Optional<User> userOptional=userRepository.findUserByFirebaseUid(uiId);
        if(userOptional.isPresent()) {
            User user=userOptional.get();
            if(!user.getRole().equals(UserRole.ADMIN) ||!user.getRole().equals(UserRole.SUPER))
                return null;
            List<Expense> expenses = expenditureRepository.findAllByDeleted(false);
            if (!expenses.isEmpty()) {
                List<ExpenditureDto> expenditures = new ArrayList<>();
                for (Expense expense : expenses) {
                    expenditures.add((new ExpenditureDto(expense.getExpenseID(), expense.getName(), expense.getQuantity(), expense.getPricePerItem()
                            , expense.getTransaction().getTransactionDate(), expense.getExpenseCategory()
                    )));
                }
                return expenditures;
            }
        }
        return null;
    }

    public boolean activateExpenditure(Integer id,String uiId){
        Optional<Expense> expense=expenditureRepository.findById(id);
            Optional<User> userOptional=userRepository.findUserByFirebaseUid(uiId);
            if(userOptional.isPresent()){
                if(userOptional.get().getRole().equals(UserRole.ADMIN)|| userOptional.get().getRole().equals(UserRole.SUPER)) {
                    if(expense.isEmpty()) return false;
                    Expense foundExpense=expense.get();
                    User user = userOptional.get();
                    //update transaction for audit trail
                    Transaction transaction = foundExpense.getTransaction();
                    transaction.setUser(user);
                    transaction.setTransactionDate(LocalDate.now());
                    transaction.setTransactionTime(LocalTime.now());
                    transactionRepository.save(transaction);
                    foundExpense.setTransaction(transaction);
                    foundExpense.setDeleted(false);
                    expenditureRepository.save(foundExpense);
                    return true;
                }
            }
        return false;

    }



    public void deleteExpenditure(Integer id,String uiId){
        Optional<Expense> expense=expenditureRepository.findById(id);
        if(expense.isPresent()){
            Expense foundExpense=expense.get();
            //update user who deleted
            Optional<User> userOptional=userRepository.findUserByFirebaseUid(uiId);
            if(userOptional.isPresent()){
                User user=userOptional.get();
                Transaction transaction=foundExpense.getTransaction();
                transaction.setUser(user);
                //update transaction for audit trail
                transaction.setTransactionDate(LocalDate.now());
                transaction.setTransactionTime(LocalTime.now());
                transactionRepository.save(transaction);
                foundExpense.setTransaction(transaction);
                foundExpense.setDeleted(true);
                expenditureRepository.save(foundExpense);
            }

        }
    }
}
