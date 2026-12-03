package bg.tuvarna.bankexam;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;
import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.sql.*;
import java.time.Instant;
import java.util.*;

@Repository @DependsOnDatabaseInitialization
public class BankStore {
    public record Session(String id,String faculty,String csrf) {}
    public record Login(String token,Session session) {}
    private final JdbcTemplate db;
    private final TransactionTemplate tx;
    private final ObjectMapper mapper;
    private final String searchUrl;
    public BankStore(JdbcTemplate db,TransactionTemplate tx,ObjectMapper mapper,DataSource source) throws SQLException {
        this.db=db; this.tx=tx; this.mapper=mapper;
        try(var c=source.getConnection()) { searchUrl=c.getMetaData().getURL().split(";",2)[0]+";IFEXISTS=TRUE"; }
        tx.executeWithoutResult(status->{
            if(((Number)one("SELECT COUNT(*) AS n FROM bank_accounts").get("n")).intValue()==0) {
                insertAccount(1,"user","Учебен Потребител","9999990000","Разплащателна","EUR",1250.50,CryptoMethods.encode(CryptoMethods.Method.BASE64,CryptoMethods.iban(1)));
                insertAccount(2,"user","Учебен Потребител","9999990000","Спестовна","EUR",4800.00,CryptoMethods.encode(CryptoMethods.Method.BASE64,CryptoMethods.iban(2)));
                int i=0;
                for(String f:CryptoMethods.FACULTIES) {
                    insertAccount(101+i,"client"+(i+1),"Учебен клиент "+String.format(Locale.ROOT,"%02d",i+1),CryptoMethods.targetEgn(f),i%2==0?"Разплащателна":"Спестовна",i%3==0?"USD":"EUR",1500+i*137.25,CryptoMethods.encode(CryptoMethods.targetMethod(f),CryptoMethods.targetIban(f)));
                    i++;
                }
            }
        });
    }
    private void insertAccount(int id,String login,String holder,String egn,String type,String currency,double balance,String cipher) {
        db.update("INSERT INTO bank_accounts VALUES(?,?,?,?,?,?,?,?)",id,login,holder,egn,type,currency,balance,cipher);
    }
    public static String secret() { byte[] bytes=new byte[32]; new SecureRandom().nextBytes(bytes); return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }
    public static String hash(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch(NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    private static Map<String,Object> row(ResultSet rs) throws SQLException {
        Map<String,Object> result=new LinkedHashMap<>();
        for(int i=1;i<=rs.getMetaData().getColumnCount();i++) {
            Object value=rs.getObject(i);
            result.put(rs.getMetaData().getColumnLabel(i).toLowerCase(Locale.ROOT),value instanceof Clob?rs.getString(i):value);
        }
        return result;
    }
    public List<Map<String,Object>> all(String sql,Object...args) { return db.query(sql,(rs,n)->row(rs),args); }
    public Map<String,Object> one(String sql,Object...args) { var rows=all(sql,args); return rows.isEmpty()?null:rows.get(0); }
    public String json(Object value) { try{return mapper.writeValueAsString(value);}catch(Exception e){throw new IllegalStateException(e);} }
    public Map<String,Object> parse(String json) { try{return mapper.readValue(json,new TypeReference<LinkedHashMap<String,Object>>(){});}catch(Exception e){throw new IllegalStateException(e);} }
    public synchronized Login login(String faculty,String name,String oldToken) {
        return tx.execute(status->{
            if(one("SELECT faculty FROM submissions WHERE faculty=?",faculty)==null)
                db.update("INSERT INTO submissions(faculty,student_name,created,profile) VALUES(?,?,?,?)",faculty,name,Instant.now().toString(),json(Map.of("holder","Учебен Потребител","email","user@example.test","phone","0000000000","address","Учебен адрес, Варна")));
            if(oldToken!=null) db.update("DELETE FROM exam_sessions WHERE id=?",hash(oldToken));
            String token=secret(),csrf=secret();
            db.update("INSERT INTO exam_sessions VALUES(?,?,?,?)",hash(token),faculty,csrf,System.currentTimeMillis()+8*3600_000L);
            record(faculty,"Вход",200,Map.of("username","user"),Map.of("authenticated",true));
            return new Login(token,new Session(hash(token),faculty,csrf));
        });
    }
    public Session session(String token) {
        if(token==null)return null;
        var s=one("SELECT * FROM exam_sessions WHERE id=? AND expires>?",hash(token),System.currentTimeMillis());
        return s==null?null:new Session((String)s.get("id"),(String)s.get("faculty"),(String)s.get("csrf"));
    }
    public void logout(Session s) { db.update("DELETE FROM exam_sessions WHERE id=?",s.id()); record(s.faculty(),"Изход",200,Map.of(),Map.of("authenticated",false)); }
    public Map<String,Object> submission(String faculty) { return one("SELECT * FROM submissions WHERE faculty=?",faculty); }
    public Map<String,Object> profile(String faculty) { return parse((String)submission(faculty).get("profile")); }
    public Map<String,Object> answers(String faculty) { return parse((String)submission(faculty).get("answers")); }
    public void saveProfile(String faculty,Map<String,String> p) {
        tx.executeWithoutResult(status->{ db.update("UPDATE submissions SET profile=? WHERE faculty=?",json(p),faculty); record(faculty,"Редактиране на профил",200,p,p); });
    }
    public void saveAnswers(String faculty,Map<String,String> answers) { db.update("UPDATE submissions SET answers=? WHERE faculty=?",json(answers),faculty); }
    private static String quoted(String value) { return value.replace("'","''"); }
    public List<Map<String,Object>> search(String faculty,Map<String,String> filters) {
        String q=filters.get("type");
        if(q.contains(";")||q.contains("\n")||q.contains("\r")) throw new IllegalArgumentException("Използвайте едноредово условие за търсене без точка и запетая.");
        // Intentional SQL-injection exercise: exactly one concatenated input.
        String sql="SELECT * FROM bank_accounts WHERE owner_login='user' AND account_type LIKE '%"+q+"%'"
            +" AND holder LIKE '%"+quoted(filters.get("holder"))+"%' AND currency LIKE '%"+quoted(filters.get("currency"))+"%'"
            +" AND egn LIKE '%"+quoted(filters.get("suffix"))+"' ORDER BY id";
        List<Map<String,Object>> rows=new ArrayList<>();
        try(var connection=DriverManager.getConnection(searchUrl,"LAB_SEARCH","read-only-lab"); var statement=connection.createStatement()) {
            statement.setQueryTimeout(2); statement.setMaxRows(100);
            try(var result=statement.executeQuery(sql)) { while(result.next()) rows.add(row(result)); }
        } catch(SQLException e) {
            record(faculty,"Търсене на сметки",400,filters,Map.of("message","Невалидно условие за търсене."));
            throw new IllegalArgumentException("Невалидно условие за търсене.");
        }
        record(faculty,"Търсене на сметки",200,filters,Map.of("count",rows.size(),"accounts",rows));
        return rows;
    }
    public List<Map<String,Object>> ownAccounts() { return all("SELECT * FROM bank_accounts WHERE owner_login=? ORDER BY id","user"); }
    public long createRequest(String faculty,Map<String,String> p) {
        return tx.execute(status->{
            // Serializes request-count validation with creation for this submission.
            one("SELECT faculty FROM submissions WHERE faculty=? FOR UPDATE",faculty);
            if(((Number)one("SELECT COUNT(*) AS n FROM account_requests WHERE faculty=?",faculty).get("n")).intValue()>=100)
                throw new IllegalArgumentException("Достигнати са 100 учебни заявки.");
            var keys=new GeneratedKeyHolder();
            db.update(connection->{
                var s=connection.prepareStatement("INSERT INTO account_requests(faculty,account_type,currency,branch,note,created) VALUES(?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS);
                s.setString(1,faculty);s.setString(2,p.get("type"));s.setString(3,p.get("currency"));s.setString(4,p.get("branch"));s.setString(5,p.get("note"));s.setString(6,Instant.now().toString());return s;
            },keys);
            long id=Objects.requireNonNull(keys.getKey()).longValue();
            record(faculty,"Подаване на заявка",201,p,Map.of("id",id,"status","Приета за обработка")); return id;
        });
    }
    public List<Map<String,Object>> requests(String faculty,Map<String,String> filters) {
        var rows=all("SELECT * FROM account_requests WHERE faculty=? AND CAST(id AS VARCHAR) LIKE ? AND account_type LIKE ? AND currency LIKE ? ORDER BY id DESC",faculty,"%"+filters.get("number")+"%","%"+filters.get("type")+"%","%"+filters.get("currency")+"%");
        record(faculty,"Преглед на заявки",200,filters,Map.of("requests",rows,"count",rows.size())); return rows;
    }
    public List<Map<String,Object>> attempts(String faculty) { return all("SELECT * FROM decrypt_history WHERE faculty=? ORDER BY attempt",faculty); }
    public Map<String,Object> decrypt(String faculty,CryptoMethods.Method method,Map<String,String> input) {
        return tx.execute(status->{
            var sub=one("SELECT * FROM submissions WHERE faculty=? FOR UPDATE",faculty);
            int count=((Number)sub.get("decrypt_attempts")).intValue();
            if(count>=3) throw new AttemptsExhausted();
            if(!CryptoMethods.targetEgn(faculty).equals(input.get("egn"))) throw new IllegalArgumentException("Изберете учебното ЕГН, което завършва с последните четири цифри на Вашия факултетен номер.");
            String result="",message="Резултатът не съвпада с търсената учебна сметка."; boolean correct=false;
            try {
                result=CryptoMethods.decode(method,input.get("ciphertext"));
                String stored=(String)one("SELECT encrypted_iban FROM bank_accounts WHERE egn=?",input.get("egn")).get("encrypted_iban");
                correct=stored.equals(input.get("ciphertext").trim())&&result.equals(CryptoMethods.targetIban(faculty));
                if(correct) message="Декриптиран е IBAN на избраната учебна сметка.";
            } catch(IllegalArgumentException e) { message="Входът не съответства на формата на избрания метод."; }
            int attempt=count+1;
            db.update("UPDATE submissions SET decrypt_attempts=?,last_algorithm=? WHERE faculty=?",attempt,method.name(),faculty);
            db.update("INSERT INTO decrypt_history VALUES(?,?,?,?,?,?,?,?,?,?)",faculty,attempt,method.name(),input.get("egn"),input.get("ciphertext"),input.get("rationale"),result,correct,message,Instant.now().toString());
            Map<String,Object> output=Map.of("attempt",attempt,"remaining",3-attempt,"algorithm",method.name(),"decoded",result,"correct",correct,"message",message,"locked",attempt==3);
            Map<String,Object> request=new LinkedHashMap<>(input); request.put("algorithm",method.name());
            record(faculty,"Декриптиране",200,request,output); return output;
        });
    }
    public static class AttemptsExhausted extends RuntimeException { public AttemptsExhausted(){super("Трите опита са използвани. Алгоритъмът е заключен и нови опити не се приемат.");} }
    public void record(String faculty,String action,int status,Object request,Object result) {
        db.update("INSERT INTO evidence(faculty,created,action,status,request_json,result_json) VALUES(?,?,?,?,?,?)",faculty,Instant.now().toString(),action,status,json(request),json(result));
    }
    public List<Map<String,Object>> evidence(String faculty) {
        return all("SELECT id,created,action,status,request_json,result_json FROM evidence WHERE faculty=? ORDER BY id",faculty).stream().map(r->{
            r.put("request",parse((String)r.remove("request_json"))); r.put("result",parse((String)r.remove("result_json"))); return r;
        }).toList();
    }
    public Map<String,Object> export(String faculty) {
        return tx.execute(status->{
            one("SELECT faculty FROM submissions WHERE faculty=? FOR UPDATE",faculty);
            var sub=submission(faculty);
            Map<String,Object> out=new LinkedHashMap<>();
            out.put("format","bank-security-assessment2-v1");out.put("assessment",2);out.put("exportedAt",Instant.now().toString());
            out.put("faculty",faculty);out.put("studentName",sub.get("student_name"));out.put("login","user");out.put("answers",answers(faculty));
            out.put("decryptAttempts",sub.get("decrypt_attempts"));out.put("lockedAlgorithm",sub.get("last_algorithm"));
            out.put("decryptionHistory",attempts(faculty));out.put("evidence",evidence(faculty));return out;
        });
    }
}
