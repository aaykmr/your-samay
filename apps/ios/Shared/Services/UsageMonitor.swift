import SwiftUI

@MainActor
final class UsageMonitor: ObservableObject {
    static let shared = UsageMonitor()

    @Published var activeAppName: String?
    @Published var remainingSeconds: Int = 0

    private var timer: Timer?
    private var sessionStart: Date?
    private var currentToken: String?
    private var repository: LimitsRepository?

    private init() {}

    func configure(repository: LimitsRepository) {
        self.repository = repository
    }

    func startMonitoringActiveApp(token: String, appName: String, limit: AppLimitModel) {
        guard limit.enabled else { return }
        currentToken = token
        activeAppName = appName
        sessionStart = .now

        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { [weak self] _ in
            Task { @MainActor in
                self?.tick(limit: limit, appName: appName, token: token)
            }
        }
    }

    func stopMonitoring() {
        endSession()
        timer?.invalidate()
        timer = nil
        activeAppName = nil
        LiveActivityManager.shared.end()
    }

    private func tick(limit: AppLimitModel, appName: String, token: String) {
        guard let repository else { return }
        let used = (try? repository.usedSecondsToday(for: token)) ?? 0
        let remaining = max(0, limit.dailyLimitSeconds - used)
        remainingSeconds = remaining

        LiveActivityManager.shared.update(
            appName: appName,
            remainingSeconds: remaining,
            totalSeconds: limit.dailyLimitSeconds
        )

        if remaining <= 0 {
            FamilyControlsManager.shared.applyShield()
            stopMonitoring()
        }
    }

    private func endSession() {
        guard let repository, let token = currentToken, let start = sessionStart,
              let limit = try? repository.fetchLimits().first(where: { $0.platformAppToken == token })
        else { return }
        try? repository.recordSession(
            appId: limit.id,
            token: token,
            appName: limit.appName,
            startedAt: start,
            endedAt: .now
        )
        sessionStart = nil
        currentToken = nil
    }
}
