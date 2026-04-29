package io.zoooohs.realworld.domain.user.entity;

import io.zoooohs.realworld.domain.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username"),
        @UniqueConstraint(columnNames = "email")
})
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column
    private String image;

    public void update(String email, String username, String password, String bio, String image) {
        if (email != null) this.email = email;
        if (username != null) this.username = username;
        if (password != null) this.password = password;
        if (bio != null) this.bio = bio;
        if (image != null) this.image = image;
    }
}
