package Writify.Writify.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RestController;

import Writify.Writify.Entity.Text;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class TextController {
    @Autowired
    private JdbcTemplate jdbc_template;

    @PostMapping("/addText")
    public Map<String, Object> addText(HttpSession session,
            @RequestParam("text_title") String textTitle,
            @RequestParam("text") String text) {

        Map<String, Object> response = new HashMap<>();
        try {
            Integer userid = (Integer) session.getAttribute("userid");
            String user_name = (String) session.getAttribute("user_name");
            String user_surname = (String) session.getAttribute("user_surname");

            if (userid == null) {
                response.put("success", false);
                response.put("message", "Oturum bulunamadı.");
                return response;
            }

            if (textTitle.trim().isEmpty() || text.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Metin başlığı ve metin içeriği boş bırakılamaz.");
                return response;
            }

            String sql = "INSERT INTO text (text_title, text, user_name, user_surname, userid) VALUES (?, ?, ?, ?, ?)";
            int rows = jdbc_template.update(sql, textTitle, text, user_name, user_surname, userid);

            if (rows > 0) {
                response.put("success", true);
                response.put("message", "Metin başarılı bir şekilde eklendi.");
            } else {
                response.put("success", false);
                response.put("message", "Metin eklenirken hata oluştu.");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Bir hata oluştu: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/deleteText")
    public Map<String, Object> deleteText(@RequestParam Integer textid) {
        Map<String, Object> response = new HashMap<>();
        try {
            String checkSql = "SELECT COUNT(*) FROM text WHERE textid = ?";
            Integer count = jdbc_template.queryForObject(checkSql, Integer.class, textid);

            if (count == null || count == 0) {
                response.put("success", false);
                response.put("message", "Silmek istediğiniz metin bulunamadı.");
                return response;
            }

            String sql = "DELETE FROM text WHERE textid = ?";
            int rows = jdbc_template.update(sql, textid);

            if (rows > 0) {
                response.put("success", true);
                response.put("message", "Metin başarıyla silindi.");
            } else {
                response.put("success", false);
                response.put("message", "Silme işlemi sırasında hata oluştu.");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Bir hata oluştu: " + e.getMessage());
        }
        return response;
    }

    @PutMapping("/updateText")
    public Map<String, Object> updateText(@RequestParam Integer textid,
            @RequestParam String text,
            @RequestParam String text_title) {
        Map<String, Object> response = new HashMap<>();
        try {
            String checkSql = "SELECT COUNT(*) FROM text WHERE textid = ?";
            Integer count = jdbc_template.queryForObject(checkSql, Integer.class, textid);

            if (count == null || count == 0) {
                response.put("success", false);
                response.put("message", "Güncellenecek metin bulunamadı.");
                return response;
            }
            if (text_title.trim().isEmpty() || text.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Metin başlığı ve metin içeriği boş bırakılamaz.");
                return response;
            }

            String sql = "UPDATE text SET text = ?, text_title = ? WHERE textid = ?";
            int rows = jdbc_template.update(sql, text, text_title, textid);

            if (rows > 0) {
                response.put("success", true);
                response.put("message", "Metin başarıyla güncellendi.");
            } else {
                response.put("success", false);
                response.put("message", "Güncelleme sırasında hata oluştu.");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Bir hata oluştu: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/allTexts")
    public List<Text> getAllTexts() {
        String sql = "SELECT t.textid, t.text_title, t.text, t.text_like, t.userid, u.user_name, u.user_surname " +
                "FROM text t LEFT JOIN user u ON t.userid = u.userid";

        try {
            return jdbc_template.query(sql, (rs, rowNum) -> {
                Text text = new Text();
                text.setTextid(rs.getInt("textid"));
                text.setText_title(rs.getString("text_title"));
                text.setText(rs.getString("text"));
                text.setText_like(rs.getInt("text_like"));
                text.setUserid(rs.getInt("userid"));
                text.setUser_name(rs.getString("user_name"));
                text.setUser_surname(rs.getString("user_surname"));
                return text;
            });
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

}
