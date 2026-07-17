package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class Cmcm23Id implements Serializable {

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "gyoumu_menu_id")
    private String gyoumuMenuId;

    @Column(name = "torihiki_id")
    private String torihikiId;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cmcm23Id that)) {
            return false;
        }
        return Objects.equals(userId, that.userId)
                && Objects.equals(gyoumuMenuId, that.gyoumuMenuId)
                && Objects.equals(torihikiId, that.torihikiId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, gyoumuMenuId, torihikiId);
    }
}
