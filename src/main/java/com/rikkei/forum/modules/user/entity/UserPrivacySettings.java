package com.rikkei.forum.modules.user.entity;

import com.rikkei.forum.common.enums.user_privacy.FollowPermission;
import com.rikkei.forum.common.enums.user_privacy.FriendListVisibility;
import com.rikkei.forum.common.enums.user_privacy.FriendRequestPermission;
import com.rikkei.forum.common.enums.user_privacy.ProfileVisibility;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "profile_privacy")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPrivacySettings {
    @Id
    @Column(name = "user_id")
    private Long id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ProfileVisibility profileVisibility = ProfileVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private FriendListVisibility friendListVisibility = FriendListVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private FriendRequestPermission allowFriendRequest = FriendRequestPermission.EVERYONE;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private FollowPermission allowFollow = FollowPermission.EVERYONE;
}
