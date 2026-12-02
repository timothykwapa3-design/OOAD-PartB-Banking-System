package com.ooad.bank.dao;
import com.ooad.bank.model.Customer;
import java.sql.*;import java.security.*;import java.security.spec.*;import java.util.*;import javax.crypto.SecretKeyFactory;import javax.crypto.spec.PBEKeySpec;
public class CustomerDAO {
    private final Database db;public CustomerDAO(Database db){this.db=db;}
    private static byte[] hash(String password,byte[] salt){try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(password.toCharArray(),salt,120000,256)).getEncoded();}catch(Exception e){throw new IllegalStateException(e);}}
    public Customer register(String first,String surname,String address,String username,String password,String employer,String employerAddress) throws SQLException {
        if(first.isBlank()||surname.isBlank()||address.isBlank()||username.isBlank()||password.length()<8)throw new IllegalArgumentException("Complete all required fields; password must have at least 8 characters");
        byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("INSERT INTO customers(first_name,surname,address,username,password_hash,salt,employer,employer_address) VALUES(?,?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
            p.setString(1,first);p.setString(2,surname);p.setString(3,address);p.setString(4,username);p.setString(5,Base64.getEncoder().encodeToString(hash(password,salt)));p.setString(6,Base64.getEncoder().encodeToString(salt));p.setString(7,employer);p.setString(8,employerAddress);p.executeUpdate();try(ResultSet k=p.getGeneratedKeys()){k.next();return new Customer(k.getLong(1),first,surname,address,username,employer,employerAddress);}
        }
    }
    public Customer authenticate(String username,String password) throws SQLException {
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("SELECT * FROM customers WHERE username=?")){
            p.setString(1,username);try(ResultSet r=p.executeQuery()){
                if(!r.next())return null;
                byte[] expected=Base64.getDecoder().decode(r.getString("password_hash")),salt=Base64.getDecoder().decode(r.getString("salt"));
                if(!MessageDigest.isEqual(expected,hash(password,salt)))return null;
                return new Customer(r.getLong("id"),r.getString("first_name"),r.getString("surname"),r.getString("address"),r.getString("username"),r.getString("employer"),r.getString("employer_address"));
            }
        }
    }
}
