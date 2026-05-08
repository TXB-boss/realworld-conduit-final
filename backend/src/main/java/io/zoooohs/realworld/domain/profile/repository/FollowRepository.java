package io.zoooohs.realworld.domain.profile.repository;

import io.zoooohs.realworld.domain.profile.entity.FollowEntity;
import io.zoooohs.realworld.domain.user.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<FollowEntity, Long> {
    boolean existsByFollowerAndFollowee(UserEntity follower, UserEntity followee);
    Optional<FollowEntity> findByFollowerAndFollowee(UserEntity follower, UserEntity followee);
    
    @Modifying
    @Query("DELETE FROM FollowEntity f WHERE f.follower.id = :followerId")
    void deleteByFollowerId(@Param("followerId") Long followerId);
    
    @Modifying
    @Query("DELETE FROM FollowEntity f WHERE f.followee.id = :followeeId")
    void deleteByFolloweeId(@Param("followeeId") Long followeeId);
}
