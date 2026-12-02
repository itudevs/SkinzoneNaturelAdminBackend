package com.skinzoneadmin.skinzonenaturel.Expenditure;

import com.skinzoneadmin.skinzonenaturel.Dtos.AddExpenditureDto;
import com.skinzoneadmin.skinzonenaturel.Dtos.ExpenditureDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/expense")
public class ExpenditureController {
    @Autowired
    private ExpenditureService expenditureService;
    @GetMapping("/get")
    public List<ExpenditureDto> getExpenditures(){
        return expenditureService.getExpenditures();
    }
    @PostMapping("/delete/{expenseId}")
    public void deleteExpenditure(@PathVariable Integer expenseId,Authentication authentication){
        expenditureService.deleteExpenditure(expenseId,authentication.getName());
    }
    @PostMapping("/save")
    public void saveExpenditure(@RequestBody AddExpenditureDto expenditureDto, Authentication authentication){
        expenditureService.saveExpenditure(expenditureDto,authentication.getName());
    }
    @PostMapping("/activate/{expenditureId}")
    public  Boolean activateProduct(@PathVariable Integer expenditureId ,Authentication authentication){
        return expenditureService.activateExpenditure(expenditureId,authentication.getName());
    }
    @GetMapping("/expenditures")
    public List<ExpenditureDto> getDeactivatedExpenditures(Authentication authentication){
        return expenditureService.getDeactivatedExpenditures(authentication.getName());
    }
}
