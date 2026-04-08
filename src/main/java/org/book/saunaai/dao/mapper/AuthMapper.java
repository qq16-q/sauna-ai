package org.book.saunaai.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.book.saunaai.dao.pojo.Account;

@Mapper
public interface AuthMapper extends BaseMapper<Account> {

}
