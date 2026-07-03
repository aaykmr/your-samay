import Foundation
import SwiftData

@MainActor
final class LimitsRepository {
    private let modelContext: ModelContext

    init(modelContext: ModelContext) {
        self.modelContext = modelContext
    }

    func fetchLimits() throws -> [AppLimitModel] {
        let descriptor = FetchDescriptor<AppLimitModel>(
            sortBy: [SortDescriptor(\.appName)]
        )
        return try modelContext.fetch(descriptor)
    }

    func fetchEnabledLimits() throws -> [AppLimitModel] {
        let descriptor = FetchDescriptor<AppLimitModel>(
            predicate: #Predicate { $0.enabled },
            sortBy: [SortDescriptor(\.appName)]
        )
        return try modelContext.fetch(descriptor)
    }

    func upsertLimit(token: String, appName: String, dailyLimitSeconds: Int, enabled: Bool = true) throws {
        let descriptor = FetchDescriptor<AppLimitModel>(
            predicate: #Predicate { $0.platformAppToken == token }
        )
        if let existing = try modelContext.fetch(descriptor).first {
            existing.dailyLimitSeconds = dailyLimitSeconds
            existing.enabled = enabled
            existing.updatedAt = .now
            existing.synced = false
        } else {
            modelContext.insert(AppLimitModel(
                platformAppToken: token,
                appName: appName,
                dailyLimitSeconds: dailyLimitSeconds,
                enabled: enabled
            ))
        }
        try modelContext.save()
    }

    func setEnabled(_ limit: AppLimitModel, enabled: Bool) throws {
        limit.enabled = enabled
        limit.updatedAt = .now
        limit.synced = false
        try modelContext.save()
    }

    func recordSession(appId: UUID, token: String, appName: String, startedAt: Date, endedAt: Date) throws {
        let duration = max(0, Int(endedAt.timeIntervalSince(startedAt)))
        guard duration > 0 else { return }
        modelContext.insert(UsageSessionModel(
            appId: appId,
            platformAppToken: token,
            appName: appName,
            startedAt: startedAt,
            endedAt: endedAt,
            durationSeconds: duration
        ))
        try modelContext.save()
    }

    func usedSecondsToday(for token: String) throws -> Int {
        let calendar = Calendar.current
        let start = calendar.startOfDay(for: .now)
        let end = calendar.date(byAdding: .day, value: 1, to: start) ?? .now
        let descriptor = FetchDescriptor<UsageSessionModel>(
            predicate: #Predicate { session in
                session.platformAppToken == token &&
                session.startedAt >= start &&
                session.startedAt < end
            }
        )
        return try modelContext.fetch(descriptor).reduce(0) { $0 + $1.durationSeconds }
    }

    func dailyAnalytics() throws -> (summaries: [DailyUsageSummary], total: Int) {
        let calendar = Calendar.current
        let start = calendar.startOfDay(for: .now)
        let end = calendar.date(byAdding: .day, value: 1, to: start) ?? .now
        let descriptor = FetchDescriptor<UsageSessionModel>(
            predicate: #Predicate { $0.startedAt >= start && $0.startedAt < end }
        )
        let sessions = try modelContext.fetch(descriptor)
        var map: [String: (String, Int)] = [:]
        for s in sessions {
            let current = map[s.platformAppToken] ?? (s.appName, 0)
            map[s.platformAppToken] = (current.0, current.1 + s.durationSeconds)
        }
        let summaries = map.map { DailyUsageSummary(platformAppToken: $0.key, appName: $0.value.0, totalSeconds: $0.value.1) }
            .sorted { $0.appName < $1.appName }
        let total = summaries.reduce(0) { $0 + $1.totalSeconds }
        return (summaries, total)
    }

    func unsyncedLimits() throws -> [AppLimitModel] {
        let descriptor = FetchDescriptor<AppLimitModel>(predicate: #Predicate { !$0.synced })
        return try modelContext.fetch(descriptor)
    }

    func unsyncedSessions() throws -> [UsageSessionModel] {
        let descriptor = FetchDescriptor<UsageSessionModel>(predicate: #Predicate { !$0.synced })
        return try modelContext.fetch(descriptor)
    }

    func markLimitsSynced(ids: [UUID]) throws {
        for id in ids {
            let descriptor = FetchDescriptor<AppLimitModel>(predicate: #Predicate { $0.id == id })
            if let limit = try modelContext.fetch(descriptor).first {
                limit.synced = true
            }
        }
        try modelContext.save()
    }

    func markSessionsSynced(ids: [UUID]) throws {
        for id in ids {
            let descriptor = FetchDescriptor<UsageSessionModel>(predicate: #Predicate { $0.eventId == id })
            if let session = try modelContext.fetch(descriptor).first {
                session.synced = true
            }
        }
        try modelContext.save()
    }
}
