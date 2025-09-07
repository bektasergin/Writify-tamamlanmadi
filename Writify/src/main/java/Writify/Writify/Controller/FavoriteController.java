package Writify.Writify.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class FavoriteController {
    @Autowired
    private JdbcTemplate jdbc_template;

    @PostMapping("/favoriteToggle")
    public Map<String, Object> favoriteToggle(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Integer userid = (Integer) session.getAttribute("userid");

        if (userid == null) {
            response.put("success", false);
            response.put("message", "Kullanıcı oturumu bulunamadı.");
            return response;
        }

        try {
            Integer textid = Integer.parseInt(body.get("textid"));
            String text_title = body.getOrDefault("text_title", "");
            String text = body.getOrDefault("text", "");
            String text_username = body.getOrDefault("text_username", "");
            String text_surname = body.getOrDefault("text_surname", "");

            if (text_title.trim().isEmpty() || text.trim().isEmpty() ||
                    text_username.trim().isEmpty() || text_surname.trim().isEmpty() || textid == null) {
                response.put("success", false);
                response.put("message", "Metin değerleri alınamadı.");
                return response;
            }

            String sql = "SELECT COUNT(*) FROM favorite WHERE userid = ? AND textid = ?";
            Integer count = jdbc_template.queryForObject(sql, Integer.class, userid, textid);

            if (count != null && count > 0) {
                // Favoriden kaldır
                String deleteSql = "DELETE FROM favorite WHERE userid = ? AND textid = ?";
                int rows = jdbc_template.update(deleteSql, userid, textid);
                if (rows > 0) {
                    response.put("success", true);
                    response.put("favorited", false);
                    response.put("message", "Favorilerden kaldırıldı.");
                } else {
                    response.put("success", false);
                    response.put("message", "Favorilerden kaldırırken hata oluştu.");
                }
            } else {
                // Favoriye ekle
                String insertSql = "INSERT INTO favorite (userid, textid, text_title, text, text_username, text_surname) VALUES (?, ?, ?, ?, ?, ?)";
                int rows = jdbc_template.update(insertSql, userid, textid, text_title, text, text_username,
                        text_surname);
                if (rows > 0) {
                    response.put("success", true);
                    response.put("favorited", true);
                    response.put("message", "Gönderi Favorilendi.");
                } else {
                    response.put("success", false);
                    response.put("message", "Favorilerken hata oluştu.");
                }
            }

        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "Geçersiz textid formatı.");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Beklenmeyen hata: " + e.getMessage());
        }

        return response;
    }

    @GetMapping("/myFavorites")
    public Map<String, Object> getMyFavorites(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer userid = (Integer) session.getAttribute("userid");

            if (userid == null) {
                response.put("success", false);
                response.put("message", "Oturum bulunamadı.");
                return response;
            }

            String sql = "SELECT textid FROM favorite WHERE userid = ?";
            List<Integer> favorites = jdbc_template.query(sql, new Object[] { userid },
                    (rs, rowNum) -> rs.getInt("textid"));

            response.put("success", true);
            response.put("favorites", favorites);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Bir hata oluştu: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/mostFavorited")
    public Map<String, Object> mostFavorited() {
        Map<String, Object> response = new HashMap<>();
        try {
            String sql = "SELECT textid,text_title,text_username,text_surname,COUNT(*) AS favorite_count FROM favorite GROUP BY textid, text_title, text_username, text_surname ORDER BY favorite_count DESC LIMIT 5";
            List<Map<String, Object>> favorites = jdbc_template.queryForList(sql);
            response.put("success", true);
            response.put("favorites", favorites);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Bir hata oluştu: " + e.getMessage());
        }
        return response;
    }

}
