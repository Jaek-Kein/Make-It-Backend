package com.apexrunner.features.clubs.model;

import java.util.List;
import java.util.UUID;

public class ClubResponse {

    public record ClubItem(UUID id, String name, int memberCount, String badge, boolean isMember) {}

    public record ClubList(List<ClubItem> clubs) {}

    public record MemberItem(UUID userId, String name, String avatarUrl) {}

    public record ClubDetail(UUID id, String name, int memberCount, String badge, List<MemberItem> members) {}
}
