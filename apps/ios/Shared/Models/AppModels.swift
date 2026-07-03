import Foundation
import SwiftData

@Model
final class AppLimitModel {
    @Attribute(.unique) var id: UUID
    var platformAppToken: String
    var appName: String
    var dailyLimitSeconds: Int
    var enabled: Bool
    var updatedAt: Date
    var synced: Bool

    init(
        id: UUID = UUID(),
        platformAppToken: String,
        appName: String,
        dailyLimitSeconds: Int,
        enabled: Bool = true,
        updatedAt: Date = .now,
        synced: Bool = false
    ) {
        self.id = id
        self.platformAppToken = platformAppToken
        self.appName = appName
        self.dailyLimitSeconds = dailyLimitSeconds
        self.enabled = enabled
        self.updatedAt = updatedAt
        self.synced = synced
    }
}

@Model
final class UsageSessionModel {
    @Attribute(.unique) var eventId: UUID
    var appId: UUID
    var platformAppToken: String
    var appName: String
    var startedAt: Date
    var endedAt: Date
    var durationSeconds: Int
    var synced: Bool

    init(
        eventId: UUID = UUID(),
        appId: UUID,
        platformAppToken: String,
        appName: String,
        startedAt: Date,
        endedAt: Date,
        durationSeconds: Int,
        synced: Bool = false
    ) {
        self.eventId = eventId
        self.appId = appId
        self.platformAppToken = platformAppToken
        self.appName = appName
        self.startedAt = startedAt
        self.endedAt = endedAt
        self.durationSeconds = durationSeconds
        self.synced = synced
    }
}

struct DailyUsageSummary: Identifiable {
    var id: String { platformAppToken }
    let platformAppToken: String
    let appName: String
    let totalSeconds: Int
}
