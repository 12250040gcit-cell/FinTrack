package bt.fintrack.model;
import java.time.LocalDate;
public class Transaction {
  private int id; private String title; private String category; private LocalDate date; private String type; private double amount;
  public Transaction() {}
  public Transaction(int id,String title,String category,LocalDate date,String type,double amount){this.id=id;this.title=title;this.category=category;this.date=date;this.type=type;this.amount=amount;}
  public int getId(){return id;} public void setId(int id){this.id=id;}
  public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
  public String getCategory(){return category;} public void setCategory(String category){this.category=category;}
  public LocalDate getDate(){return date;} public void setDate(LocalDate date){this.date=date;}
  public String getType(){return type;} public void setType(String type){this.type=type;}
  public double getAmount(){return amount;} public void setAmount(double amount){this.amount=amount;}
}
