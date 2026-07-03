import SwiftUI
import SwiftData

struct LimitsTabView: View {
    @Environment(\.modelContext) private var modelContext
    @EnvironmentObject private var familyControls: FamilyControlsManager
    @State private var limits: [AppLimitModel] = []
    @State private var editingLimit: AppLimitModel?
    @State private var editMinutes = 30

    private var repository: LimitsRepository { LimitsRepository(modelContext: modelContext) }

    var body: some View {
        NavigationStack {
            Group {
                if limits.isEmpty {
                    ContentUnavailableView("No limits", systemImage: "timer", description: Text("Select apps and set limits from the Apps tab"))
                } else {
                    List(limits, id: \.id) { limit in
                        HStack {
                            VStack(alignment: .leading, spacing: 4) {
                                LimitLabelView(
                                    platformAppToken: limit.platformAppToken,
                                    fallbackName: limit.appName,
                                    selection: familyControls.selection
                                )
                                Text(formatLimit(limit.dailyLimitSeconds))
                                    .font(.caption)
                                    .foregroundStyle(.secondary)
                            }
                            Spacer()
                            Toggle("", isOn: Binding(
                                get: { limit.enabled },
                                set: { newValue in
                                    try? repository.setEnabled(limit, enabled: newValue)
                                    reload()
                                }
                            ))
                            .labelsHidden()
                            Button("Edit") {
                                editingLimit = limit
                                editMinutes = limit.dailyLimitSeconds / 60
                            }
                        }
                    }
                }
            }
            .navigationTitle("Limits")
            .task { reload() }
            .sheet(item: $editingLimit) { limit in
                NavigationStack {
                    Form {
                        DailyLimitEditorView(minutes: $editMinutes)
                    }
                    .navigationTitle("Edit limit")
                    .toolbar {
                        ToolbarItem(placement: .cancellationAction) {
                            Button("Cancel") { editingLimit = nil }
                        }
                        ToolbarItem(placement: .confirmationAction) {
                            Button("Save") {
                                try? repository.upsertLimit(
                                    token: limit.platformAppToken,
                                    appName: limit.appName,
                                    dailyLimitSeconds: editMinutes * 60,
                                    enabled: limit.enabled
                                )
                                editingLimit = nil
                                reload()
                            }
                        }
                    }
                }
                .presentationDetents([.medium, .large])
            }
        }
    }

    private func reload() {
        limits = (try? repository.fetchLimits()) ?? []
    }

    private func formatLimit(_ seconds: Int) -> String {
        let minutes = seconds / 60
        if minutes >= 60 {
            let h = minutes / 60
            let m = minutes % 60
            return m == 0 ? "\(h) hr/day" : "\(h) hr \(m) min/day"
        }
        return "\(minutes) min/day"
    }
}

extension AppLimitModel: Identifiable {}
