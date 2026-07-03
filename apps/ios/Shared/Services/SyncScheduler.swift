import Foundation

struct APIConfig {
    static let baseURL = URL(string: "http://localhost:3001")!
}

struct LoginRequest: Encodable {
    let email: String
    let password: String
}

struct AuthResponse: Decodable {
    let accessToken: String
    let refreshToken: String
    let user: UserDto
}

struct UserDto: Decodable {
    let id: String
    let email: String
}

struct AppLimitDto: Encodable {
    let id: String
    let platformAppToken: String
    let appName: String?
    let dailyLimitSeconds: Int
    let enabled: Bool
    let updatedAt: String
}

struct UsageSessionDto: Encodable {
    let eventId: String
    let appId: String
    let platformAppToken: String?
    let startedAt: String
    let endedAt: String
    let durationSeconds: Int
}

struct SyncLimitsRequest: Encodable {
    let deviceId: String
    let lastSyncAt: String?
    let limits: [AppLimitDto]
}

struct SyncUsageRequest: Encodable {
    let deviceId: String
    let sessions: [UsageSessionDto]
}

final class APIClient {
    static let shared = APIClient()
    private let isoFormatter = ISO8601DateFormatter()
    private let deviceIdKey = "device_id"

    private init() {}

    func login(email: String, password: String) async throws -> AuthResponse {
        var request = URLRequest(url: APIConfig.baseURL.appendingPathComponent("auth/login"))
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONEncoder().encode(LoginRequest(email: email, password: password))
        let (data, response) = try await URLSession.shared.data(for: request)
        guard let http = response as? HTTPURLResponse, http.statusCode == 200 else {
            throw URLError(.userAuthenticationRequired)
        }
        return try JSONDecoder().decode(AuthResponse.self, from: data)
    }

    func sync(limits: [AppLimitModel], sessions: [UsageSessionModel]) async throws {
        guard let auth = AuthManager.shared.currentAuth else { return }
        let deviceId = getOrCreateDeviceId()

        if !limits.isEmpty {
            var request = URLRequest(url: APIConfig.baseURL.appendingPathComponent("sync/limits"))
            request.httpMethod = "POST"
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.setValue("Bearer \(auth.accessToken)", forHTTPHeaderField: "Authorization")
            let body = SyncLimitsRequest(
                deviceId: deviceId,
                lastSyncAt: isoFormatter.string(from: .now),
                limits: limits.map {
                    AppLimitDto(
                        id: $0.id.uuidString,
                        platformAppToken: $0.platformAppToken,
                        appName: $0.appName,
                        dailyLimitSeconds: $0.dailyLimitSeconds,
                        enabled: $0.enabled,
                        updatedAt: isoFormatter.string(from: $0.updatedAt)
                    )
                }
            )
            request.httpBody = try JSONEncoder().encode(body)
            _ = try await URLSession.shared.data(for: request)
        }

        if !sessions.isEmpty {
            var request = URLRequest(url: APIConfig.baseURL.appendingPathComponent("sync/usage"))
            request.httpMethod = "POST"
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.setValue("Bearer \(auth.accessToken)", forHTTPHeaderField: "Authorization")
            let body = SyncUsageRequest(
                deviceId: deviceId,
                sessions: sessions.map {
                    UsageSessionDto(
                        eventId: $0.eventId.uuidString,
                        appId: $0.appId.uuidString,
                        platformAppToken: $0.platformAppToken,
                        startedAt: isoFormatter.string(from: $0.startedAt),
                        endedAt: isoFormatter.string(from: $0.endedAt),
                        durationSeconds: $0.durationSeconds
                    )
                }
            )
            request.httpBody = try JSONEncoder().encode(body)
            _ = try await URLSession.shared.data(for: request)
        }
    }

    private func getOrCreateDeviceId() -> String {
        if let existing = UserDefaults.standard.string(forKey: deviceIdKey) {
            return existing
        }
        let id = UUID().uuidString
        UserDefaults.standard.set(id, forKey: deviceIdKey)
        return id
    }
}

@MainActor
final class SyncScheduler {
    static let shared = SyncScheduler()
    private var task: Task<Void, Never>?

    private init() {}

    func syncNow(repository: LimitsRepository) {
        task?.cancel()
        task = Task {
            do {
                let limits = try repository.unsyncedLimits()
                let sessions = try repository.unsyncedSessions()
                try await APIClient.shared.sync(limits: limits, sessions: sessions)
                try repository.markLimitsSynced(ids: limits.map(\.id))
                try repository.markSessionsSynced(ids: sessions.map(\.eventId))
            } catch {
                print("Sync failed: \(error)")
            }
        }
    }

    func registerBackgroundSync(repository: LimitsRepository) {
        syncNow(repository: repository)
    }
}
