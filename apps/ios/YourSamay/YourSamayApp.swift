import SwiftUI
import SwiftData
import FamilyControls

@main
struct YourSamayApp: App {
    init() {
        BackgroundSync.register()
        BackgroundSync.schedule()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(FamilyControlsManager.shared)
        }
        .modelContainer(for: [AppLimitModel.self, UsageSessionModel.self])
    }
}
