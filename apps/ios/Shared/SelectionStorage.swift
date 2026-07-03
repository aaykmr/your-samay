import FamilyControls
import Foundation

/// Persists app selection in the App Group so the DeviceActivityMonitor extension can read it.
enum SelectionStorage {
    static let appGroupID = "group.com.yoursamay.app"
    private static let selectionKey = "family_activity_selection"

    static func save(_ selection: FamilyActivitySelection) {
        guard let defaults = UserDefaults(suiteName: appGroupID) else { return }
        guard let data = try? PropertyListEncoder().encode(selection) else { return }
        defaults.set(data, forKey: selectionKey)
    }

    static func load() -> FamilyActivitySelection {
        guard let defaults = UserDefaults(suiteName: appGroupID),
              let data = defaults.data(forKey: selectionKey),
              let selection = try? PropertyListDecoder().decode(FamilyActivitySelection.self, from: data)
        else {
            return FamilyActivitySelection()
        }
        return selection
    }
}
