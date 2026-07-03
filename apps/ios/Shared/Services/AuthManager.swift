import Foundation
import Security

struct AuthState: Codable {
    let accessToken: String
    let refreshToken: String
    let email: String
    let userId: String
}

final class AuthManager {
    static let shared = AuthManager()
    private let service = "com.yoursamay.auth"
    private let account = "default"

    private init() {}

    var currentAuth: AuthState? {
        guard let data = readKeychain() else { return nil }
        return try? JSONDecoder().decode(AuthState.self, from: data)
    }

    func save(_ auth: AuthState) throws {
        let data = try JSONEncoder().encode(auth)
        try writeKeychain(data)
    }

    func logout() {
        deleteKeychain()
    }

    private func readKeychain() -> Data? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
            kSecReturnData as String: true
        ]
        var result: AnyObject?
        let status = SecItemCopyMatching(query as CFDictionary, &result)
        guard status == errSecSuccess else { return nil }
        return result as? Data
    }

    private func writeKeychain(_ data: Data) throws {
        deleteKeychain()
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
            kSecValueData as String: data
        ]
        let status = SecItemAdd(query as CFDictionary, nil)
        guard status == errSecSuccess else {
            throw NSError(domain: "AuthManager", code: Int(status))
        }
    }

    private func deleteKeychain() {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account
        ]
        SecItemDelete(query as CFDictionary)
    }
}
