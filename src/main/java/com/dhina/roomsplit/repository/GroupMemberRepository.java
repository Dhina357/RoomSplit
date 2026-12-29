package com.dhina.roomsplit.repository;
import com.dhina.roomsplit.entity.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    List<GroupMember> findAllByGroupId(Long groupId);
    Optional<GroupMember> findByIdAndGroupId(Long memberId, Long groupId);
    boolean existsByGroupIdAndEmailIgnoreCase(Long groupId, String email);
}