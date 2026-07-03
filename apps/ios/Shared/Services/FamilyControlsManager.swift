import Foundation
import FamilyControls
import ManagedSettings
import DeviceActivity

@MainActor
final class FamilyControlsManager: ObservableObject {
    static let shared = FamilyControlsManager()

    @Published var isAuthorized = false
    @Published var selection = SelectionStorage.load() {
        didSet { SelectionStorage.save(selection) }
    }

    private let store = ManagedSettingsStore()
    private let center = DeviceActivityCenter()
    private let activityName = DeviceActivityName("dailyLimit")

    private init() {
        isAuthorized = AuthorizationCenter.shared.authorizationStatus == .approved
    }

    func requestAuthorization() async throws {
        guard FamilyControlsAvailability.isEnabled else { return }
        try await AuthorizationCenter.shared.requestAuthorization(for: .individual)
        isAuthorized = AuthorizationCenter.shared.authorizationStatus == .approved
    }

    func startMonitoring(dailyLimitMinutes: Int) {
        guard FamilyControlsAvailability.isEnabled, isAuthorized else { return }

        let schedule = DeviceActivitySchedule(
            intervalStart: DateComponents(hour: 0, minute: 0),
            intervalEnd: DateComponents(hour: 23, minute: 59),
            repeats: true
        )

        let event = DeviceActivityEvent(
            applications: selection.applicationTokens,
            categories: selection.categoryTokens,
            webDomains: selection.webDomainTokens,
            threshold: DateComponents(minute: dailyLimitMinutes)
        )

        do {
            try center.startMonitoring(
                activityName,
                during: schedule,
                events: [DeviceActivityEvent.Name("limitReached"): event]
            )
        } catch {
            print("Failed to start monitoring: \(error)")
        }
    }

    func stopMonitoring() {
        center.stopMonitoring([activityName])
    }

    func applyShield() {
        store.shield.applications = selection.applicationTokens.isEmpty ? nil : selection.applicationTokens
        store.shield.applicationCategories = selection.categoryTokens.isEmpty ? nil : .specific(selection.categoryTokens)
        store.shield.webDomains = selection.webDomainTokens.isEmpty ? nil : selection.webDomainTokens
    }

    func clearShield() {
        store.clearAllSettings()
    }

    func tokenLabel(for token: ApplicationToken) -> String {
        "App \(token.hashValue)"
    }
}
