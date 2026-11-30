package bt.fintrack.storage;
import java.io.*;import java.nio.charset.StandardCharsets;import java.nio.file.*;import java.time.LocalDate;import java.util.*;import bt.fintrack.model.Transaction;import org.springframework.stereotype.Component;
/** CSV persistence. File is created under ./data/transactions.csv when the app runs. */
@Component public class CsvStorage {
 private final Path file=Paths.get("data","transactions.csv");
 public List<Transaction> load(){List<Transaction> out=new ArrayList<>();if(!Files.exists(file))return out;try(BufferedReader br=Files.newBufferedReader(file,StandardCharsets.UTF_8)){String line;boolean first=true;while((line=br.readLine())!=null){if(first){first=false;continue;}List<String> p=parse(line);if(p.size()!=6)continue;try{String type = p.get(4).equalsIgnoreCase("income") ? "Income" : "Expense"; out.add(new Transaction(Integer.parseInt(p.get(0)),p.get(1),p.get(2),LocalDate.parse(p.get(3)),type,Double.parseDouble(p.get(5))));}catch(Exception ignored){}}}catch(IOException e){throw new RuntimeException("Could not read CSV storage",e);}return out;}
 public void save(List<Transaction> ts){try{Files.createDirectories(file.getParent());try(BufferedWriter bw=Files.newBufferedWriter(file,StandardCharsets.UTF_8)){bw.write("id,title,category,date,type,amount\n");for(Transaction t:ts)bw.write(t.getId()+","+quote(t.getTitle())+","+quote(t.getCategory())+","+t.getDate()+","+t.getType()+","+t.getAmount()+"\n");}}catch(IOException e){throw new RuntimeException("Could not save CSV storage",e);}}
 private String quote(String s){return "\""+s.replace("\"","\"\"")+"\"";}
 private List<String> parse(String s){List<String> out=new ArrayList<>();StringBuilder b=new StringBuilder();boolean q=false;for(int i=0;i<s.length();i++){char c=s.charAt(i);if(c=='"'){if(q&&i+1<s.length()&&s.charAt(i+1)=='"'){b.append('"');i++;}else q=!q;}else if(c==','&&!q){out.add(b.toString());b.setLength(0);}else b.append(c);}out.add(b.toString());return out;}
}
