import SwiftUI
import SwiftData

struct SettingsTabView: View {
    @Environment(\.modelContext) private var modelContext
    @State private var email = ""
    @State private var password = ""
    @State private var auth = AuthManager.shared.currentAuth
    @State private var message: String?
    @State private var isSyncing = false

    private var repository: LimitsRepository { LimitsRepository(modelContext: modelContext) }

    var body: some View {
        NavigationStack {
            Form {
                if auth == nil {
                    Section {
                        Text("Working offline — login to sync analytics to the cloud.")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                    Section("Login") {
                        TextField("Email", text: $email)
                            .textContentType(.emailAddress)
                            .autocapitalization(.none)
                        SecureField("Password", text: $password)
                        Button("Login") { login() }
                    }
                } else {
                    Section("Account") {
                        Text(auth?.email ?? "")
                        Button("Sync now") { sync() }
                            .disabled(isSyncing)
                        Button("Logout", role: .destructive) {
                            AuthManager.shared.logout()
                            auth = nil
                        }
                    }
                }
                if let message {
                    Section {
                        Text(message).font(.caption)
                    }
                }
            }
            .navigationTitle("Settings")
        }
    }

    private func login() {
        Task {
            do {
                let response = try await APIClient.shared.login(email: email, password: password)
                try AuthManager.shared.save(AuthState(
                    accessToken: response.accessToken,
                    refreshToken: response.refreshToken,
                    email: response.user.email,
                    userId: response.user.id
                ))
                auth = AuthManager.shared.currentAuth
                message = "Logged in"
            } catch {
                message = error.localizedDescription
            }
        }
    }

    private func sync() {
        isSyncing = true
        SyncScheduler.shared.syncNow(repository: repository)
        message = "Sync scheduled"
        isSyncing = false
    }
}
