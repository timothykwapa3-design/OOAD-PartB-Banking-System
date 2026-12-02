package com.ooad.bank.model;
public record Customer(long id,String firstName,String surname,String address,String username,String employer,String employerAddress) {
    public String fullName(){return firstName+" "+surname;}
}
