package com.hlmando.bffhlmando.mapper;

import com.hlmando.bffhlmando.dto.MemberDto.MemberProfileDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.Optional;

@Mapper
public interface MemberMapper {

    Optional<MemberProfileDto> selectMemberProfile(String email);

    int updateLastLogin(HashMap<String, Object> param);
}
