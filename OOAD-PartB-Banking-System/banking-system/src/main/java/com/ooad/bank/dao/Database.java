package com.ooad.bank.dao;
import java.sql.*;
public class Database {
    private final String url;
    public Database(String path){url="jdbc:sqlite:"+path;}
    public Connection connect() throws SQLException {Connection c=DriverManager.getConnection(url);try(Statement s=c.createStatement()){s.execute("PRAGMA foreign_keys=ON");s.execute("PRAGMA busy_timeout=5000");}return c;}
    public void initialize() throws SQLException {try(Connection c=connect();Statement s=c.createStatement()){
        s.executeUpdate("CREATE TABLE IF NOT EXISTS customers (id INTEGER PRIMARY KEY, first_name TEXT NOT NULL, surname TEXT NOT NULL, address TEXT NOT NULL, username TEXT NOT NULL UNIQUE, password_hash TEXT NOT NULL, salt TEXT NOT NULL, employer TEXT, employer_address TEXT)");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS accounts (id INTEGER PRIMARY KEY, customer_id INTEGER NOT NULL REFERENCES customers(id), type TEXT NOT NULL CHECK(type IN ('SAVINGS','INVESTMENT','CHEQUE')), branch TEXT NOT NULL, balance TEXT NOT NULL, last_interest_month TEXT)");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS transactions (id INTEGER PRIMARY KEY, account_id INTEGER NOT NULL REFERENCES accounts(id), type TEXT NOT NULL, amount TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
    }}
}
