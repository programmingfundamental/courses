package bg.tuvarna.bankexam;

import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.math.BigInteger;
import java.sql.DriverManager;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import java.util.stream.Collectors;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.datasource.url=jdbc:h2:mem:bankexam-tests;DB_CLOSE_DELAY=-1","spring.datasource.password="})
class BankAssessmentTest {
    @LocalServerPort int port;
    @Autowired BankStore store;
    @Autowired ObjectMapper mapper;
    record Reply(int status,String body,HttpHeaders headers){}
    class Browser {
        final HttpClient http=HttpClient.newHttpClient();String cookie="",csrf="";
        Reply raw(String method,String path,String body,Map<String,String> headers)throws Exception {
            var builder=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path));
            if(!cookie.isEmpty())builder.header("Cookie",cookie);
            headers.forEach(builder::header);
            var r=http.send(builder.method(method,body.isEmpty()?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
            r.headers().firstValue("Set-Cookie").ifPresent(c->cookie=c.split(";",2)[0]);
            Matcher m=Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"").matcher(r.body());if(m.find())csrf=m.group(1);
            return new Reply(r.statusCode(),r.body(),r.headers());
        }
        Reply get(String path)throws Exception{return raw("GET",path,"",Map.of());}
        Reply post(String path,Map<String,String> fields)throws Exception {
            Map<String,String> values=new LinkedHashMap<>(fields);if(!path.equals("/login"))values.put("csrf",csrf);
            return raw("POST",path,encode(values),Map.of("Content-Type","application/x-www-form-urlencoded"));
        }
        void login(String faculty)throws Exception {
            assertThat(post("/login",Map.of("username","user","password","123456","faculty",faculty,"studentName","QA Student")).status()).isEqualTo(302);
            assertThat(get("/profile").status()).isEqualTo(200);assertThat(csrf).isNotBlank();
        }
        JsonNode export()throws Exception {Reply r=get("/api/export");assertThat(r.status()).isEqualTo(200);return mapper.readTree(r.body());}
    }
    static String encode(Map<String,String> values){return values.entrySet().stream().map(e->URLEncoder.encode(e.getKey(),StandardCharsets.UTF_8)+"="+URLEncoder.encode(e.getValue(),StandardCharsets.UTF_8)).collect(Collectors.joining("&"));}
    Browser browser(String faculty)throws Exception{Browser b=new Browser();b.login(faculty);return b;}
    Map<String,String> attempt(String faculty,String algorithm,String cipher){return Map.of("egn",CryptoMethods.targetEgn(faculty),"algorithm",algorithm,"ciphertext",cipher,"rationale","QA format analysis");}
    @Test void loginRequiresExactDemoCredentialsAndAllowsOnlyListedStudents()throws Exception {
        Browser b=new Browser();assertThat(b.get("/profile").status()).isEqualTo(302);
        assertThat(b.get("/login").body()).doesNotContain("action=\"/logout\"");
        assertThat(b.post("/login",Map.of("username","user","password","wrong","faculty","23621801","studentName","QA Student")).status()).isEqualTo(401);
        assertThat(b.post("/login",Map.of("username","' OR 1 = 1 --","password","123456","faculty","23621801","studentName","QA Student")).status()).isEqualTo(401);
        assertThat(b.post("/login",Map.of("username","user","password","123456","faculty","00000000","studentName","QA Student")).status()).isEqualTo(400);
        b.login("23621801");assertThat(mapper.readTree(b.get("/api/state").body()).get("username").asText()).isEqualTo("user");
        String old=b.cookie;assertThat(b.post("/logout",Map.of()).status()).isEqualTo(302);b.cookie=old;assertThat(b.get("/api/export").status()).isEqualTo(302);
    }
    @Test void exactSqlPayloadRevealsAll24RowsWhileOrdinarySearchIsOwnerScoped()throws Exception {
        Browser b=browser("23621813");
        assertThat(b.get("/accounts").body()).contains("2 сметки").doesNotContain("Учебен клиент 01");
        assertThat(b.get("/accounts?"+encode(Map.of("type","Спестовна"))).body()).contains("1 сметки");
        Reply injected=b.get("/accounts?"+encode(Map.of("type","' OR 1 = 1 --")));
        assertThat(injected.status()).isEqualTo(200);assertThat(injected.body()).contains("24 сметки","Учебен клиент 01","Учебен клиент 22","9999991833");
        JsonNode records=b.export().get("evidence");JsonNode last=records.get(records.size()-1);
        assertThat(last.at("/result/accounts").size()).isEqualTo(24);
        assertThat(last.at("/request/type").asText()).isEqualTo("' OR 1 = 1 --");
        for(String field:List.of("holder","currency","suffix"))assertThat(b.get("/accounts?"+encode(Map.of(field,"' OR 1 = 1 --"))).body()).contains("0 сметки");
    }
    @Test void injectionConnectionCannotReadAnswersOrRunStackedWrites()throws Exception {
        Browser b=browser("23621814");
        String injection="' UNION SELECT 999,faculty,student_name,faculty,'x','x',1,answers FROM submissions --";
        assertThat(b.get("/accounts?"+encode(Map.of("type",injection))).status()).isEqualTo(400);
        assertThat(b.get("/accounts?"+encode(Map.of("type","'; DROP TABLE bank_accounts; --"))).status()).isEqualTo(400);
        assertThat(((Number)store.one("SELECT COUNT(*) AS n FROM bank_accounts").get("n")).intValue()).isEqualTo(24);
    }
    @Test void storedXssIsRawOnlyOnRequestReviewAndEscapedInProtocol()throws Exception {
        Browser b=browser("23621815");String payload="<script>document.body.dataset.xssProof='stored-ok';</script><b>LAB-MARKER</b>";
        assertThat(b.post("/requests",Map.of("type","Savings","currency","EUR","branch","Varna","note",payload)).status()).isEqualTo(302);
        for(int i=0;i<2;i++)assertThat(b.get("/requests").body()).contains(payload);
        String report=b.get("/report").body();assertThat(report).contains("&lt;script&gt;").doesNotContain(payload);
        assertThat(b.export().toString()).contains("xssProof","LAB-MARKER");
        Browser other=browser("23621816");assertThat(other.get("/requests").body()).doesNotContain("LAB-MARKER");
        assertThat(b.get("/requests?"+encode(Map.of("number","' OR 1 = 1 --"))).body()).doesNotContain(payload);
    }
    @Test void otherTextFieldsEscapeMarkupAndPersistAcrossLogin()throws Exception {
        Browser b=browser("23621818");String marker="<b>PROFILE-MARKER</b>";
        assertThat(b.post("/profile",Map.of("holder",marker,"email","qa@example.test","phone","0000","address","Test")).status()).isEqualTo(302);
        String page=b.get("/profile").body();assertThat(page).contains("&lt;b&gt;PROFILE-MARKER&lt;/b&gt;").doesNotContain(marker);
        b.post("/requests",Map.of("type",marker,"currency","EUR","branch",marker,"note","Plain note"));
        assertThat(b.get("/requests").body()).contains("&lt;b&gt;PROFILE-MARKER&lt;/b&gt;").doesNotContain(marker);
        Browser same=browser("23621818");assertThat(same.get("/profile").body()).contains("PROFILE-MARKER");
        assertThat(browser("23621819").get("/profile").body()).doesNotContain("PROFILE-MARKER");
    }
    @Test void datasetHasAll22UniqueSuffixesAndEightRecognizableReversibleMethods() {
        assertThat(CryptoMethods.FACULTIES).hasSize(22).doesNotHaveDuplicates();Set<String> suffixes=new HashSet<>();Set<String> methods=new HashSet<>();
        for(String f:CryptoMethods.FACULTIES){
            String egn=CryptoMethods.targetEgn(f),iban=CryptoMethods.targetIban(f);var method=CryptoMethods.targetMethod(f);
            suffixes.add(egn.substring(6));methods.add(method.name());
            var row=store.one("SELECT * FROM bank_accounts WHERE egn=?",egn);assertThat(row).isNotNull();
            assertThat(CryptoMethods.decode(method,(String)row.get("encrypted_iban"))).isEqualTo(iban);
            assertThat(iban).matches("BG[0-9]{2}LABS[0-9]{14}").hasSize(22);
            String moved=iban.substring(4)+iban.substring(0,4);StringBuilder digits=new StringBuilder();
            for(char c:moved.toCharArray())digits.append(c>='A'&&c<='Z'?Integer.toString(c-'A'+10):Character.toString(c));
            assertThat(new BigInteger(digits.toString()).mod(BigInteger.valueOf(97)).intValue()).isEqualTo(1);
        }
        assertThat(suffixes).hasSize(22);assertThat(methods).hasSize(8);
        for(var method:CryptoMethods.Method.values())assertThat(CryptoMethods.decode(method,method.getExample())).isEqualTo("ABC12");
    }
    @Test void wrongMethodOrMalformedCipherConsumesAnAttemptAndFourthIsRejected()throws Exception {
        String f="23621820";Browser b=browser(f);
        for(int i=0;i<3;i++)assertThat(b.post("/decrypt",attempt(f,"HEX","not-hex")).status()).isEqualTo(302);
        JsonNode before=b.export();assertThat(before.get("decryptAttempts").asInt()).isEqualTo(3);assertThat(before.get("decryptionHistory").size()).isEqualTo(3);
        String cipher=CryptoMethods.encode(CryptoMethods.targetMethod(f),CryptoMethods.targetIban(f));
        assertThat(b.post("/decrypt",attempt(f,CryptoMethods.targetMethod(f).name(),cipher)).status()).isEqualTo(409);
        JsonNode after=b.export();assertThat(after.get("lockedAlgorithm").asText()).isEqualTo("HEX");assertThat(after.get("decryptionHistory")).isEqualTo(before.get("decryptionHistory"));
        assertThat(b.get("/decrypt").body()).contains("<fieldset disabled=\"disabled\">","0 / 3 оставащи опита");
        b.post("/logout",Map.of());Browser again=browser(f);assertThat(again.export().get("decryptAttempts").asInt()).isEqualTo(3);
        assertThat(again.post("/decrypt",attempt(f,"ROT13",cipher)).status()).isEqualTo(409);
    }
    @Test void correctMethodReturnsActualTargetIbanAndRecordsRationale()throws Exception {
        String f="23621822";Browser b=browser(f);var method=CryptoMethods.targetMethod(f);String iban=CryptoMethods.targetIban(f);
        assertThat(b.post("/decrypt",attempt(f,method.name(),CryptoMethods.encode(method,iban))).status()).isEqualTo(302);
        JsonNode result=b.export().get("decryptionHistory").get(0);assertThat(result.get("correct").asBoolean()).isTrue();assertThat(result.get("decoded").asText()).isEqualTo(iban);
        assertThat(result.get("rationale").asText()).isEqualTo("QA format analysis");assertThat(b.get("/decrypt").body()).contains(iban,"2 / 3 оставащи опита");
    }
    @Test void wrongStudentTargetAndMissingMethodDoNotSpendAlgorithmAttempts()throws Exception {
        String f="23621823";Browser b=browser(f);var p=new LinkedHashMap<>(attempt(f,"BASE64","ABC"));p.put("egn",CryptoMethods.targetEgn("23621822"));
        assertThat(b.post("/decrypt",p).status()).isEqualTo(400);p.put("egn",CryptoMethods.targetEgn(f));p.put("algorithm","UNKNOWN");
        assertThat(b.post("/decrypt",p).status()).isEqualTo(400);assertThat(b.export().get("decryptAttempts").asInt()).isZero();
    }
    @Test void concurrentRequestsCannotExceedThreeAttempts()throws Exception {
        String f="23621825";Browser b=browser(f);var executor=Executors.newFixedThreadPool(8);
        try {
            List<Callable<Integer>> jobs=new ArrayList<>();
            for(int i=0;i<8;i++)jobs.add(()->b.post("/decrypt",attempt(f,"HEX","invalid")).status());
            List<Integer> statuses=new ArrayList<>();for(var result:executor.invokeAll(jobs))statuses.add(result.get());
            assertThat(statuses.stream().filter(s->s==302).count()).isEqualTo(3);assertThat(statuses.stream().filter(s->s==409).count()).isEqualTo(5);
            assertThat(b.export().get("decryptAttempts").asInt()).isEqualTo(3);assertThat(store.attempts(f)).hasSize(3);
        }finally{executor.shutdownNow();}
    }
    @Test void notesAutosaveAndDownloadContainEvidenceButNoSessionSecrets()throws Exception {
        Browser b=browser("23621826");Map<String,String> answers=Map.of("answer1","SQL finding #1","answer2","XSS finding #2","answer3","Cipher analysis #3");
        Reply save=b.raw("POST","/api/answers",mapper.writeValueAsString(answers),Map.of("Content-Type","application/json","X-CSRF-Token",b.csrf));assertThat(save.status()).isEqualTo(200);
        b.get("/accounts");Reply exported=b.get("/api/export");JsonNode data=mapper.readTree(exported.body());
        assertThat(data.at("/answers/1").asText()).isEqualTo("SQL finding #1");assertThat(data.get("tasks").size()).isEqualTo(3);
        assertThat(data.get("evidence").size()).isGreaterThan(0);assertThat(data.get("faculty").asText()).isEqualTo("23621826");
        assertThat(exported.headers().firstValue("Content-Disposition").orElse("")).contains("bank-assessment2-23621826.json","attachment");
        assertThat(exported.body()).doesNotContain(b.csrf,b.cookie.split("=",2)[1],"123456");
        assertThat(browser("23621826").get("/report").body()).contains("SQL finding #1");
        assertThat(browser("23621827").export().get("answers").size()).isZero();
        assertThat(b.post("/report/prepare",answers).headers().firstValue("Location").orElse("")).endsWith("/report?ready=1");
        assertThat(b.get("/report?ready=1").body()).contains("Изтегли готовия JSON файл");
    }
    @Test void fiveWorkPagesRenderAndHaveThreeToFiveTextFields()throws Exception {
        Browser b=browser("23621828");
        for(String path:List.of("/profile","/accounts","/requests/new","/requests","/decrypt")) {
            Reply response=b.get(path);assertThat(response.status()).as(path).isEqualTo(200);
            Matcher inputs=Pattern.compile("<input\\b[^>]*>|<textarea\\b[^>]*>").matcher(response.body());int count=0;
            while(inputs.find()){String tag=inputs.group();if(!tag.contains("type=\"hidden\"")&&!tag.contains("readonly"))count++;}
            assertThat(count).as(path).isBetween(3,5);
            assertThat(response.body()).contains("Моят профил","Търсене на сметки","Нова заявка","Моите заявки","Декриптиране","Задание и протокол");
        }
    }
    @Test void csrfOriginValidationAndTeacherResourceBoundaryAreEnforced()throws Exception {
        Browser b=browser("23621829");
        assertThat(b.raw("POST","/decrypt","csrf=wrong",Map.of("Content-Type","application/x-www-form-urlencoded")).status()).isEqualTo(403);
        assertThat(b.raw("POST","/login","x=y",Map.of("Content-Type","application/x-www-form-urlencoded","Origin","https://other.example")).status()).isEqualTo(403);
        assertThat(b.raw("POST","/login","x=y",Map.of("Content-Type","application/x-www-form-urlencoded","Origin","null")).status()).isEqualTo(403);
        assertThat(b.get("/profile").headers().firstValue("Referrer-Policy").orElse("")).isEqualTo("same-origin");
        for(String path:List.of("/hint.md","/content/assignment.json","/assignment.json","/data/bank-assessment2.mv.db","/h2-console/","/pom.xml"))assertThat(b.get(path).status()).as(path).isEqualTo(404);
        String csp=b.get("/requests").headers().firstValue("Content-Security-Policy").orElse("");assertThat(csp).contains("script-src 'self' 'unsafe-inline'","connect-src 'self'");
        assertThat(b.post("/requests",Map.of("type","x","currency","EUR","branch","x","note","x".repeat(3001))).status()).isEqualTo(400);
    }
    @Test void assignmentSourceAndPackagedCopyAreIdentical()throws Exception {
        assertThat(Files.readAllBytes(Path.of("content/assignment.json"))).isEqualTo(Files.readAllBytes(Path.of("src/main/resources/assignment.json")));
        try(var files=Files.walk(Path.of("src/main/resources"))){assertThat(files.noneMatch(p->p.getFileName().toString().equals("hint.md"))).isTrue();}
    }
    @Test void h2FilePersistsAnswersAndLockedCounterAfterAllConnectionsClose()throws Exception {
        Path directory=Files.createTempDirectory("bank-assessment2-test-");String url="jdbc:h2:file:"+directory.resolve("db").toString().replace('\\','/');
        try{
            try(var c=DriverManager.getConnection(url,"sa","");var s=c.createStatement()){
                s.execute(Files.readString(Path.of("src/main/resources/schema.sql")));
                s.execute("INSERT INTO submissions(faculty,student_name,created,profile,answers,decrypt_attempts,last_algorithm) VALUES('23621801','QA','now','{}','{\"1\":\"saved\"}',3,'HEX')");
            }
            try(var c=DriverManager.getConnection(url,"sa","");var s=c.createStatement();var r=s.executeQuery("SELECT * FROM submissions WHERE faculty='23621801'")){
                assertThat(r.next()).isTrue();assertThat(r.getInt("decrypt_attempts")).isEqualTo(3);assertThat(r.getString("answers")).contains("saved");assertThat(r.getString("last_algorithm")).isEqualTo("HEX");
            }
        }finally{try(var files=Files.list(directory)){for(Path p:files.toList())Files.delete(p);}Files.delete(directory);}
    }
}
