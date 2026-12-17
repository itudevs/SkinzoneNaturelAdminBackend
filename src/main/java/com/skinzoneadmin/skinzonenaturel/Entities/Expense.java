package com.skinzoneadmin.skinzonenaturel.Entities;

import com.skinzoneadmin.skinzonenaturel.structures.ExpenseCategory;
import jakarta.persistence.*;

@Entity
@Table(name = "Expense")
public class Expense {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private int expenseID;

    @Column(unique = false,nullable = false)
    private String name;

    @Column(unique = false,nullable = false)
    private int quantity;
    @Column(unique = false,nullable = false)
    private Float pricePerItem;

    //category as per requirement is not needed
    //total price can be calculated on need
    @ManyToOne(cascade = CascadeType.ALL)
    private Transaction transaction;
    @Column(nullable = false,unique = false)
    private ExpenseCategory expenseCategory;
    @Column(nullable = false,unique = false)
    private Boolean deleted;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getExpenseID() {
        return expenseID;
    }


    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Float getPricePerItem() {
        return pricePerItem;
    }

    public void setPricePerItem(Float pricePerItem) {
        this.pricePerItem = pricePerItem;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }

    public ExpenseCategory getExpenseCategory() {
        return expenseCategory;
    }

    public void setExpenseCategory(ExpenseCategory expenseCategory) {
        this.expenseCategory = expenseCategory;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
