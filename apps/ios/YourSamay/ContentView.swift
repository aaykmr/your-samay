import SwiftUI
import SwiftData

struct ContentView: View {
    var body: some View {
        TabView {
            AppsTabView()
                .tabItem { Label("Apps", systemImage: "square.grid.2x2") }
            LimitsTabView()
                .tabItem { Label("Limits", systemImage: "timer") }
            AnalyticsTabView()
                .tabItem { Label("Analytics", systemImage: "chart.bar") }
            SettingsTabView()
                .tabItem { Label("Settings", systemImage: "gearshape") }
        }
        .tint(Color("AccentColor"))
    }
}
