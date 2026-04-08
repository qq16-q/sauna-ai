package org.book.saunaai.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.validation.Valid;
import org.book.saunaai.dao.pojo.Member;
import org.book.saunaai.dto.MemberDTO;
import org.book.saunaai.service.MemberService;
import org.book.saunaai.vo.RestBean;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/members")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class MemberController {

    @Autowired
    private MemberService memberService;

    // 1. 查询会员列表
    @GetMapping("/get")
    public RestBean<List<Member>> listMembers() {
        return new RestBean<>(200,"ok",memberService.listActiveMembers());
    }

    // 2. 新增会员
    @PostMapping("/add")
    public RestBean<Long> addMember(@Valid @RequestBody MemberDTO dto) {
        Member member = new Member();
        BeanUtils.copyProperties(dto, member);
        memberService.save(member);
        return new RestBean<>(200,"ok",member.getId());
    }

    // 3. 编辑会员
    @PostMapping("/update")
    public RestBean<Void> updateMember(
            @Valid @RequestBody MemberDTO dto) {

        Member member = memberService.getOne(Wrappers.<Member>lambdaQuery()
                .eq(Member::getId, dto.getId())
                .eq(Member::getIsDel, 0));

        if (member == null) {
            return new RestBean<>(404,"会员不存在");
        }

        BeanUtils.copyProperties(dto, member);
        System.out.println(member);
        memberService.updateById(member);
        return new RestBean<>(200,"ok");
    }

    // 4. 删除会员（逻辑删除）
    @PostMapping("/delete")
    public RestBean<Void> deleteMember(@RequestParam Long id) {
        // 先查询会员是否存在
        Member member = memberService.getOne(Wrappers.<Member>lambdaQuery()
                .eq(Member::getId, id)
                .eq(Member::getIsDel, 0));

        if (member == null) {
            return new RestBean<>(404,"会员不存在");
        }

        // 使用MyBatis-Plus逻辑删除
        memberService.removeById(id);
        return new RestBean<>(200,"ok");
    }
}


