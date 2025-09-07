package Writify.Writify.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import Writify.Writify.Entity.User;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class UserController {
    @Autowired
    private JdbcTemplate jdbc_template;

    @PostMapping("/addUser")
    public Map<String, Object> addUser(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String email = body.get("email");
            String password = body.get("password");
            String user_name = body.get("user_name");
            String user_surname = body.get("user_surname");

            if (email == null || email.isEmpty() || password == null || password.isEmpty() ||
                    user_name == null || user_name.isEmpty() || user_surname == null || user_surname.isEmpty()) {
                response.put("success", false);
                response.put("message", "Tüm alanlar zorunludur!");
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

            String checkSql = "SELECT COUNT(*) FROM user WHERE email = ?";
            Integer count = jdbc_template.queryForObject(checkSql, Integer.class, email);
            if (count != null && count > 0) {
                response.put("success", false);
                response.put("message", "Bu email zaten kayıtlı!");
                return response;
            }

            String sql = "INSERT INTO user (email, password, user_name, user_surname) VALUES (?, ?, ?, ?)";
            int rows = jdbc_template.update(sql, email, password, user_name, user_surname);

            if (rows > 0) {
                response.put("success", true);
                response.put("message", "Kayıt başarılı!");
            } else {
                response.put("success", false);
                response.put("message", "Kayıt sırasında hata oluştu!");
            }
            return response;
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Kayıt sırasında hata oluştu!");
            return response;
        }
    }

    @GetMapping("/allUsers")
    public List<User> getAllUsers() {
        try {
            String sql = "SELECT * FROM user";
            return jdbc_template.query(sql, (rs, rowNum) -> {
                User user = new User();
                user.setUserid(rs.getInt("userid"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setUser_name(rs.getString("user_name"));
                user.setUser_surname(rs.getString("user_surname"));
                return user;
            });
        } catch (Exception e) {
            return null;
        }
    }
}
