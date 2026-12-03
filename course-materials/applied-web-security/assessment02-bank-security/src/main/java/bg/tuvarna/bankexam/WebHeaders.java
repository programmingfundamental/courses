package bg.tuvarna.bankexam;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component
public class WebHeaders extends OncePerRequestFilter {
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException {
        // Inline scripts are deliberately permitted for the stored-XSS assessment.
        res.setHeader("Content-Security-Policy","default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'self'; object-src 'none'; frame-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'");
        res.setHeader("Cache-Control","no-store");res.setHeader("X-Content-Type-Options","nosniff");res.setHeader("Referrer-Policy","same-origin");
        if(req.getMethod().equals("POST")){
            String origin=req.getHeader("Origin"),expected=req.getScheme()+"://"+req.getHeader("Host");
            if((origin!=null&&!origin.equals(expected))||"cross-site".equals(req.getHeader("Sec-Fetch-Site"))){
                org.slf4j.LoggerFactory.getLogger(WebHeaders.class).warn("Rejected origin={} expected={} site={}",origin,expected,req.getHeader("Sec-Fetch-Site"));
                res.setStatus(403);res.setContentType("text/plain;charset=UTF-8");res.getWriter().write("Заявката е от друг адрес. Отворете приложението директно на http://127.0.0.1:"+req.getServerPort()+"/login и повторете входа.");return;
            }
            if(req.getContentLengthLong()>65536){res.sendError(413);return;}
        }
        chain.doFilter(req,res);
    }
}
