package com.skinzoneadmin.skinzonenaturel.Entities;

import main.java.structures.ServiceType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="Service")
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int serviceID;

    @Column(unique=false, nullable=false)
    private String name;
    @Column(unique=false, nullable=false)
    private Float discount;

    @Column(unique=false, nullable=false)
    private Float retailPrice;

    @Column(unique=false, nullable=false)
    private ServiceType type;
    @Column(unique=false, nullable=false)
    private boolean active=true;
    //for audit trail purposes
    @ManyToOne(cascade = CascadeType.ALL)
    private User userCreated;

    @ManyToOne(cascade = CascadeType.DETACH)
    private User userUpdated;

    @Column(unique=false, nullable=true)
    private LocalDateTime created;

    @Column(unique=false, nullable=true)
    private LocalDateTime updated;

    public LocalDateTime getUpdated() {
        return updated;
    }

    public void setUpdated(LocalDateTime updated) {
        this.updated = updated;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    public User getUserUpdated() {
        return userUpdated;
    }

    public void setUserUpdated(User userUpdated) {
        this.userUpdated = userUpdated;
    }

    public User getUserCreated() {
        return userCreated;
    }

    public void setUserCreated(User userCreated) {
        this.userCreated = userCreated;
    }

    public int getServiceID() {
        return serviceID;
    }



    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Float getDiscount() {
        return discount;
    }

    public void setDiscount(Float discount) {
        this.discount = discount;
    }

    public Float getRetailPrice() {
        return retailPrice;
    }

    public void setRetailPrice(Float retailPrice) {
        this.retailPrice = retailPrice;
    }

    public ServiceType getType() {
        return type;
    }

    public void setType(ServiceType type) {
        this.type = type;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
