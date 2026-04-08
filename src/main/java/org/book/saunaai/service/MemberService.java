package org.book.saunaai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.book.saunaai.dao.pojo.Member;

import java.util.List;

public interface MemberService extends IService<Member> {
    List<Member> listActiveMembers();

    // 新增
    Long addMember(Member member);
    // 修改
    boolean updateMember(Member member);
    // 删除
    boolean deleteMember(Long id);
    // 查询单个
    Member getMemberById(Long id);
}
