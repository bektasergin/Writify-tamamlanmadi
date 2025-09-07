package Writify.Writify.Controller;

import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@RestController
public class AuthController {

    @Autowired
    private JdbcTemplate jdbc_template;

    // Giriş Yap (JSON Response)
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            String email = body.get("email");
            String password = body.get("password");

            if (email == null || password == null) {
                response.put("success", false);
                response.put("message", "Email ve Şifre Alanı Boş Bırakılamaz!");
                return response;
            }

            String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
            if (!email.matches(emailRegex)) {
                response.put("success", false);
                response.put("message", "Geçerli bir email adresi giriniz!");
                return response;
            }

            if (password.length() < 6) {
                response.put("success", false);
                response.put("message", "Şifre en az 6 karakter olmalıdır!");
                return response;
            }

            String sql = "SELECT userid, user_name, user_surname FROM user WHERE email = ? AND password = ?";

            Map<String, Object> user = jdbc_template.queryForMap(sql, email, password);

            session.setAttribute("userid", user.get("userid"));
            session.setAttribute("user_name", user.get("user_name"));
            session.setAttribute("user_surname", user.get("user_surname"));

            response.put("success", true);
            response.put("message", "Giriş Başarılı! Hoşgeldin " + user.get("user_name"));
            response.put("user_name", user.get("user_name"));
            response.put("user_surname", user.get("user_surname"));
            response.put("userid", user.get("userid"));
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Email veya Şifre Hatalı!");
        }
        return response;
    }

    // Çıkış Yap (JSON Response)
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            session.invalidate();
            response.put("success", true);
            response.put("message", "Çıkış başarılı! Oturum kapatıldı.");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Çıkış işlemi sırasında hata oluştu.");
        }
        return response;
    }

    // Oturum Kontrolü (JSON Response)
    @GetMapping("/session-check")
    @ResponseBody
    public Map<String, Object> sessionCheck(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (session.getAttribute("userid") != null) {
                response.put("loggedIn", true);
                response.put("userid", session.getAttribute("userid"));
                response.put("user_name", session.getAttribute("user_name"));
                response.put("user_surname", session.getAttribute("user_surname"));
            } else {
                response.put("loggedIn", false);
            }
        } catch (Exception e) {
            response.put("loggedIn", false);
            response.put("message", "Oturum kontrolü sırasında hata oluştu.");
        }
        return response;
    }
}
