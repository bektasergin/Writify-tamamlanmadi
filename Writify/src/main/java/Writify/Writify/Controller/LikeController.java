package Writify.Writify.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class LikeController {
    @Autowired
    private JdbcTemplate jdbc_template;

    @PostMapping("/likeToggle")
    public Map<String, Object> likeToggle(HttpSession session, @RequestParam Integer textid) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer userid = (Integer) session.getAttribute("userid");

            if (userid == null) {
                response.put("success", false);
                response.put("message", "Kullanıcı oturumu bulunamadı.");
                return response;
            }

            if (textid == null) {
                response.put("success", false);
                response.put("message", "Beğenilen Metin Bulunamadı.");
                return response;
            }

            String checkSql = "SELECT COUNT(*) FROM liked WHERE userid = ? AND textid = ?";
            Integer count = jdbc_template.queryForObject(checkSql, Integer.class, userid, textid);

            if (count != null && count > 0) {
                String deleteSql = "DELETE FROM liked WHERE userid = ? AND textid = ?";
                int rows = jdbc_template.update(deleteSql, userid, textid);
                if (rows > 0) {
                    response.put("success", true);
                    response.put("liked", false);
                    response.put("message", "Beğenilerden kaldırıldı.");
                } else {
                    response.put("success", false);
                    response.put("message", "Beğenilerden kaldırırken hata oluştu.");
                }
            } else {
                String insertSql = "INSERT INTO liked (userid, textid) VALUES (?, ?)";
                int rows = jdbc_template.update(insertSql, userid, textid);
                if (rows > 0) {
                    response.put("success", true);
                    response.put("liked", true);
                    response.put("message", "Gönderi Beğenildi.");
                } else {
                    response.put("success", false);
                    response.put("message", "Beğenilirken hata oluştu.");
                }
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Bir hata oluştu: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/myLikes")
    public Map<String, Object> getMyLikes(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer userid = (Integer) session.getAttribute("userid");

            if (userid == null) {
                response.put("success", false);
                response.put("message", "Oturum bulunamadı.");
                return response;
            }

            String sql = "SELECT textid FROM liked WHERE userid = ?";
            List<Integer> likes = jdbc_template.query(sql, new Object[] { userid },
                    (rs, rowNum) -> rs.getInt("textid"));

            response.put("success", true);
            response.put("likes", likes);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Bir hata oluştu: " + e.getMessage());
        }
        return response;
    }
}
