package com.brainrush.live.controller;

import com.brainrush.live.repository.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;

@RestController @RequestMapping("/api/admin/content")
public class ContentManagerController {
    private final FootballPlayerRepository players;private final FootballClubRepository clubs;private final CareerEntryRepository careers;private final CountryRepository countries;private final MediaAssetRepository assets;
    public ContentManagerController(FootballPlayerRepository players,FootballClubRepository clubs,CareerEntryRepository careers,CountryRepository countries,MediaAssetRepository assets){this.players=players;this.clubs=clubs;this.careers=careers;this.countries=countries;this.assets=assets;}
    @GetMapping("/health") public Health health(){long playerCount=players.count(),verifiedPlayers=players.countByVerifiedTrueAndEnabledTrue(),photos=players.countByPhotoAssetIsNotNull(),clubCount=clubs.count(),crests=clubs.countByCrestAssetIsNotNull();return new Health(playerCount,verifiedPlayers,playerCount-verifiedPlayers,photos,playerCount-photos,careers.count(),careers.countByVerificationStatus("VERIFIED"),clubCount,crests,clubCount-crests,countries.countByActiveTrue(),assets.count(),Instant.now());}
    public record Health(long players,long verifiedPlayers,long incompletePlayers,long photos,long missingPhotos,long careerEntries,long verifiedCareerEntries,long clubs,long crests,long missingCrests,long flags,long assets,Instant measuredAt){}
}
