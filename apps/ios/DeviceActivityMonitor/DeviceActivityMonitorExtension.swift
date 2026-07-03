import DeviceActivity
import FamilyControls
import Foundation
import ManagedSettings

@objc(DeviceActivityMonitorExtension)
final class DeviceActivityMonitorExtension: DeviceActivityMonitor {
    let store = ManagedSettingsStore()

    override func eventDidReachThreshold(_ event: DeviceActivityEvent.Name, activity: DeviceActivityName) {
        applyShield(from: SelectionStorage.load())
    }

    override func intervalDidStart(for activity: DeviceActivityName) {
        store.clearAllSettings()
    }

    override func intervalDidEnd(for activity: DeviceActivityName) {
        store.clearAllSettings()
    }

    private func applyShield(from selection: FamilyActivitySelection) {
        store.shield.applications = selection.applicationTokens.isEmpty ? nil : selection.applicationTokens
        store.shield.applicationCategories = selection.categoryTokens.isEmpty
            ? nil
            : .specific(selection.categoryTokens)
        store.shield.webDomains = selection.webDomainTokens.isEmpty ? nil : selection.webDomainTokens
    }
}
