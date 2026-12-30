package com.hlmando.bffhlmando.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum RoleType {
	SM("SYSTEM_MASTER", "시스템 마스터","SM", 0),
	DM("DIVISION_MANAGER", "디비전 매니저","DM",1),
	TM("TEAM_MANAGER", "팀 매니저","TM",3),
    MM("MEMBER", "일반 사용자","MM",5);

    private final String code;
    private final String displayName;
    private final String initial;
    private final int roleId;

    public static RoleType of(String code) {
        return Arrays.stream(RoleType.values())
                .filter(r -> r.getCode().equals(code))
                .findAny()
                .orElse(MM);
    }

    public static int findIdByInitial(String initial) {
        return Arrays.stream(RoleType.values())
                .filter(r -> r.getInitial().equals(initial))
                .map(RoleType::getRoleId)
                .findAny()
                .orElse(5);
    }

    public static RoleType findByInitial(String initial) {
        return Arrays.stream(RoleType.values())
                .filter(r -> r.getInitial().equals(initial))
                .findAny()
                .orElse(MM);
    }
}
