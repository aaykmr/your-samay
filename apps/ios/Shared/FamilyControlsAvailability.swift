import Foundation

/// Family Controls requires a paid Apple Developer Program membership and Apple approval.
/// Debug builds use entitlements without this capability so personal teams can run the app.
enum FamilyControlsAvailability {
    static var isEnabled: Bool {
        #if FAMILY_CONTROLS_ENABLED
        return true
        #else
        return false
        #endif
    }

    static var unavailableMessage: String {
        "App limits require a paid Apple Developer account with the Family Controls entitlement. " +
        "You can still browse the app UI, set limits locally, and view analytics in this build."
    }
}
