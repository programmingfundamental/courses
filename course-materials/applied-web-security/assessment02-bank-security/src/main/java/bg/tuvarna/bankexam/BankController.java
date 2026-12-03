package bg.tuvarna.bankexam;

import jakarta.servlet.http.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

@Controller
public class BankController {
    private final BankStore store;
    private final Map<String,Object> assignment;
    public BankController(BankStore store) throws java.io.IOException {
        this.store=store;
        try(var in=new ClassPathResource("assignment.json").getInputStream()){ assignment=store.parse(new String(in.readAllBytes(),StandardCharsets.UTF_8)); }
    }
    private static String token(HttpServletRequest request) {
        if(request.getCookies()!=null) for(Cookie c:request.getCookies()) if(c.getName().equals("bank_exam2"))return c.getValue();
        return null;
    }
    private BankStore.Session requireSession(HttpServletRequest request) {
        var s=store.session(token(request)); if(s==null)throw new LoginRequired();return s;
    }
    private BankStore.Session verify(HttpServletRequest request,String csrf) {
        var s=requireSession(request);if(!s.csrf().equals(csrf))throw new Forbidden();return s;
    }
    private static String text(Map<String,String> p,String key,int min,int max) {
        String s=p.getOrDefault(key,"");
        if(s.length()<min||s.length()>max||(min>0&&s.isBlank()))throw new IllegalArgumentException("Проверете полето „"+key+"“: допустими са "+min+"–"+max+" знака.");return s;
    }
    private static Map<String,String> filters(Map<String,String> p,String... keys) {
        Map<String,String> out=new LinkedHashMap<>();for(String key:keys)out.put(key,text(p,key,0,180));return out;
    }
    private void cookie(HttpServletRequest req,HttpServletResponse res,String value,long seconds) {
        res.addHeader(HttpHeaders.SET_COOKIE,ResponseCookie.from("bank_exam2",value).httpOnly(true).secure(req.isSecure()).sameSite("Strict").path("/").maxAge(Duration.ofSeconds(seconds)).build().toString());
    }
    @ModelAttribute void common(HttpServletRequest req,Model model) {
        var s=store.session(token(req));
        model.addAttribute("active",req.getRequestURI());model.addAttribute("examSession",s);model.addAttribute("assignment",assignment);
        if(s!=null){ model.addAttribute("student",store.submission(s.faculty()));model.addAttribute("csrf",s.csrf()); }
    }
    @GetMapping("/health") @ResponseBody public Map<String,String> health() { store.one("SELECT 1 AS n");return Map.of("status","UP"); }
    @GetMapping("/login") String loginPage(HttpServletRequest req,Model model) {
        if(store.session(token(req))!=null)return "redirect:/profile";
        model.addAttribute("faculties",CryptoMethods.FACULTIES);return "login";
    }
    @PostMapping("/login") String login(@RequestParam Map<String,String> p,HttpServletRequest req,HttpServletResponse res,Model model) {
        String username=text(p,"username",1,40),password=text(p,"password",1,100),faculty=text(p,"faculty",8,8),name=text(p,"studentName",2,100).trim();
        if(!username.equals("user")||!password.equals("123456")){
            res.setStatus(401);model.addAttribute("error","Невалидни данни за вход.");model.addAttribute("faculties",CryptoMethods.FACULTIES);return "login";
        }
        if(!CryptoMethods.FACULTIES.contains(faculty))throw new IllegalArgumentException("Факултетният номер не е включен в това контролно.");
        var login=store.login(faculty,name,token(req));cookie(req,res,login.token(),8*3600);return "redirect:/profile";
    }
    @PostMapping("/logout") String logout(@RequestParam String csrf,HttpServletRequest req,HttpServletResponse res) {
        store.logout(verify(req,csrf));cookie(req,res,"",0);return "redirect:/login";
    }
    @GetMapping({"/","/profile"}) String profile(HttpServletRequest req,Model model) {
        var s=requireSession(req);model.addAttribute("profile",store.profile(s.faculty()));model.addAttribute("accounts",store.ownAccounts());return "profile";
    }
    @PostMapping("/profile") String saveProfile(@RequestParam Map<String,String> p,HttpServletRequest req) {
        var s=verify(req,p.get("csrf"));
        Map<String,String> profile=Map.of("holder",text(p,"holder",1,100),"email",text(p,"email",0,120),"phone",text(p,"phone",0,30),"address",text(p,"address",0,200));
        store.saveProfile(s.faculty(),profile);return "redirect:/profile?saved=1";
    }
    @GetMapping("/accounts") String accounts(@RequestParam Map<String,String> p,HttpServletRequest req,HttpServletResponse res,Model model) {
        var s=requireSession(req);var f=filters(p,"type","holder","currency","suffix");model.addAttribute("filters",f);
        try{model.addAttribute("accounts",store.search(s.faculty(),f));}
        catch(IllegalArgumentException e){res.setStatus(400);model.addAttribute("accounts",List.of());model.addAttribute("searchError",e.getMessage());}
        return "accounts";
    }
    @GetMapping("/requests/new") String newRequest(HttpServletRequest req) {requireSession(req);return "new-request";}
    @PostMapping("/requests") String createRequest(@RequestParam Map<String,String> p,HttpServletRequest req) {
        var s=verify(req,p.get("csrf"));
        var data=Map.of("type",text(p,"type",1,80),"currency",text(p,"currency",1,8),"branch",text(p,"branch",1,120),"note",text(p,"note",1,3000));
        store.createRequest(s.faculty(),data);return "redirect:/requests";
    }
    @GetMapping("/requests") String requests(@RequestParam Map<String,String> p,HttpServletRequest req,Model model) {
        var s=requireSession(req);var f=filters(p,"number","type","currency");
        model.addAttribute("filters",f);model.addAttribute("requests",store.requests(s.faculty(),f));return "requests";
    }
    @GetMapping("/decrypt") String decryptPage(HttpServletRequest req,Model model) {
        var s=requireSession(req);var sub=store.submission(s.faculty());var history=store.attempts(s.faculty());
        model.addAttribute("methods",CryptoMethods.Method.values());model.addAttribute("history",history);
        model.addAttribute("last",history.isEmpty()?Map.of("egn","","ciphertext","","rationale",""):history.get(history.size()-1));
        model.addAttribute("remaining",3-((Number)sub.get("decrypt_attempts")).intValue());return "decrypt";
    }
    @PostMapping("/decrypt") String decrypt(@RequestParam Map<String,String> p,HttpServletRequest req) {
        var s=verify(req,p.get("csrf"));CryptoMethods.Method method;
        try{method=CryptoMethods.Method.valueOf(p.getOrDefault("algorithm",""));}catch(IllegalArgumentException e){throw new IllegalArgumentException("Изберете един от осемте метода.");}
        var data=Map.of("egn",text(p,"egn",10,10),"ciphertext",text(p,"ciphertext",1,1000),"rationale",text(p,"rationale",1,500));
        store.decrypt(s.faculty(),method,data);return "redirect:/decrypt";
    }
    @GetMapping("/report") String report(@RequestParam(defaultValue="0") String ready,HttpServletRequest req,Model model) {
        var s=requireSession(req);model.addAttribute("answers",store.answers(s.faculty()));model.addAttribute("evidence",store.evidence(s.faculty()));
        model.addAttribute("ready",ready.equals("1"));model.addAttribute("history",store.attempts(s.faculty()));return "report";
    }
    private Map<String,String> answerInput(Map<String,String> p) {
        Map<String,String> answers=new LinkedHashMap<>();for(int n=1;n<=3;n++)answers.put(Integer.toString(n),text(p,"answer"+n,0,8000));return answers;
    }
    @PostMapping("/report/prepare") String prepare(@RequestParam Map<String,String> p,HttpServletRequest req) {
        var s=verify(req,p.get("csrf"));store.saveAnswers(s.faculty(),answerInput(p));return "redirect:/report?ready=1";
    }
    @PostMapping("/api/answers") @ResponseBody Map<String,Object> autosave(@RequestBody Map<String,String> p,@RequestHeader(name="X-CSRF-Token",defaultValue="") String csrf,HttpServletRequest req) {
        var s=verify(req,csrf);store.saveAnswers(s.faculty(),answerInput(p));return Map.of("saved",true);
    }
    @GetMapping("/api/state") @ResponseBody Map<String,Object> state(HttpServletRequest req) {
        var s=requireSession(req);var sub=store.submission(s.faculty());
        return Map.of("username","user","faculty",s.faculty(),"decryptAttempts",sub.get("decrypt_attempts"),"lastAlgorithm",sub.get("last_algorithm"),"answers",store.answers(s.faculty()));
    }
    @GetMapping("/api/export") @ResponseBody ResponseEntity<Map<String,Object>> export(HttpServletRequest req) {
        var s=requireSession(req);var data=store.export(s.faculty());data.put("tasks",assignment.get("tasks"));
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=bank-assessment2-"+s.faculty()+".json").body(data);
    }
    @GetMapping({"/app.js","/style.css","/favicon.svg"}) @ResponseBody ResponseEntity<ClassPathResource> asset(HttpServletRequest req) {
        String path=req.getRequestURI();String type=path.endsWith(".js")?"text/javascript":path.endsWith(".css")?"text/css":"image/svg+xml";
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,type+";charset=UTF-8").body(new ClassPathResource("static"+path));
    }
    static class LoginRequired extends RuntimeException {}
    static class Forbidden extends RuntimeException {}
    @ExceptionHandler(LoginRequired.class) String needLogin() {return "redirect:/login";}
    @ExceptionHandler({IllegalArgumentException.class,Forbidden.class,BankStore.AttemptsExhausted.class})
    String error(RuntimeException e,HttpServletResponse res,Model model) {
        res.setStatus(e instanceof Forbidden?403:e instanceof BankStore.AttemptsExhausted?409:400);
        model.addAttribute("message",e instanceof Forbidden?"Невалидна или изтекла форма. Презаредете страницата.":e.getMessage());return "error";
    }
}
