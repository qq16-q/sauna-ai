package org.book.saunaai.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.book.saunaai.dao.mapper.MemberMapper;
import org.book.saunaai.dao.pojo.Member;
import org.book.saunaai.service.MemberService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberServiceImpl
        extends ServiceImpl<MemberMapper, Member>
        implements MemberService {

    @Override
    public List<Member> listActiveMembers() {
        LambdaQueryWrapper<Member> query = new LambdaQueryWrapper<>();
        query.eq(Member::getIsDel, 0)
                .orderByDesc(Member::getCreateTime)
                .orderByAsc(Member::getLevel);
        return baseMapper.selectList(query);
    }

    @Override
    public Long addMember(Member member) {
        this.save(member);
        return member.getId();
    }

    @Override
    public boolean updateMember(Member member) {
        return this.updateById(member);
    }

    @Override
    public boolean deleteMember(Long id) {
        return this.removeById(id);
    }

    @Override
    public Member getMemberById(Long id) {
        return this.getById(id);
    }
}
