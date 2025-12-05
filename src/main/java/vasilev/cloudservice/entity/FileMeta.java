//package vasilev.cloudservice.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//import vasilev.cloudservice.entity.User;
//
//@Entity
//@Table(name = "files")
//@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
//public class FileMeta {
//    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(optional = false, fetch = FetchType.LAZY)
//    private SecurityProperties.User user;
//
//    @Column(nullable = false)
//    private String filename;
//
//    @Column(nullable = false)
//    private long sizeBytes;
//}

package vasilev.cloudservice.entity;

import jakarta.persistence.*;
import lombok.*;
import vasilev.cloudservice.entity.User; // ваша собственная сущность

@Entity
@Table(name = "files")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FileMeta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // ваша собственная сущность, а не SecurityProperties.User

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private long sizeBytes;
}
