import SwiftUI
import SwiftData

struct AnalyticsTabView: View {
    @Environment(\.modelContext) private var modelContext
    @EnvironmentObject private var familyControls: FamilyControlsManager
    @State private var summaries: [DailyUsageSummary] = []
    @State private var totalSeconds = 0

    private var repository: LimitsRepository { LimitsRepository(modelContext: modelContext) }

    var body: some View {
        NavigationStack {
            List {
                Section("Today") {
                    Text(formatDuration(totalSeconds))
                        .font(.title2.bold())
                }
                Section("Per app") {
                    if summaries.isEmpty {
                        Text("No usage recorded today")
                            .foregroundStyle(.secondary)
                    } else {
                        ForEach(summaries) { item in
                            HStack {
                                LimitLabelView(
                                    platformAppToken: item.platformAppToken,
                                    fallbackName: item.appName,
                                    selection: familyControls.selection
                                )
                                Spacer()
                                Text(formatDuration(item.totalSeconds))
                                    .foregroundStyle(.secondary)
                            }
                        }
                    }
                }
            }
            .navigationTitle("Analytics")
            .task { reload() }
            .refreshable { reload() }
        }
    }

    private func reload() {
        if let result = try? repository.dailyAnalytics() {
            summaries = result.summaries
            totalSeconds = result.total
        }
    }
}
