import SwiftUI
import SwiftData
import FamilyControls

struct AppsTabView: View {
    @Environment(\.modelContext) private var modelContext
    @EnvironmentObject private var familyControls: FamilyControlsManager
    @State private var showPicker = false
    @State private var showLimitEditor = false
    @State private var limitMinutes = 30
    @State private var limits: [AppLimitModel] = []

    private var repository: LimitsRepository { LimitsRepository(modelContext: modelContext) }
    private var selection: FamilyActivitySelection { familyControls.selection }

    var body: some View {
        NavigationStack {
            List {
                if !FamilyControlsAvailability.isEnabled {
                    Section {
                        Label(FamilyControlsAvailability.unavailableMessage, systemImage: "exclamationmark.triangle")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                    }
                } else if !familyControls.isAuthorized {
                    Section {
                        Text("Family Controls authorization is required to select apps and enforce limits.")
                        Button("Authorize") {
                            Task {
                                try? await familyControls.requestAuthorization()
                            }
                        }
                    }
                } else {
                    Section {
                        Button {
                            showPicker = true
                        } label: {
                            Label("Pick apps", systemImage: "plus.app")
                        }
                    }

                    Section {
                        Button {
                            showLimitEditor = true
                        } label: {
                            HStack {
                                Text("Default daily limit")
                                Spacer()
                                Text(formatMinutes(limitMinutes))
                                    .foregroundStyle(.secondary)
                            }
                        }
                    } footer: {
                        Text("Applied to newly selected apps and categories.")
                    }
                }

                if selection.isEmpty {
                    Section("Selected apps") {
                        Text("No apps selected yet")
                            .foregroundStyle(.secondary)
                        Text("Choosing “All Apps” selects a category — it appears under Categories, not as individual apps.")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                } else {
                    if !selection.applicationTokens.isEmpty {
                        Section("Apps") {
                            appRows
                        }
                    }
                    if !selection.categoryTokens.isEmpty {
                        Section("Categories") {
                            categoryRows
                        }
                    }
                    if !selection.webDomainTokens.isEmpty {
                        Section("Websites") {
                            webRows
                        }
                    }
                }
            }
            .navigationTitle("Apps")
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Pick apps") { showPicker = true }
                        .disabled(!familyControls.isAuthorized || !FamilyControlsAvailability.isEnabled)
                }
            }
            .familyActivityPicker(isPresented: $showPicker, selection: $familyControls.selection)
            .sheet(isPresented: $showLimitEditor) {
                NavigationStack {
                    Form {
                        DailyLimitEditorView(minutes: $limitMinutes)
                    }
                    .navigationTitle("Default limit")
                    .toolbar {
                        ToolbarItem(placement: .confirmationAction) {
                            Button("Done") { showLimitEditor = false }
                        }
                    }
                }
                .presentationDetents([.medium, .large])
            }
            .onChange(of: familyControls.selection) { _, newValue in
                saveSelection(newValue)
            }
            .onChange(of: showPicker) { _, isPresented in
                if !isPresented {
                    saveSelection(familyControls.selection)
                    reloadLimits()
                }
            }
            .task { reloadLimits() }
        }
    }

    @ViewBuilder
    private var appRows: some View {
        ForEach(Array(selection.applicationTokens.enumerated()), id: \.offset) { _, token in
            HStack {
                Label(token)
                Spacer()
                limitLabel(for: SelectionTokenKey.app(token))
            }
        }
    }

    @ViewBuilder
    private var categoryRows: some View {
        ForEach(Array(selection.categoryTokens.enumerated()), id: \.offset) { _, token in
            HStack {
                Label(token)
                Spacer()
                limitLabel(for: SelectionTokenKey.category(token))
            }
        }
    }

    @ViewBuilder
    private var webRows: some View {
        ForEach(Array(selection.webDomainTokens.enumerated()), id: \.offset) { _, token in
            HStack {
                Label(token)
                Spacer()
                limitLabel(for: SelectionTokenKey.web(token))
            }
        }
    }

    @ViewBuilder
    private func limitLabel(for tokenKey: String) -> some View {
        if let limit = limits.first(where: { $0.platformAppToken == tokenKey }) {
            Text(formatMinutes(limit.dailyLimitSeconds / 60))
                .foregroundStyle(.secondary)
        }
    }

    private func formatMinutes(_ minutes: Int) -> String {
        if minutes >= 60 {
            let h = minutes / 60
            let m = minutes % 60
            return m == 0 ? "\(h) hr/day" : "\(h) hr \(m) min/day"
        }
        return "\(minutes) min/day"
    }

    private func reloadLimits() {
        limits = (try? repository.fetchLimits()) ?? []
    }

    private func saveSelection(_ selection: FamilyActivitySelection) {
        for token in selection.applicationTokens {
            let tokenKey = SelectionTokenKey.app(token)
            try? repository.upsertLimit(
                token: tokenKey,
                appName: "App",
                dailyLimitSeconds: limitMinutes * 60
            )
        }
        for token in selection.categoryTokens {
            let tokenKey = SelectionTokenKey.category(token)
            try? repository.upsertLimit(
                token: tokenKey,
                appName: "Category",
                dailyLimitSeconds: limitMinutes * 60
            )
        }
        for token in selection.webDomainTokens {
            let tokenKey = SelectionTokenKey.web(token)
            try? repository.upsertLimit(
                token: tokenKey,
                appName: "Website",
                dailyLimitSeconds: limitMinutes * 60
            )
        }
        familyControls.startMonitoring(dailyLimitMinutes: limitMinutes)
        reloadLimits()
    }
}