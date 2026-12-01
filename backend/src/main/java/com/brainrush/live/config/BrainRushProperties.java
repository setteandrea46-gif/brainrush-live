package com.brainrush.live.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "brainrush")
public record BrainRushProperties(String mode, String livePlatform, Admin admin, Game game, Youtube youtube, StreamerBot streamerBot, TikFinity tikFinity, PublicGateway publicGateway) {
    public record Admin(String username, String password) {}
    public record Game(
            int questionIntroSeconds,
            int countdownSeconds,
            int gracePeriodSeconds,
            int revealSeconds,
            int winnerSeconds,
            int leaderboardSeconds,
            int nextRoundSeconds,
            int goldenEveryRounds,
            int expertEveryRounds,
            boolean allowNegative,
            boolean allowDecimals) {}
    public record Youtube(
            String clientId,
            String clientSecret,
            String redirectUri,
            String liveChatId,
            boolean botMessagesEnabled,
            String tokenEncryptionKey) {}
    public record StreamerBot(String url, boolean autoConnect) {}
    public record TikFinity(String url, boolean autoConnect) {}
    public record PublicGateway(int port, String cloudflaredPath) {}
}
