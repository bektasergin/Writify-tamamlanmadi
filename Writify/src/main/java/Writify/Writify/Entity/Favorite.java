package Writify.Writify.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@Table(name = "favorite")
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favoriteid")
    private Integer favoriteid;

    @Column(name = "userid")
    private Integer userid;

    @Column(name = "textid")
    private Integer textid;

    @Column(name = "text_title")
    private String text_title;

    @Column(name = "text")
    private String text;

    @Column(name = "text_username")
    private String text_username;

    @Column(name = "text_surname")
    private String text_surname;
}
