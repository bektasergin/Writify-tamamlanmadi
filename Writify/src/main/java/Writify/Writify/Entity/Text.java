package Writify.Writify.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Table(name = "text")
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Text {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "textid")
    private Integer textid;

    @Column(name = "userid")
    private Integer userid;

    @Column(name = "text_title")
    private String text_title;

    @Column(name = "user_name")
    private String user_name;

    @Column(name = "user_surname")
    private String user_surname;

    @Column(name = "text")
    private String text;

    @Column(name = "text_like")
    private Integer text_like;
}
